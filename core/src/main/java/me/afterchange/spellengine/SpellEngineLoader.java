package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.net.URLClassLoader;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.logging.Level;

import org.jetbrains.annotations.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.configuration.ConfigurationSection;

import de.slikey.effectlib.EffectManager;

import me.afterchange.spellengine.events.*;
import me.afterchange.spellengine.listeners.*;
import me.afterchange.spellengine.mana.ManaSystem;
import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;
import me.afterchange.spellengine.storage.StorageFactory;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.spells.targeted.GlowSpell;
import me.afterchange.spellengine.config.GeneralSettings;
import me.afterchange.spellengine.handlers.LifeLengthTracker;
import me.afterchange.spellengine.handlers.DeprecationHandler;
import me.afterchange.spellengine.castmodifiers.ModifierListener;
import me.afterchange.spellengine.zones.NoMagicZoneManager;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.SharedResource;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.util.config.expression.ExpressionDictionary;
import me.afterchange.spellengine.util.ai.CustomGoalsManager;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.managers.BuffManager;
import me.afterchange.spellengine.util.managers.BossBarManager;
import me.afterchange.spellengine.util.managers.PassiveManager;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.util.managers.ConditionManager;
import me.afterchange.spellengine.util.managers.SpellEffectManager;
import me.afterchange.spellengine.util.managers.ExperienceBarManager;
import me.afterchange.spellengine.volatilecode.ManagerVolatile;
import me.afterchange.spellengine.spells.targeted.cleanse.util.CleanserManager;

/**
 * Fills the {@link SpellEngineServices} of one load, step by step, then empties them when it is unloaded:
 * <ol>
 *     <li>{@link #load()}: the configuration files, the managers, the magic items and recipes, the spells, the
 *     storage and spellbooks, the mana system and the cast listeners;</li>
 *     <li>{@link #initialize()}, a tick later, once the other plugins have started: the spells, then what other
 *     plugins add (variables, spell effects, conditions, passive triggers);</li>
 *     <li>{@link #reportProblems()}: the deprecated and unused options;</li>
 *     <li>{@link #close()}, on unload.</li>
 * </ol>
 * {@link #validate} runs the same steps as a {@link DryRun}, only to check the configuration files.
 */
final class SpellEngineLoader {

	private static final String PATH = "general.";

	private final SpellEngine plugin;
	private final SpellEngineServices services;
	// Only for a dry run: the current services, whose types and stateless parts are used.
	private final SpellEngineServices live;

	SpellEngineLoader(SpellEngine plugin, SpellEngineServices services) {
		this(plugin, services, null);
	}

	private SpellEngineLoader(SpellEngine plugin, SpellEngineServices services, SpellEngineServices live) {
		this.plugin = plugin;
		this.services = services;
		this.live = live;
	}

	// Validate

	/**
	 * Loads the configuration files into services of their own as a {@link DryRun}, then drops them.
	 * @param live the current services
	 */
	static ValidationReport validate(SpellEngine plugin, SpellEngineServices live) {
		SpellEngineServices checked = new SpellEngineServices(plugin);
		SpellEngineLoader loader = new SpellEngineLoader(plugin, checked, live);

		// A spell class of another plugin may not use MagicEvents: its listeners are unregistered. Its tasks cannot be
		// told from the ones other threads (such as the storage) schedule meanwhile, so none is cancelled.
		Set<RegisteredListener> listeners = Set.copyOf(HandlerList.getRegisteredListeners(plugin));

		List<ConfigUsage.UnknownOption> unknownOptions = new ArrayList<>();
		List<String> problems;
		try {
			problems = DryRun.run(checked, () -> {
				if (!loader.load()) return;
				loader.initialize();
				unknownOptions.addAll(loader.findUnknownOptions());
			});
		} finally {
			for (RegisteredListener listener : HandlerList.getRegisteredListeners(plugin))
				if (!listeners.contains(listener)) HandlerList.unregisterAll(listener.getListener());
			loader.closeClassLoaders();
		}

		return new ValidationReport(checked.spellRegistry.getSpells().size(), problems, checked.deprecationHandler.describe(), unknownOptions);
	}

	/**
	 * Closes the class loaders this dry run opened on the data folder, but not the ones of the current load.
	 */
	private void closeClassLoaders() {
		for (ClassLoader classLoader : services.spellRegistry.getClassLoaders()) {
			if (live.spellRegistry.getClassLoaders().contains(classLoader) || !(classLoader instanceof URLClassLoader opened)) continue;
			try {
				opened.close();
			} catch (IOException e) {
				MagicLog.debug("Could not close a class loader: " + e);
			}
		}
	}

