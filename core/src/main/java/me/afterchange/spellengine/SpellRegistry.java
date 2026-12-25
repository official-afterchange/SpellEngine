package me.afterchange.spellengine;

import java.io.File;
import java.io.FilenameFilter;

import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Constructor;

import java.net.URL;
import java.net.URLClassLoader;
import java.net.MalformedURLException;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.google.common.collect.SetMultimap;
import com.google.common.collect.LinkedHashMultimap;

import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.EffectPosition;

/**
 * The spells of one load: created from the configuration, then found by internal name, in-game name, tag or
 * incantation. Get the current one with {@link SpellEngineServices#getSpellRegistry()}.
 */
public final class SpellRegistry {

	private static final FilenameFilter CLASS_DIRECTORY_FILTER = (File dir, String name) -> name.startsWith("classes");

	private static final int LONG_LOAD_THRESHOLD = 50;

	// Spell classes removed in 2.0.0, with their replacement.
	private static final Map<String, String> REMOVED_CLASSES = Map.of(
		"me.afterchange.spellengine.spells.instant.WallSpell", ".targeted.WallSpell"
	);

	// Kept across reloads, to compare each load with the previous one.
	private static long lastLoadTime = 0;

	private final Map<String, Spell> spells = new HashMap<>(); // Internal names to spells
	private final Map<String, Spell> spellNames = new HashMap<>(); // In-game names and aliases to spells
	private final Map<String, Spell> incantations = new HashMap<>(); // Incantations to spells
	private final SetMultimap<String, Spell> spellsByTag = LinkedHashMultimap.create();
	private final List<Spell> spellsOrdered = new ArrayList<>(); // In configuration order

	private final List<ClassLoader> classLoaders = new ArrayList<>();

	/**
	 * Creates the spells of the configuration. Spell classes are looked up in the plugin, then in the jars and
	 * folders of the data folder ("classes*" folders, then the data folder itself).
	 */
	// DEBUG INFO: level 2, loaded spell spellName
	void load(SpellEngine plugin, MagicConfig config) {
		MagicLog.log("Loading spells...");

		long startTimePre = System.currentTimeMillis();

		File dataFolder = plugin.getDataFolder();
		File[] classDirectories = dataFolder.listFiles(CLASS_DIRECTORY_FILTER);
		if (classDirectories != null) {
			for (File directory : classDirectories) {
				if (directory.isDirectory()) addClassLoader(createClassLoader(directory, plugin.getPluginClassLoader()));
			}
		}
		addClassLoader(createClassLoader(dataFolder, plugin.getPluginClassLoader()));

		Set<String> spellKeys = config.getSpellKeys();
		if (spellKeys == null) return;

		Map<String, Constructor<? extends Spell>> constructors = new HashMap<>();
		// Spell classes that use a plugin that is not installed, with the class that was missing.
		Map<String, String> missingClasses = new HashMap<>();

		for (String spellName : spellKeys) {
			if (!config.getBoolean("spells." + spellName + ".enabled", true)) continue;
			long startTime = System.currentTimeMillis();

			String className = config.getString("spells." + spellName + ".spell-class", "");
			if (className == null || className.isEmpty()) {
				MagicLog.error("Spell '" + spellName + "' does not have a spell-class property");
				continue;
			}

			if (className.startsWith(".")) className = "me.afterchange.spellengine.spells" + className;

			if (!constructors.containsKey(className)) {
				Constructor<? extends Spell> found = findConstructor(className, missingClasses);
				if (found != null) constructors.put(className, found);
			}

			Constructor<? extends Spell> constructor = constructors.get(className);
			if (constructor == null) {
				String missing = missingClasses.get(className);
				if (missing != null) {
					MagicLog.error("Unable to load spell " + spellName + ": " + className + " needs a plugin that is not installed (missing class " + missing.replace('/', '.') + ")");
					continue;
				}

				String replacement = getReplacement(className);
				if (replacement != null) {
					MagicLog.error("Unable to load spell " + spellName + ": " + className + " was removed in 2.0.0, use '" + replacement + "' (same options)");
					continue;
				}

				MagicLog.error("Unable to load spell " + spellName + " (missing/malformed class " + className + ')');
				continue;
			}

			Spell spell;
			try {
				spell = constructor.newInstance(config, spellName);
			} catch (Exception | LinkageError e) {
				MagicLog.error("Unable to load spell " + spellName + " (general error)", e);
				continue;
			}

			spells.put(spellName.toLowerCase(), spell);
			spellsOrdered.add(spell);

			MagicLog.debug(2, "Loaded spell: " + spellName);

			long elapsed = System.currentTimeMillis() - startTime;
			// The first load also pays for loading the classes, so only reloads are timed per spell.
			if (lastLoadTime != 0 && !DryRun.isRunning() && elapsed > LONG_LOAD_THRESHOLD) plugin.getLogger().warning("Spell '" + spellName + "' took " + elapsed + "ms to load");
		}

		// A dry run says nothing of the time a load takes.
		if (DryRun.isRunning()) return;

		long finalElapsed = System.currentTimeMillis() - startTimePre;
		if (lastLoadTime != 0) MagicLog.log("Spells loaded in " + finalElapsed + "ms (previous load: " + lastLoadTime + "ms)");
		lastLoadTime = finalElapsed;

		MagicLog.log("...spells loaded: " + spells.size());
	}

