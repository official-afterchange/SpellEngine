package me.afterchange.spellengine.spells;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.util.*;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.stream.Stream;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;

import org.junit.jupiter.api.*;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.scheduler.BukkitSchedulerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.inventory.ItemFactoryMock;
import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;

import me.afterchange.spellengine.runtime.ErrorReporter;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Loads every spell class, with each example of the documentation (or a minimal configuration when it has none), and
 * every passive trigger, then casts each spell at a target: none may throw or log an exception.
 * <p>
 * The configurations come from {@code spell-examples.yml}. MockBukkit does not provide everything a server does:
 * calls it does not implement end that cast early, and the spell is counted as partly covered, not failed.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SpellSmokeTest {

	private static final int TICKS_AFTER_CAST = 40;

	private ServerMock server;
	private SpellEngine plugin;
	private final List<LogRecord> logs = Collections.synchronizedList(new ArrayList<>());
	private final List<LogRecord> loadLogs = new ArrayList<>();

	// Spell class -> internal names of its test spells.
	private final Map<String, List<String>> spellsByClass = new TreeMap<>();
	// Trigger name -> internal name of its passive spell.
	private final Map<String, String> passives = new TreeMap<>();

	private final Set<String> partlyCovered = new TreeSet<>();

	/**
	 * MockBukkit cannot parse item strings: this reads the material, enough for spell configurations.
	 */
	// ServerMock declares getBanList with a raw return type: extending it reports that as unchecked.
	@SuppressWarnings("unchecked")
	static final class Server extends ServerMock {

		private final ItemFactory items = new ItemFactoryMock() {
			@Override
			public @org.jetbrains.annotations.NotNull ItemStack createItemStack(@org.jetbrains.annotations.NotNull String input) {
				Material material = Material.matchMaterial(input.split("[\\[{]", 2)[0]);
				if (material == null) throw new IllegalArgumentException("Unknown item: " + input);
				return new ItemStack(material);
			}
		};

		@Override
		public @org.jetbrains.annotations.NotNull ItemFactory getItemFactory() {
			return items;
		}

		private final BukkitSchedulerMock scheduler = new BukkitSchedulerMock() {
			// Like Bukkit, a period of 0 repeats every tick. MockBukkit would run the task again in the same tick, forever.
			private static long period(long period) {
				return period == 0 ? 1 : period;
			}

			@Override
			public org.bukkit.scheduler.@org.jetbrains.annotations.NotNull BukkitTask runTaskTimer(@org.jetbrains.annotations.NotNull org.bukkit.plugin.Plugin plugin, @org.jetbrains.annotations.NotNull Runnable task, long delay, long period) {
				return super.runTaskTimer(plugin, task, delay, period(period));
			}

			@Override
			public void runTaskTimer(@org.jetbrains.annotations.NotNull org.bukkit.plugin.Plugin plugin, java.util.function.@org.jetbrains.annotations.NotNull Consumer<? super org.bukkit.scheduler.BukkitTask> task, long delay, long period) {
				super.runTaskTimer(plugin, task, delay, period(period));
			}

			@Override
			public int scheduleSyncRepeatingTask(@org.jetbrains.annotations.NotNull org.bukkit.plugin.Plugin plugin, @org.jetbrains.annotations.NotNull Runnable task, long delay, long period) {
				return super.scheduleSyncRepeatingTask(plugin, task, delay, period(period));
			}

			@Override
			public org.bukkit.scheduler.@org.jetbrains.annotations.NotNull BukkitTask runTaskTimerAsynchronously(@org.jetbrains.annotations.NotNull org.bukkit.plugin.Plugin plugin, @org.jetbrains.annotations.NotNull Runnable task, long delay, long period) {
				return super.runTaskTimerAsynchronously(plugin, task, delay, period(period));
			}
		};

		@Override
		public @org.jetbrains.annotations.NotNull BukkitSchedulerMock getScheduler() {
			return scheduler;
		}

	}

	@BeforeAll
	void loadEverySpell() throws Exception {
		server = MockBukkit.mock(new Server());
		plugin = MockBukkit.load(SpellEngine.class);
		server.getScheduler().performOneTick();

		YamlConfiguration examples = new YamlConfiguration();
		// Keys are spell classes such as ".buff.DummySpell#0": dots are not path separators here.
		examples.options().pathSeparator('/');
		try (InputStream stream = getClass().getClassLoader().getResourceAsStream("spell-examples.yml")) {
			assertNotNull(stream, "spell-examples.yml");
			examples.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
		}

		YamlConfiguration spellsFile = new YamlConfiguration();
		int index = 0;
		for (String key : examples.getConfigurationSection("spells").getKeys(false)) {
			String spellClass = key.substring(0, key.indexOf('#'));
			String name = "smoke-" + index++;
			spellsFile.set(name, examples.getConfigurationSection("spells").getConfigurationSection(key));
			spellsByClass.computeIfAbsent(spellClass, c -> new ArrayList<>()).add(name);
		}

		spellsFile.set("smoke-subspell.spell-class", ".buff.DummySpell");
		for (String trigger : examples.getConfigurationSection("passives").getKeys(false)) {
			String name = "smoke-passive-" + trigger;
			spellsFile.set(name + ".spell-class", ".PassiveSpell");
			Object triggerConfig = examples.get("passives/" + trigger);
			if (triggerConfig instanceof org.bukkit.configuration.ConfigurationSection section) triggerConfig = section.getValues(true);
			spellsFile.set(name + ".triggers", List.of(triggerConfig));
			spellsFile.set(name + ".spells", List.of("smoke-subspell"));
			passives.put(trigger, name);
		}

		Files.writeString(new File(plugin.getDataFolder(), "spells-smoke.yml").toPath(), spellsFile.saveToString());

		// Log exceptions with their stack trace, instead of in files, so they can be told apart.
		File general = new File(plugin.getDataFolder(), "general.yml");
		Files.writeString(general.toPath(), Files.readString(general.toPath()).replace("enable-error-logging: true", "enable-error-logging: false"));

		plugin.getLogger().addHandler(new Handler() {
			@Override
			public void publish(LogRecord record) {
				logs.add(record);
			}

			@Override
			public void flush() {
			}

			@Override
			public void close() {
			}
		});

		plugin.unload();
		plugin.load();
		server.getScheduler().performOneTick();
		assertTrue(SpellEngine.isLoaded());

		loadLogs.addAll(logs);
		logs.clear();
	}

	@AfterAll
	void stop() {
		if (!partlyCovered.isEmpty())
			System.out.println("Spells partly covered (MockBukkit lacks something they use): " + partlyCovered);
		try {
			MockBukkit.unmock();
		} catch (RuntimeException e) {
			if (!isMockLimitation(e)) throw e;
		}
	}

	@Test
	void loadingEveryExampleLogsNoException() {
		assertEquals(List.of(), problems(loadLogs, null));
	}

	@TestFactory
	Stream<DynamicTest> everySpellLoadsAndCasts() {
		return spellsByClass.entrySet().stream().map(entry -> DynamicTest.dynamicTest(entry.getKey(), () -> {
			for (String name : entry.getValue()) castWithoutErrors(entry.getKey(), name);

			// Spells of one class can share static state (a listener, a monitor): stop them once all were cast.
			for (String name : entry.getValue()) {
				Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(name);
				if (spell != null) assertDoesNotThrow(() -> stop(spell), entry.getKey() + " (" + name + ") turning off");
			}
		}));
	}

	@TestFactory
	Stream<DynamicTest> everyPassiveTriggerLoads() {
		return passives.entrySet().stream().map(entry -> DynamicTest.dynamicTest(entry.getKey(), () -> {
			Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(entry.getValue());
			assertNotNull(spell, "the passive spell with trigger '" + entry.getKey() + "' loads");
			assertEquals(List.of(), problems(loadLogs, entry.getValue()));
		}));
	}

	private void castWithoutErrors(String spellClass, String name) {
		Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(name);
		if (spell == null) {
			// Only spells needing a plugin that is not installed here may fail to load.
			boolean missingPlugin = loadLogs.stream().anyMatch(record -> mentions(record, name) && (
				String.valueOf(record.getMessage()).contains("needs a plugin that is not installed")
					|| String.valueOf(record.getMessage()).contains("could not be loaded")
			));
			assertTrue(missingPlugin, spellClass + " (" + name + ") did not load: " + messages(loadLogs, name));
			return;
		}

		assertEquals(List.of(), problems(loadLogs, name), spellClass + " (" + name + ") logged an exception while loading");

		PlayerMock caster = server.addPlayer();
		caster.setOp(true);
		Location origin = caster.getLocation().clone();
		origin.setPitch(0);
		origin.setYaw(0);
		caster.teleport(origin);

		Location front = origin.clone().add(origin.getDirection().multiply(3));
		Zombie target = (Zombie) caster.getWorld().spawnEntity(front, EntityType.ZOMBIE);
		target.getAttribute(Attribute.MAX_HEALTH).setBaseValue(200);
		target.setHealth(200);

		logs.clear();
		// Identical errors are logged once a minute: each spell must report its own.
		ErrorReporter.clearRepeated();
		List<Throwable> thrown = new ArrayList<>();
		run(spellClass, thrown, () -> spell.hardCast(new SpellData(caster, 1f, new String[0])));
		if (spell instanceof TargetedEntitySpell entitySpell)
			run(spellClass, thrown, () -> entitySpell.castAtEntity(new SpellData(caster, target, 1f, new String[0])));
		if (spell instanceof TargetedLocationSpell locationSpell)
			run(spellClass, thrown, () -> locationSpell.castAtLocation(new SpellData(caster, front.clone(), 1f, new String[0])));
		if (spell instanceof TargetedEntityFromLocationSpell fromLocationSpell)
			run(spellClass, thrown, () -> fromLocationSpell.castAtEntityFromLocation(new SpellData(caster, target, origin.clone(), 1f, new String[0])));

		for (int i = 0; i < TICKS_AFTER_CAST; i++) run(spellClass, thrown, () -> server.getScheduler().performOneTick());

		if (spell instanceof BuffSpell buff) run(spellClass, thrown, () -> buff.turnOff(caster));
		run(spellClass, thrown, caster::disconnect);

		// What the spell left (summons, projectiles...) would slow down every later spell.
		for (org.bukkit.entity.Entity entity : List.copyOf(caster.getWorld().getEntities()))
			if (!(entity instanceof org.bukkit.entity.Player)) entity.remove();

		List<String> problems = new ArrayList<>(problems(logs, null));
		for (Throwable t : thrown) problems.add(describe(t));
		assertEquals(List.of(), problems, spellClass + " (" + name + ")");
	}

	/**
	 * Turns the spell off, as unloading does, so its trackers and tasks stop.
	 */
	private static void stop(Spell spell) {
		try {
			java.lang.reflect.Method turnOff = Spell.class.getDeclaredMethod("turnOff");
			turnOff.setAccessible(true);
			turnOff.invoke(spell);
		} catch (java.lang.reflect.InvocationTargetException e) {
			if (e.getCause() instanceof RuntimeException cause) throw cause;
			throw new IllegalStateException(e.getCause());
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private void run(String spellClass, List<Throwable> thrown, Runnable action) {
		try {
			action.run();
		} catch (Throwable t) {
			if (isMockLimitation(t)) partlyCovered.add(spellClass);
			else thrown.add(t);
		}
	}

	/**
	 * Logged exceptions and severe errors, about one spell or (with {@code null}) any.
	 */
	private List<String> problems(List<LogRecord> records, String spellName) {
		List<String> problems = new ArrayList<>();
		synchronized (records) {
			for (LogRecord record : records) {
				boolean severe = record.getLevel().intValue() >= Level.SEVERE.intValue();
				if (!severe && record.getThrown() == null) continue;
				if (record.getThrown() != null && isMockLimitation(record.getThrown())) continue;
				// EffectLib reporting an option it cannot use: a configuration problem, not a crash
				// (and the test server lacks some of the sounds and particles it looks up).
				if (String.valueOf(record.getMessage()).startsWith("Error assigning EffectLib property")) continue;
				if (spellName != null && !mentions(record, spellName)) continue;

				problems.add(record.getMessage() + (record.getThrown() == null ? "" : " " + describe(record.getThrown())));
			}
		}
		return problems;
	}

	private static List<String> messages(List<LogRecord> records, String spellName) {
		return records.stream().filter(record -> mentions(record, spellName)).map(record -> String.valueOf(record.getMessage())).toList();
	}

	/**
	 * Whether a message names a spell: "smoke-1" is not mentioned by "smoke-12".
	 */
	private static boolean mentions(LogRecord record, String spellName) {
		return java.util.regex.Pattern.compile("(?<![\\w-])" + java.util.regex.Pattern.quote(spellName) + "(?![\\w-])")
			.matcher(String.valueOf(record.getMessage())).find();
	}

	/**
	 * Parts of the server MockBukkit does not provide: Minecraft internals and unimplemented calls.
	 */
	private static boolean isMockLimitation(Throwable throwable) {
		for (Throwable t = throwable; t != null; t = t.getCause()) {
			if (t instanceof UnimplementedOperationException || t instanceof org.mockbukkit.mockbukkit.exception.AsyncTaskException) return true;

			String message = String.valueOf(t.getMessage());
			// Minecraft internals are not on the test classpath.
			if (message.contains("net/minecraft") || message.contains("net.minecraft")) return true;
			// A mock object where the server gives a real one (an anvil view...).
			if (message.contains("org.mockbukkit")) return true;

			// Thrown by MockBukkit itself (stricter checks, a world without blocks below 0...),
			// or by Paper API code that needs the server's implementation (dialogs).
			StackTraceElement[] trace = t.getStackTrace();
			if (trace.length > 0) {
				String origin = trace[0].getClassName();
				for (int i = 0; i < Math.min(3, trace.length) && origin.startsWith("java."); i++) origin = trace[i].getClassName();
				if (origin.startsWith("org.mockbukkit.") || origin.startsWith("io.papermc.paper.registry.data.dialog.")) return true;
				for (int i = 0; i < Math.min(4, trace.length); i++)
					if (trace[i].getClassName().startsWith("org.mockbukkit.")) return true;
			}
		}
		return false;
	}

	private static String describe(Throwable throwable) {
		StringBuilder text = new StringBuilder(throwable.toString());
		StackTraceElement[] trace = throwable.getStackTrace();
		for (int i = 0; i < Math.min(4, trace.length); i++) text.append("\n    at ").append(trace[i]);
		return text.toString();
	}

}
