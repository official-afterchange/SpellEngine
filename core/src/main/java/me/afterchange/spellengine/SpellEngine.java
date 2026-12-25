package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;

import org.jetbrains.annotations.NotNull;

import org.bstats.bukkit.Metrics;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.execution.ExecutionCoordinator;

import me.afterchange.spellengine.events.SpellEngineLoadedEvent;
import me.afterchange.spellengine.commands.MagicCommands;
import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.Profiler;
import me.afterchange.spellengine.runtime.ErrorReporter;
import me.afterchange.spellengine.runtime.UpdateChecker;
import me.afterchange.spellengine.placeholders.SpellEngineExpansion;

/**
 * The SpellEngine plugin: it starts, reloads and stops the loads of SpellEngine, each one made and kept by a
 * {@link SpellEngineServices}, and keeps what outlives them (commands, profiler, statistics, update checks).
 */
public class SpellEngine extends JavaPlugin {

	// Volatile: read by threads other than the main one (login, chat, storage).
	private static volatile SpellEngine plugin;
	// What the current load made: options, spells, spellbooks and managers.
	private static volatile SpellEngineServices services = SpellEngineServices.NONE;

	// Increased by each unload, so a callback started before it can tell (see whileLoaded).
	private static volatile int loadGeneration;

	// Change this when you want to start tweaking the source and fixing bugs
	public static Level DEVELOPER_DEBUG_LEVEL = Level.OFF;

	// Pass this to methods that want spell arguments passed but doesn't have any to be passed
	public static final String[] NULL_ARGS = null;

	private static final int BSTATS_PLUGIN_ID = 35973;

	// Kept across reloads.
	private final Profiler profiler = new Profiler();
	private PaperCommandManager<CommandSourceStack> commandManager;
	private Metrics metrics;
	// A reload does not check again right away, and remembers the newer version found.
	private UpdateChecker updateChecker;

	// Fills and empties the services of the current load.
	private SpellEngineLoader loader;

	private volatile boolean loaded = false;
	private boolean unloading = false;

	@Override
	public void onEnable() {
		load();
		initCommands();
		startMetrics();
		registerPlaceholders();
	}

	@Override
	public void onDisable() {
		if (metrics != null) {
			metrics.shutdown();
			metrics = null;
		}

		unload();
	}

	/**
	 * Loads SpellEngine: reads the configuration files and loads the spells into new services. What other plugins
	 * add during their own start (variables, spell effects, conditions, passive triggers) is loaded a tick later.
	 *
	 * @return false if the load failed (an error in the configuration files, or no spell), which the log explains
	 */
	public boolean load() {
		plugin = this;
		unloading = false;

		getDataFolder().mkdir();
		new File(getDataFolder(), "spellbooks").mkdir();
		saveDefaultConfigFiles();

		SpellEngineServices loading = new SpellEngineServices(this);
		services = loading;
		loader = new SpellEngineLoader(this, loading);
		if (!loader.load()) return false;

		if (loading.getSettings().profilingEnabled()) profiler.start();

		if (loading.getSettings().checkForUpdates()) {
			if (updateChecker == null) updateChecker = new UpdateChecker(getPluginMeta().getVersion());
			updateChecker.start();
		}

		SpellEngineLoader current = loader;
		Bukkit.getScheduler().runTaskLater(this, () -> initialize(current), 1);
		return true;
	}

	private void initialize(SpellEngineLoader loading) {
		loading.initialize();

		// Before the event: what listens to it can cast spells, which are refused until then.
		loaded = true;
		Bukkit.getPluginManager().callEvent(new SpellEngineLoadedEvent(this));

		loading.reportProblems();

		MagicLog.log("SpellEngine loading complete!");
	}

	/**
	 * Unloads SpellEngine: saves the spellbooks, turns the spells off and closes the services of the load.
	 */
	public void unload() {
		loaded = false;
		loadGeneration++;
		unloading = true;

		// Stop reacting to events first: turning spells off can fire events (spell-on-break, buff ends...) that
		// other, already turned off, spells would otherwise handle.
		HandlerList.unregisterAll(this);

		// No loader when SpellEngine was not loaded: nothing to close.
		if (loader != null) {
			loader.close();
			loader = null;
		}
		ErrorReporter.clearRepeated();
		profiler.stop();

		Bukkit.getScheduler().cancelTasks(this);
		Bukkit.getAsyncScheduler().cancelTasks(this);

		plugin = null;
		services = SpellEngineServices.NONE;
	}

	/**
	 * Checks the configuration files as a reload would read them, without changing anything: the spells keep running
	 * with the current configuration. Call it on the main thread, which it uses for about as long as a reload.
	 *
	 * @return what is wrong in the files
	 */
	@NotNull
	public ValidationReport validate() {
		return SpellEngineLoader.validate(this, services);
	}