	// When several class loaders have the class, the last one wins, as before 2.0.0.
	/**
	 * @param className a spell class name, in full
	 * @return the spell-class to use instead of a class removed in 2.0.0, or null
	 */
	@Nullable
	static String getReplacement(String className) {
		return REMOVED_CLASSES.get(className);
	}

	@Nullable
	private Constructor<? extends Spell> findConstructor(String className, Map<String, String> missingClasses) {
		Constructor<? extends Spell> found = null;
		for (ClassLoader classLoader : classLoaders) {
			Class<? extends Spell> spellClass;
			try {
				spellClass = classLoader.loadClass(className).asSubclass(Spell.class);
			} catch (ClassNotFoundException | ClassCastException e) {
				// Not here, or not a spell: the spell is skipped with "missing/malformed class".
				continue;
			} catch (LinkageError e) {
				// The class extends one of another plugin (WorldEdit...) that is not installed. Caught here, as
				// anything thrown would stop the whole load, and the server would disable SpellEngine.
				missingClasses.put(className, e.getMessage());
				continue;
			}

			try {
				Constructor<? extends Spell> constructor = spellClass.getConstructor(MagicConfig.class, String.class);
				constructor.setAccessible(true);
				found = constructor;
			} catch (NoSuchMethodException e) {
				// Try the next class loader.
			} catch (LinkageError e) {
				// The class uses another plugin (WorldEdit...) that is not installed.
				missingClasses.put(className, e.getMessage());
			}
		}
		return found;
	}

	/**
	 * Removes the spells whose plugins are missing, indexes the others by name, tag and incantation, then
	 * initializes them. Run once the other plugins are enabled.
	 */
	void initialize() {
		Iterator<Map.Entry<String, Spell>> it = spells.entrySet().iterator();
		while (it.hasNext()) {
			Spell spell = it.next().getValue();

			DependsOn dependsOn = spell.getClass().getAnnotation(DependsOn.class);
			if (dependsOn != null && !Util.checkPluginsEnabled(dependsOn.value())) {
				spellsOrdered.remove(spell);
				it.remove();

				MagicLog.error(spell.getClass().getSimpleName() + " '" + spell.getInternalName() + "' could not be loaded.");
				continue;
			}

			spellNames.put(ComponentUtil.getPlainString(ComponentUtil.getMiniMessage(spell.getName().toLowerCase())), spell);

			for (String tag : spell.getTags())
				spellsByTag.put(tag, spell);

			String[] aliases = spell.getAliases();
			if (aliases != null) {
				for (String alias : aliases) {
					spellNames.putIfAbsent(alias.toLowerCase(), spell);
				}
			}

			List<String> incs = spell.getIncantations();
			if (incs != null) {
				for (String incantation : incs) {
					incantations.put(incantation.toLowerCase(), spell);
				}
			}
		}

		forEachSpell("initialize", Spell::initialize);
	}

	/**
	 * Runs a loading step on each spell. A spell that fails it is reported with its name and the error, and the
	 * others still run it: one misconfigured spell must not stop the whole load.
	 * @param step what the step does, for the error message ("initialize", "load its variables"...)
	 * @param action the step
	 */
	void forEachSpell(String step, Consumer<Spell> action) {
		for (Spell spell : spells.values()) {
			try {
				action.accept(spell);
			} catch (Exception | LinkageError e) {
				MagicLog.error("Spell '" + spell.getInternalName() + "' failed to " + step + ".", e);
			}
		}
	}