	/**
	 * Asks the other plugins for the types they add. A dry run takes the ones of the current load instead, or asks
	 * for them when there are none, as after a load that failed.
	 * @param current the current types, null if there are none
	 * @param checked where the dry run puts them
	 */
	private <T> void addTypes(Event event, @Nullable Map<String, T> current, Map<String, T> checked) {
		if (current != null) checked.putAll(current);
		else Bukkit.getPluginManager().callEvent(event);
	}

	// Load

	/**
	 * @return whether the spells are loaded; if not, the reason was logged and nothing else is to be loaded
	 */
	boolean load() {
		services.deprecationHandler = new DeprecationHandler();

		if (live != null) services.effectManager = live.effectManager;
		if (services.effectManager == null) {
			services.effectManager = new EffectManager(plugin);
			services.effectManager.enableDebug(MagicLog.isDebug());
		}

		services.spellbooks = new HashMap<>();

		MagicConfig config = new MagicConfig();
		services.config = config;
		if (!config.isLoaded()) {
			MagicLog.log(Level.SEVERE, "Error in config file, stopping config load");
			return false;
		}

		if (live != null) services.volatileCodeHandle = live.volatileCodeHandle;
		if (services.volatileCodeHandle == null) services.volatileCodeHandle = ManagerVolatile.constructVolatileCodeHandler();

		GeneralSettings settings = new GeneralSettings(config);
		services.settings = settings;
		if (live == null) {
			MagicLog.setDebug(settings.debug());
			MagicLog.setDebugLevel(settings.getDebugLevelOriginal());
		}

		createManagers(config);

		if (live == null) Bukkit.getPluginManager().callEvent(new SpellEngineLoadingEvent(plugin));

		loadMagicItems(config, settings);
		loadRecipes(config);

		SpellRegistry registry = services.spellRegistry;
		// The ones other plugins added.
		if (live != null) live.spellRegistry.getClassLoaders().forEach(registry::addClassLoader);
		registry.load(plugin, config);
		if (registry.isEmpty()) {
			MagicLog.error("No spells loaded!");
			return false;
		}

		if (live == null) {
			MagicLog.log("Initializing permissions...");
			SpellPermissions.register(registry.getSpellsOrdered(), config, settings.defaultAllPermsFalse(), settings.areTempGrantPermsEnabled());
			MagicLog.log("...permissions initialized.");

			loadStorage(config);
		} else {
			for (String option : SpellPermissions.OPTIONS) config.markUsed(PATH + option);
			// Reads its settings, without opening anything.
			new StorageFactory(plugin, config).createConfigured();
		}

		if (live == null && settings.cooldownsPersistThroughReload()) {
			SavedCooldowns.restore(new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME));
			MagicLog.log("Restored cooldowns");
		}

		loadMana(config, settings);
		registerCastListeners(config);

		if (config.getBoolean(PATH + "enable-logging", false) && live == null) services.magicLogger = new MagicLogger(plugin);