	/**
	 * On the first start, copies the default configuration files into the data folder.
	 */
	private void saveDefaultConfigFiles() {
		if (new File(getDataFolder(), "general.yml").exists()) return;

		for (String file : List.of("general.yml", "mana.yml", "spells-command.yml", "spells-regular.yml", "zones.yml", "defaults.yml")) {
			if (!new File(getDataFolder(), file).exists()) saveResource(file, false);
		}
	}

	private void initCommands() {
		// Spells keep working without commands, e.g. when the command framework cannot reach the server
		// internals (unit tests with MockBukkit, or an incompatible server build).
		try {
			commandManager = PaperCommandManager.builder()
				.executionCoordinator(ExecutionCoordinator.simpleCoordinator())
				.buildOnEnable(this);

			MagicCommands.register(commandManager);
		} catch (Throwable throwable) {
			commandManager = null;
			getLogger().log(Level.WARNING, "Failed to register SpellEngine commands. Spells still work, but /spellengine is unavailable.", throwable);
		}
	}

	/**
	 * Gives the placeholders of SpellEngine to PlaceholderAPI, when it is installed. Registered once: they read the
	 * current load, so a reload keeps them.
	 */
	private void registerPlaceholders() {
		if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) return;

		try {
			new SpellEngineExpansion(this).register();
		} catch (Throwable throwable) {
			// Spells do not need them: never keep the plugin from enabling.
			getLogger().log(Level.WARNING, "Failed to register the placeholders of SpellEngine in PlaceholderAPI.", throwable);
		}
	}

	/**
	 * Starts bStats, which sends anonymous usage statistics (server and plugin versions...) to
	 * https://bstats.org/plugin/bukkit/SpellEngine/35973. Server owners turn it off for every plugin in
	 * plugins/bStats/config.yml. Started once: a reload keeps it running.
	 */
	private void startMetrics() {
		try {
			metrics = new Metrics(this, BSTATS_PLUGIN_ID);
		} catch (Throwable throwable) {
			// Statistics are optional: never keep the plugin from enabling.
			MagicLog.debug("Could not start bStats: " + throwable);
		}
	}

	// Current load

	/**
	 * Gets what the current load of SpellEngine made: the options of general.yml, the spells, the spellbooks and
	 * the managers. A spell has the one it was loaded with: {@link Spell#getServices()}.
	 * @return the services of the current load; while SpellEngine is not loaded, services with the default options
	 * and no spell, spellbook or manager
	 */
	public static SpellEngineServices services() {
		SpellEngineServices checked = DryRun.services();
		return checked == null ? services : checked;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return the SpellEngine plugin, or {@code null} while it is not loaded
	 */
	public static SpellEngine getInstance() {
		return plugin;
	}

	public static boolean isLoaded() {
		SpellEngine instance = plugin;
		return instance != null && instance.loaded;
	}

	/**
	 * @return whether SpellEngine is being unloaded (or is disabled), during which no subspell is cast
	 */
	public static boolean isUnloading() {
		return plugin == null || plugin.unloading;
	}

	/**
	 * Wraps a callback that may run after SpellEngine was unloaded, such as one run when an async chunk load or
	 * teleport completes: the spells and state it would use are then gone, so it does nothing. It may be called
	 * from any thread (the moment it is called is the one compared with); run the callback on the main thread.
	 * Made while SpellEngine is not loaded (during an unload), it never runs.
	 */
	public static Runnable whileLoaded(Runnable task) {
		// Made while unloading: the spells it would use are already going.
		if (!isLoaded()) return () -> {};

		int generation = loadGeneration;
		return () -> {
			if (isLoaded() && loadGeneration == generation) task.run();
		};
	}

	/**
	 * @see #whileLoaded(Runnable)
	 */
	public static <T> Consumer<T> whileLoaded(Consumer<T> task) {
		if (!isLoaded()) return value -> {};

		int generation = loadGeneration;
		return value -> {
			if (isLoaded() && loadGeneration == generation) task.accept(value);
		};
	}

	// Kept across reloads

	/**
	 * @return the profiler measuring spell casts, event handlers and passive tick triggers
	 */
	public Profiler getProfiler() {
		return profiler;
	}

	/**
	 * Writes what the profiler measured since it started or since the last report to
	 * {@code profiling_report_<time>.txt}, then starts measuring again from zero. Nothing is written if nothing was
	 * measured.
	 *
	 * @return the report, or {@code null} if it could not be written
	 */
	public Profiler.Report profilingReport() {
		Profiler.Report report = profiler.takeReport();
		if (report.entries().isEmpty()) return report;
		File file = new File(getDataFolder(), "profiling_report_" + System.currentTimeMillis() + ".txt");
		try {
			Profiler.write(report, file);
			return report;
		} catch (IOException e) {
			MagicLog.error("Failed to save the profiling report.", e);
			return null;
		}
	}

	/**
	 * @return the command manager of /spellengine, or {@code null} if the commands could not be registered
	 */
	public PaperCommandManager<CommandSourceStack> getCommandManager() {
		return commandManager;
	}

	public ClassLoader getPluginClassLoader() {
		return getClassLoader();
	}

}