	void clear() {
		spells.clear();
		spellNames.clear();
		spellsOrdered.clear();
		spellsByTag.clear();
		incantations.clear();
		classLoaders.clear();
	}

	// Class loaders

	/**
	 * Adds a class loader in which spell classes are looked up, after the others.
	 * @param classLoader the class loader
	 */
	public void addClassLoader(@Nullable ClassLoader classLoader) {
		if (classLoader != null) classLoaders.add(classLoader);
	}

	public List<ClassLoader> getClassLoaders() {
		return Collections.unmodifiableList(classLoaders);
	}

	/**
	 * Creates a class loader for a folder and the jar files directly inside it.
	 * @param folder the folder
	 * @param parent the parent class loader
	 * @return the class loader, or null if a path could not be read
	 */
	@Nullable
	public static ClassLoader createClassLoader(File folder, ClassLoader parent) {
		List<File> jars = new ArrayList<>();
		File[] files = folder.listFiles();
		if (files != null) {
			for (File file : files) {
				if (file.getName().endsWith(".jar")) jars.add(file);
			}
		}

		URL[] urls = new URL[jars.size() + 1];
		try {
			urls[0] = folder.toURI().toURL();
			for (int i = 0; i < jars.size(); i++) {
				urls[i + 1] = jars.get(i).toURI().toURL();
			}
		} catch (MalformedURLException e) {
			MagicLog.error("Failed to create the spell class loader.", e);
			return null;
		}
		return new URLClassLoader(urls, parent);
	}

	/**
	 * Turns off every spell and its spell effects, before the unload.
	 */
	public void turnOff() {
		forEachSpell("turn off", spell -> {
			try {
				if (spell.getEffects() == null) return;
				for (Map.Entry<EffectPosition, List<SpellEffect>> entry : spell.getEffects().entrySet()) {
					if (entry == null || entry.getKey() == null || entry.getValue() == null) continue;

					Iterator<SpellEffect> iterator = entry.getValue().iterator();
					while (iterator.hasNext()) {
						iterator.next().turnOff();
						iterator.remove();
					}
				}
			} finally {
				// Even if one of its effects failed to turn off.
				spell.turnOff();
			}
		});
	}

	// Lookups

	/**
	 * @return the loaded spells
	 */
	public Collection<Spell> getSpells() {
		return spells.values();
	}

	/**
	 * @return the loaded spells, in configuration order
	 */
	public List<Spell> getSpellsOrdered() {
		return spellsOrdered;
	}

	public boolean isEmpty() {
		return spells.isEmpty();
	}

	/**
	 * Gets a spell by its internal name (its key in the configuration).
	 * @param internalName the internal name, in any case
	 * @return the spell, or null
	 */
	@Nullable
	public Spell getByInternalName(@NotNull String internalName) {
		return spells.get(internalName.toLowerCase());
	}

	/**
	 * Gets a spell by its in-game name: its <code>name</code> option (or internal name) or one of its
	 * <code>aliases</code>.
	 * @param name the in-game name, in any case
	 * @return the spell, or null
	 */
	@Nullable
	public Spell getByInGameName(@NotNull String name) {
		return spellNames.get(name.toLowerCase());
	}

	/**
	 * Gets a spell by its internal name, then by its in-game name.
	 * @param name the name, in any case
	 * @return the spell, or null
	 */
	@Nullable
	public Spell getByName(@NotNull String name) {
		Spell spell = getByInternalName(name);
		return spell == null ? getByInGameName(name) : spell;
	}

	/**
	 * @return the in-game names and aliases (lower case) of the spells
	 */
	public Map<String, Spell> getSpellNames() {
		return Collections.unmodifiableMap(spellNames);
	}

	/**
	 * @return the spells of each tag
	 */
	public SetMultimap<String, Spell> getSpellsByTag() {
		return spellsByTag;
	}

	/**
	 * @return the incantations (lower case) of the spells
	 */
	public Map<String, Spell> getIncantations() {
		return Collections.unmodifiableMap(incantations);
	}

}