		return true;
	}

	/**
	 * Creates the managers that do not depend on spells.
	 */
	private void createManagers(MagicConfig config) {
		services.zoneManager = new NoMagicZoneManager();
		services.cleanserManager = new CleanserManager();
		services.customGoalsManager = new CustomGoalsManager();
		services.buffManager = new BuffManager(config.getInt(PATH + "buff-check-interval", 1));
		services.expBarManager = new ExperienceBarManager();
		services.bossBarManager = new BossBarManager();
		services.lifeLengthTracker = new LifeLengthTracker();
		services.expressionDictionary = new ExpressionDictionary();
	}

	private void loadMagicItems(MagicConfig config, GeneralSettings settings) {
		MagicLog.log("Loading magic items...");
		if (settings.hideMagicItemTooltips()) MagicLog.log("... hiding tooltips!");

		String path = PATH + "magic-items";
		Set<String> keys = config.contains(path) ? config.getKeys(path) : null;
		if (keys != null) {
			for (String key : keys) {
				String itemPath = path + "." + key;
				if (config.isString(itemPath)) {
					String str = config.getString(itemPath, null);
					if (str == null) continue;

					MagicItem magicItem = MagicItems.getMagicItemFromString(str);
					if (magicItem != null) services.magicItems.put(key, magicItem);
					else MagicLog.error("Invalid magic item: " + key + ": " + str);
				} else if (config.isSection(itemPath)) {
					ConfigurationSection section = config.getSection(itemPath);
					if (section == null) continue;

					MagicItem magicItem = MagicItems.getMagicItemFromSection(section);
					if (magicItem != null) services.magicItems.put(key, magicItem);
					else MagicLog.error("Invalid magic item: " + key + ": (section)");
				} else MagicLog.error("Invalid magic item: " + key);
			}
		}

		MagicLog.log("..." + services.magicItems.size() + " magic items loaded");
	}

	private void loadRecipes(MagicConfig config) {
		if (!config.isSection(PATH + "recipes")) return;

		MagicLog.log("Loading recipes...");
		services.customRecipes.load(config.getSection(PATH + "recipes"));
		MagicLog.log("..." + services.customRecipes.getRecipes().size() + " recipes loaded");
	}

	/**
	 * Creates the storage, then the spellbooks of the online players.
	 */
	private void loadStorage(MagicConfig config) {
		MagicLog.log("Initializing storage handler...");
		StorageFactory.Configured storage = new StorageFactory(plugin, config).createConfigured();
		services.storageType = storage.type();
		services.storageHandler = storage.handler();
		storage.handler().initialize();
		MagicLog.log("...done");

		MagicLog.log("Loading online player spellbooks...");
		PlayerUtil.forEachPlayerOnline(player -> services.spellbooks.put(player.getUniqueId(), new Spellbook(services, player)));
		MagicLog.log("...done");
	}

	private void loadMana(MagicConfig config, GeneralSettings settings) {
		if (settings.isManaSystemEnabled()) {
			MagicLog.log("Enabling mana system...");
			services.manaHandler = new ManaSystem(config);
			MagicLog.log("...done");
		} else if (config.contains("mana.enable-mana-system")) {
			// Turned off on purpose: the mana settings are kept for later, not unused.
			config.markUsed("mana");
		}
	}

	/**
	 * Registers the listeners that cast spells from items, clicks and dance sequences.
	 */
	private void registerCastListeners(MagicConfig config) {
		MagicLog.log("Loading cast listeners...");
		MagicEvents.register(new MagicPlayerListener(services));
		MagicEvents.register(new MagicSpellListener(services));
		MagicEvents.register(new CastListener(services));

		LeftClickListener leftClickListener = new LeftClickListener(services);
		if (leftClickListener.hasLeftClickCastItems()) MagicEvents.register(leftClickListener);

		RightClickListener rightClickListener = new RightClickListener(services);
		if (rightClickListener.hasRightClickCastItems()) MagicEvents.register(rightClickListener);

		ConsumeListener consumeListener = new ConsumeListener(services);
		if (consumeListener.hasConsumeCastItems()) MagicEvents.register(consumeListener);
		if (config.getBoolean(PATH + "enable-dance-casting", true)) new DanceCastListener(plugin, config);

		MagicLog.log("...done");
	}

	// Initialize

	void initialize() {
		MagicLog.log("Loading external data...");

		initializeSpells();
		loadVariables();
		loadSpellEffects();
		loadConditions();
		loadPassiveListeners();

		MagicLog.log("...done");
	}

	private void initializeSpells() {
		MagicLog.log("Initializing spells...");

		SpellRegistry registry = services.spellRegistry;
		registry.initialize();

		addTypes(new NoMagicZonesLoadingEvent(plugin, services.zoneManager), live == null || live.zoneManager == null ? null : live.zoneManager.getZoneTypes(), services.zoneManager.getZoneTypes());
		services.zoneManager.load(services.config);
		if (!registry.getIncantations().isEmpty()) MagicEvents.register(new MagicChatListener(services));

		MagicLog.log("...done");
	}

	private void loadVariables() {
		MagicLog.log("Loading variables...");
		MagicConfig config = services.config;
		ConfigurationSection section = config.isSection(PATH + "variables") ? config.getSection(PATH + "variables") : null;

		VariableManager variables = new VariableManager();
		services.variableManager = variables;

		VariableManager currentVariables = live == null ? null : live.variableManager;
		addTypes(new VariablesLoadingEvent(plugin, variables), currentVariables == null ? null : currentVariables.getVariableTypes(), variables.getVariableTypes());
		if (currentVariables != null) variables.getMetaVariables().putAll(currentVariables.getMetaVariables());

		variables.loadVariables(section);

		services.spellRegistry.forEachSpell("load its variables", Spell::initializeVariables);

		if (!variables.getVariables().isEmpty()) MagicEvents.register(new VariableListener(services));

		MagicLog.log("...variable meta types loaded: " + variables.getMetaVariables().size());
		MagicLog.log("...variable types loaded: " + variables.getVariableTypes().size());
		MagicLog.log("...variables loaded: " + (variables.getVariables().size() - variables.getMetaVariables().size()));
	}

	private void loadSpellEffects() {
		MagicLog.log("Loading spell effect types...");
		SpellEffectManager effects = new SpellEffectManager();
		services.spellEffectManager = effects;

		addTypes(new SpellEffectsLoadingEvent(plugin, effects), live == null || live.spellEffectManager == null ? null : live.spellEffectManager.getSpellEffects(), effects.getSpellEffects());

		services.spellRegistry.forEachSpell("load its spell effects", Spell::initializeSpellEffects);

		MagicLog.log("...spell effect types loaded: " + effects.getSpellEffects().size());
	}

	private void loadConditions() {
		MagicLog.log("Loading conditions...");
		ConditionManager conditions = new ConditionManager();
		services.conditionManager = conditions;

		addTypes(new ConditionsLoadingEvent(plugin, conditions), live == null || live.conditionManager == null ? null : live.conditionManager.getConditions(), conditions.getConditions());

		services.spellRegistry.forEachSpell("load its modifiers", Spell::initializeModifiers);

		if (services.settings.isManaSystemEnabled()) {
			// Mana bar conditions, then the mana bars of the online players.
			services.manaHandler.initialize();
			if (live == null) PlayerUtil.forEachPlayerOnline(player -> services.manaHandler.createManaBar(player));
		}

		services.modifierListener = new ModifierListener();
		MagicEvents.register(services.modifierListener);

		MagicLog.log("...conditions loaded: " + conditions.getConditions().size());
	}

	private void loadPassiveListeners() {
		MagicLog.log("Loading passive listeners...");
		PassiveManager passives = new PassiveManager();
		services.passiveManager = passives;

		addTypes(new PassiveListenersLoadingEvent(plugin, passives), live == null || live.passiveManager == null ? null : live.passiveManager.getListeners(), passives.getListeners());

		services.spellRegistry.forEachSpell("load its triggers", spell -> {
			if (spell instanceof PassiveSpell passive) passive.initializeListeners();
		});

		MagicLog.log("...passive listeners loaded: " + passives.getListeners().size());
	}

	// Report

	/**
	 * Logs what the configuration files use that is deprecated, then the options nothing read (usually typos).
	 */
	void reportProblems() {
		services.deprecationHandler.printDeprecationNotices();

		List<ConfigUsage.UnknownOption> unknown = findUnknownOptions();
		if (unknown.isEmpty()) return;

		MagicLog.error(unknown.size() + " option" + (unknown.size() == 1 ? " is never read and has" : "s are never read and have") + " no effect:"
			+ " a typo, an option of another spell or effect type, or an option that only applies with another setting"
			+ " (warn-unknown-options: false in general.yml hides this).");
		for (ConfigUsage.UnknownOption option : unknown) MagicLog.error("  " + option);
	}

	/**
	 * Lists the options nothing read, once everything is loaded.
	 * @return the options, none if {@code warn-unknown-options} is off
	 */
	private List<ConfigUsage.UnknownOption> findUnknownOptions() {
		MagicConfig config = services.config;
		// Only read when a spell needs them, and never by a dry run.
		if (live != null || services.spellRegistry.getSpells().stream().noneMatch(GlowSpell.class::isInstance)) config.markUsed("general.glow-spell-scoreboard-teams");

		boolean warn = config.getBoolean("general.warn-unknown-options", true);
		config.getUsage().stop();
		return warn ? services.getUnknownOptions() : List.of();
	}

	// Close

	/**
	 * Saves the spellbooks, turns the spells off and disposes of everything the load made, so nothing outlives it.
	 * Its listeners are unregistered and its tasks cancelled by {@link SpellEngine#unload()}.
	 */
	void close() {
		if (services.storageHandler != null) {
			for (Spellbook spellbook : services.spellbooks.values()) spellbook.save();
			services.storageHandler.disable();
			services.storageHandler = null;
		}

		services.spellRegistry.turnOff();
		// Whatever a spell did not release (a spell that failed to load...) is closed too.
		SharedResource.closeAll();

		for (SpellAnimation animation : services.animations) animation.stop(false);
		services.animations.clear();

		if (services.settings.cooldownsPersistThroughReload())
			SavedCooldowns.save(new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME), services.spellRegistry.getSpells());

		if (services.buffManager != null) {
			services.buffManager.turnOff();
			services.buffManager = null;
		}

		services.spellRegistry.clear();
		services.spellbooks.clear();
		services.spellbooks = null;

		if (services.manaHandler != null) {
			services.manaHandler.disable();
			services.manaHandler = null;
		}

		if (services.zoneManager != null) {
			services.zoneManager.disable();
			services.zoneManager = null;
		}

		if (services.magicLogger != null) {
			services.magicLogger.disable();
			services.magicLogger = null;
		}

		if (services.variableManager != null) {
			services.variableManager.disable();
			services.variableManager = null;
		}

		if (services.bossBarManager != null) {
			services.bossBarManager.disable();
			services.bossBarManager = null;
		}

		services.config = null;
		services.volatileCodeHandle = null;
		services.expBarManager = null;
		services.cleanserManager = null;
		services.lifeLengthTracker = null;
		services.deprecationHandler = null;
		services.customGoalsManager = null;
		services.expressionDictionary = null;

		SpellPermissions.removeStarPermissions();

		if (services.modifierListener != null) {
			services.modifierListener.unload();
			services.modifierListener = null;
		}

		services.customRecipes.clearRecipes();
		services.magicItems.clear();

		services.effectManager.dispose();
		services.effectManager = null;
	}

}
