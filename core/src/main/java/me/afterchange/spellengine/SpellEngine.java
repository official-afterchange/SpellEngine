package me.afterchange.spellengine;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.io.*;

import java.util.*;
import java.util.logging.Level;
import java.util.function.Consumer;
import java.util.stream.Stream;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import java.net.URL;
import java.net.URLClassLoader;
import java.net.MalformedURLException;

import java.nio.file.Path;
import java.nio.file.Files;

import com.google.common.collect.Sets;
import com.google.common.collect.SetMultimap;
import com.google.common.collect.LinkedHashMultimap;

import net.kyori.adventure.text.format.NamedTextColor;

import de.slikey.effectlib.EffectManager;


import org.bstats.bukkit.Metrics;

import org.bukkit.*;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.entity.EntityType;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.ConfigurationSection;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.execution.ExecutionCoordinator;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.events.*;
import me.afterchange.spellengine.handlers.*;
import me.afterchange.spellengine.listeners.*;
import me.afterchange.spellengine.util.managers.*;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.spells.targeted.GlowSpell;
import me.afterchange.spellengine.mana.ManaSystem;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.commands.MagicCommands;
import me.afterchange.spellengine.storage.StorageHandler;
import me.afterchange.spellengine.zones.NoMagicZoneManager;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.castmodifiers.ModifierSet;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.recipes.CustomRecipes;
import me.afterchange.spellengine.util.ai.CustomGoalsManager;
import me.afterchange.spellengine.handlers.DeprecationHandler;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.storage.types.NoStorage;
import me.afterchange.spellengine.storage.types.TXTFileStorage;
import me.afterchange.spellengine.storage.types.DatabaseStorage;
import me.afterchange.spellengine.storage.databases.MySQLDatabase;
import me.afterchange.spellengine.storage.databases.SQLiteDatabase;
import me.afterchange.spellengine.storage.Database;
import me.afterchange.spellengine.storage.AsyncStorageHandler;
import me.afterchange.spellengine.volatilecode.ManagerVolatile;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;
import me.afterchange.spellengine.events.SpellLearnEvent.LearnSource;
import me.afterchange.spellengine.spelleffects.trackers.EffectTracker;
import me.afterchange.spellengine.spelleffects.trackers.AsyncEffectTracker;
import me.afterchange.spellengine.spelleffects.effecttypes.EffectLibEffect;
import me.afterchange.spellengine.util.config.expression.ExpressionDictionary;
import me.afterchange.spellengine.spells.targeted.cleanse.util.CleanserManager;

public class SpellEngine extends JavaPlugin {

	// Volatile: read by threads other than the main one (login, chat, storage).
	public static volatile SpellEngine plugin;

	// Increased by each unload, so a callback started before it can tell (see whileLoaded).
	private static volatile int loadGeneration;

	private static final FilenameFilter CLASS_DIRECTORY_FILTER = (File dir, String name) -> name.startsWith("classes");

	private static final List<ClassLoader> classLoaders = new ArrayList<>();

	// Change this when you want to start tweaking the source and fixing bugs
	public static Level DEVELOPER_DEBUG_LEVEL = Level.OFF;

	// Pass this to methods that want spell arguments passed but doesn't have any to be passed
	public static final String[] NULL_ARGS = null;

	private Set<Material> losTransparentBlocks;
	private List<Material> ignoreCastItemDurability;
	private Map<EntityType, String> entityNames;

	// Profiling
	private final Profiler profiler = new Profiler();

	private Map<String, Spell> spells; // Map internal names to spells
	private Map<String, Spell> spellNames; // Map configured names to spells
	private Map<String, Spell> incantations; // Map incantation strings to spells
	private Map<UUID, Spellbook> spellbooks; // Player spellbooks
	private SetMultimap<String, Spell> spellsByTag; // Map of tag -> spell

	private List<Spell> spellsOrdered; // Spells ordered

	// Container vars
	private ManaHandler manaHandler;
	private volatile StorageHandler storageHandler;
	private String storageType;
	private DeprecationHandler deprecationHandler;
	private VolatileCodeHandle volatileCodeHandle;

	private BuffManager buffManager;
	private EffectManager effectManager;
	private BossBarManager bossBarManager;
	private volatile VariableManager variableManager;
	private PassiveManager passiveManager;
	private SpellEffectManager spellEffectManager;
	private ConditionManager conditionManager;
	private NoMagicZoneManager zoneManager;
	private CleanserManager cleanserManager;
	private CustomGoalsManager customGoalsManager;
	private PaperCommandManager<CommandSourceStack> commandManager;
	private ExperienceBarManager expBarManager;

	private ExpressionDictionary expressionDictionary;

	private MagicConfig config;
	private MagicLogger magicLogger;
	private LifeLengthTracker lifeLengthTracker;

	private boolean debug;
	private boolean debugNull;
	private boolean debugNumberFormat;
	private boolean debugExceptions;
	private boolean tabCompleteInternalNames;
	private boolean terminateEffectlibInstances;

	private boolean enableProfiling;
	private boolean checkForUpdates;

	private static final int BSTATS_PLUGIN_ID = 35973;
	private Metrics metrics;
	// Kept across reloads: a reload does not check again right away, and remembers the newer version found.
	private UpdateChecker updateChecker;
	private boolean enableErrorLogging;

	private boolean hideMagicItemTooltips;
	private boolean ignoreCastItemNames;
	private boolean ignoreCastItemAmount;
	private boolean ignoreCastItemEnchants;
	private boolean ignoreCastItemNameColors;
	private boolean ignoreCastItemBreakability;
	private boolean ignoreCastItemColor;
	private boolean ignoreCastItemPotionType;
	private boolean ignoreCastItemTitle;
	private boolean ignoreCastItemAuthor;
	private boolean ignoreCastItemLore;
	private boolean ignoreCastItemCustomModelData;
	private boolean ignoreCastItemItemModel;

	private boolean castOnAnimate;
	private boolean enableManaSystem;
	private boolean ignoreCastPerms;
	private boolean opsHaveAllSpells;
	private boolean ignoreGrantPerms;
	private boolean checkWorldPvpFlag;
	private boolean allowCastWithFist;
	private boolean castWithLeftClick;
	private boolean castWithRightClick;
	private boolean respectItemCooldowns;
	private boolean reverseBowCycleButtons;
	private boolean bowCycleSpellsSneaking;
	private boolean castBoundBowSpellsFromOffhand;
	private boolean allowCycleToNoSpell;

	private boolean checkScoreboardTeams;
	private boolean defaultAllPermsFalse;
	private boolean enableTempGrantPerms;
	private boolean ignoreDefaultBindings;
	private boolean useExpBarAsCastTimeBar;
	private boolean alwaysShowMessageOnCycle;
	private boolean onlyCycleToCastableSpells;
	private boolean ignoreGrantPermsFakeValue;
	private boolean removeUngrantedSpells;
	private boolean cycleSpellsOnOffhandAction;
	private boolean separatePlayerSpellsPerWorld;
	private boolean showStrCostOnMissingReagents;
	private boolean cooldownsPersistThroughReload;

	private int debugLevelOriginal;
	private int debugLevel;
	private int spellIconSlot;
	private int globalRadius;
	private int errorLogLimit;
	private int globalCooldown;
	private int broadcastRange;
	private int effectlibInstanceLimit;

	private long lastReloadTime = 0;

	private NamedTextColor textColor;
	private String textFormat;

	private double losRaySize;
	private boolean losIgnorePassableBlocks;
	private FluidCollisionMode losFluidCollisionMode;

	// Strings
	private String strCantCast;
	private String strCantBind;
	private String strWrongWorld;
	private String strOnCooldown;
	private String strSpellChange;
	private String strUnknownSpell;
	private String strMissingReagents;
	private String strSpellChangeEmpty;
	private String consoleName;

	private String soundFailOnCooldown;
	private String soundFailMissingReagents;

	private volatile boolean loaded = false;
	private boolean unloading = false;

	@Override
	public void onEnable() {
		load();
		initCommands();
		startMetrics();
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
			debug("Could not start bStats: " + throwable);
		}
	}

	public void load() {
		plugin = this;
		unloading = false;

		deprecationHandler = new DeprecationHandler();

		effectManager = new EffectManager(this);
		effectManager.enableDebug(debug);

		// Create storage stuff
		spells = new HashMap<>();
		spellNames = new HashMap<>();
		spellsOrdered = new ArrayList<>();
		spellbooks = new HashMap<>();
		spellsByTag = LinkedHashMultimap.create();
		incantations = new HashMap<>();

		// Make sure directories are created
		getDataFolder().mkdir();
		new File(getDataFolder(), "spellbooks").mkdir();

		saveDefaultConfigFiles();
		config = new MagicConfig();
		if (!config.isLoaded()) {
			SpellEngine.log(Level.SEVERE, "Error in config file, stopping config load");
			return;
		}

		// Construct volatile handler
		volatileCodeHandle = ManagerVolatile.constructVolatileCodeHandler();

		String path = "general.";
		loadGeneralOptions(path);
		enableManaSystem = config.getBoolean("mana.enable-mana-system", false);

		createManagers(path);

		// Call loading event
		Bukkit.getPluginManager().callEvent(new SpellEngineLoadingEvent(this));

		loadMagicItems(path);

		if (config.isSection(path + "recipes")) {
			log("Loading recipes...");
			CustomRecipes.load(config.getSection(path + "recipes"));
			log("..." + CustomRecipes.getRecipes().size() + " recipes loaded");
		}

		// Load spells
		loadSpells();
		if (spells.isEmpty()) {
			SpellEngine.error("No spells loaded!");
			return;
		}

		initPermissions();

		// Load player data using a storage handler
		log("Initializing storage handler...");
		storageHandler = createStorageHandler(path + "storage.");
		storageHandler.initialize();
		log("...done");

		// Load online player spellbooks
		log("Loading online player spellbooks...");
		Util.forEachPlayerOnline(pl -> spellbooks.put(pl.getUniqueId(), new Spellbook(pl)));
		log("...done");

		// Load saved cooldowns
		if (cooldownsPersistThroughReload) {
			SavedCooldowns.restore(new File(getDataFolder(), SavedCooldowns.FILE_NAME));
			log("Restored cooldowns");
		}

		// Setup mana
		if (enableManaSystem) {
			log("Enabling mana system...");

			manaHandler = new ManaSystem(config);

			log("...done");
		} else if (config.contains("mana.enable-mana-system")) {
			// Turned off on purpose: the mana settings are kept for later, not unused.
			config.markUsed("mana");
		}

		registerCastListeners(path);

		// Initialize logger
		if (config.getBoolean(path + "enable-logging", false)) {
			magicLogger = new MagicLogger(this);
		}

		// Setup profiling
		if (enableProfiling) profiler.start();

		if (checkForUpdates) {
			if (updateChecker == null) updateChecker = new UpdateChecker(getPluginMeta().getVersion());
			updateChecker.start();
		}

		// Load external data
		Bukkit.getScheduler().runTaskLater(this, this::loadExternalData, 1);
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

	/**
	 * Reads the options of general.yml that are kept in fields.
	 */
	private void loadGeneralOptions(String path) {
		debug = config.getBoolean(path + "debug", false);
		debugNull = config.getBoolean(path + "debug-null", true);
		debugNumberFormat = config.getBoolean(path + "debug-number-format", true);
		debugExceptions = config.getBoolean(path + "debug-exceptions", true);
		debugLevelOriginal = config.getInt(path + "debug-level", 3);
		debugLevel = debugLevelOriginal;

		tabCompleteInternalNames = config.getBoolean(path + "tab-complete-internal-names", false);
		terminateEffectlibInstances = config.getBoolean(path + "terminate-effectlib-instances", true);

		enableErrorLogging = config.getBoolean(path + "enable-error-logging", true);
		errorLogLimit = config.getInt(path + "error-log-limit", 100);
		enableProfiling = config.getBoolean(path + "enable-profiling", false);
		checkForUpdates = config.getBoolean(path + "update-checker", true);
		broadcastRange = config.getInt(path + "broadcast-range", 20);
		effectlibInstanceLimit = config.getInt(path + "effectlib-instance-limit", 20000);

		opsHaveAllSpells = config.getBoolean(path + "ops-have-all-spells", true);
		defaultAllPermsFalse = config.getBoolean(path + "default-all-perms-false", false);
		ignoreGrantPerms = config.getBoolean(path + "ignore-grant-perms", false);
		ignoreGrantPermsFakeValue = config.getBoolean(path + "ignore-grant-perms-fake-value", true);
		removeUngrantedSpells = config.getBoolean(path + "remove-ungranted-spells", false);
		ignoreCastPerms = config.getBoolean(path + "ignore-cast-perms", false);
		enableTempGrantPerms = config.getBoolean(path + "enable-tempgrant-perms", true);

		separatePlayerSpellsPerWorld = config.getBoolean(path + "separate-player-spells-per-world", false);
		allowCycleToNoSpell = config.getBoolean(path + "allow-cycle-to-no-spell", false);
		reverseBowCycleButtons = config.getBoolean(path + "reverse-bow-cycle-buttons", true);
		castBoundBowSpellsFromOffhand = config.getBoolean(path + "cast-bound-bow-spells-from-offhand", false);
		bowCycleSpellsSneaking = config.getBoolean(path + "bow-cycle-spells-sneaking", true);
		alwaysShowMessageOnCycle = config.getBoolean(path + "always-show-message-on-cycle", false);
		onlyCycleToCastableSpells = config.getBoolean(path + "only-cycle-to-castable-spells", true);
		spellIconSlot = config.getInt(path + "spell-icon-slot", -1);
		allowCastWithFist = config.getBoolean(path + "allow-cast-with-fist", false);
		castWithLeftClick = config.getBoolean(path + "cast-with-left-click", true);
		castWithRightClick = config.getBoolean(path + "cast-with-right-click", false);
		respectItemCooldowns = config.getBoolean(path + "respect-item-cooldowns", false);
		cycleSpellsOnOffhandAction = config.getBoolean(path + "cycle-spells-with-offhand-action", false);

		ignoreDefaultBindings = config.getBoolean(path + "ignore-default-bindings", false);
		ignoreCastItemEnchants = config.getBoolean(path + "ignore-cast-item-enchants", true);
		ignoreCastItemNames = config.getBoolean(path + "ignore-cast-item-names", false);
		ignoreCastItemAmount = config.getBoolean(path + "ignore-cast-item-amount", true);
		ignoreCastItemNameColors = config.getBoolean(path + "ignore-cast-item-name-colors", false);
		ignoreCastItemBreakability = config.getBoolean(path + "ignore-cast-item-breakability", true);
		ignoreCastItemColor = config.getBoolean(path + "ignore-cast-item-color", true);
		ignoreCastItemPotionType = config.getBoolean(path + "ignore-cast-item-potion-types", true);
		ignoreCastItemTitle = config.getBoolean(path + "ignore-cast-item-title", true);
		ignoreCastItemAuthor = config.getBoolean(path + "ignore-cast-item-author", true);
		ignoreCastItemLore = config.getBoolean(path + "ignore-cast-item-lore", true);
		ignoreCastItemCustomModelData = config.getBoolean(path + "ignore-cast-item-custom-model-data", true);
		ignoreCastItemItemModel = config.getBoolean(path + "ignore-cast-item-item-model", true);
		ignoreCastItemDurability = Util.getMaterialList(config.getStringList(path + "ignore-cast-item-durability", new ArrayList<>()), ArrayList::new);

		checkWorldPvpFlag = config.getBoolean(path + "check-world-pvp-flag", true);
		checkScoreboardTeams = config.getBoolean(path + "check-scoreboard-teams", false);
		showStrCostOnMissingReagents = config.getBoolean(path + "show-str-cost-on-missing-reagents", true);
		losTransparentBlocks = Util.getMaterialList(config.getStringList(path + "los-transparent-blocks", new ArrayList<>()), HashSet::new);
		if (losTransparentBlocks.isEmpty()) {
			losTransparentBlocks.add(Material.AIR);
			losTransparentBlocks.add(Material.VOID_AIR);
			losTransparentBlocks.add(Material.CAVE_AIR);
		}
		losRaySize = config.getDouble(path + "los-ray-size", 0.2);
		losIgnorePassableBlocks = config.getBoolean(path + "los-ignore-passable-blocks", true);
		try {
			losFluidCollisionMode = FluidCollisionMode.valueOf(config.getString(path + "los-fluid-collision-mode", "ALWAYS").toUpperCase());
		} catch (IllegalArgumentException e) {
			losFluidCollisionMode = FluidCollisionMode.ALWAYS;
		}
		globalRadius = config.getInt(path + "global-radius", 500);
		globalCooldown = config.getInt(path + "global-cooldown", 500);
		castOnAnimate = config.getBoolean(path + "cast-on-animate", false);
		useExpBarAsCastTimeBar = config.getBoolean(path + "use-exp-bar-as-cast-time-bar", true);
		cooldownsPersistThroughReload = config.getBoolean(path + "cooldowns-persist-through-reload", true);

		entityNames = new HashMap<>();
		if (config.contains(path + "entity-names")) {
			Set<String> keys = config.getSection(path + "entity-names").getKeys(false);
			for (String key : keys) {
				EntityType entityType = MobUtil.getEntityType(key);
				if (entityType == null) continue;
				entityNames.put(entityType, config.getString(path + "entity-names." + key, ""));
			}
		}

		textColor = Util.getLegacyColor(config.getString(path + "text-color", null), NamedTextColor.DARK_AQUA);
		textFormat = config.getString(path + "text-format", "<" + textColor + "><text></" + textColor + ">");

		soundFailOnCooldown = config.getString(path + "sound-on-cooldown", null);
		soundFailMissingReagents = config.getString(path + "sound-missing-reagents", null);

		strUnknownSpell = config.getString(path + "str-unknown-spell", "You do not know a spell with that name.");
		strSpellChange = config.getString(path + "str-spell-change", "You are now using the %s spell.");
		strSpellChangeEmpty = config.getString(path + "str-spell-change-empty", "You are no longer using a spell.");
		strOnCooldown = config.getString(path + "str-on-cooldown", "That spell is on cooldown (%c seconds remaining).");
		strMissingReagents = config.getString(path + "str-missing-reagents", "You do not have the reagents for that spell.");
		strCantCast = config.getString(path + "str-cant-cast", "You can't cast that spell right now.");
		strCantBind = config.getString(path + "str-cant-bind", "You cannot bind that spell to that item.");
		strWrongWorld = config.getString(path + "str-wrong-world", "You cannot cast that spell here.");
		consoleName = config.getString(path + "console-name", "Admin");
	}

	/**
	 * Creates the managers that do not depend on spells.
	 */
	private void createManagers(String path) {
		zoneManager = new NoMagicZoneManager();
		cleanserManager = new CleanserManager();
		customGoalsManager = new CustomGoalsManager();
		buffManager = new BuffManager(config.getInt(path + "buff-check-interval", 1));
		expBarManager = new ExperienceBarManager();
		bossBarManager = new BossBarManager();
		lifeLengthTracker = new LifeLengthTracker();
		expressionDictionary = new ExpressionDictionary();
	}

	/**
	 * Loads the magic items of general.yml.
	 */
	private void loadMagicItems(String path) {
		log("Loading magic items...");
		hideMagicItemTooltips = config.getBoolean(path + "hide-magic-items-tooltips", false);
		if (hideMagicItemTooltips) log("... hiding tooltips!");

		MagicItems.getMagicItems().clear();
		String itemStr = "magic-items";
		if (config.contains(path + itemStr)) {
			Set<String> magicItems = config.getKeys(path + itemStr);
			String str;
			MagicItem magicItem;
			ConfigurationSection section;
			if (magicItems != null) {
				for (String key : magicItems) {
					if (config.isString(path + itemStr + "." + key)) {
						str = config.getString(path + itemStr + "." + key, null);
						if (str == null) continue;

						magicItem = MagicItems.getMagicItemFromString(str);
						if (magicItem != null) MagicItems.getMagicItems().put(key, magicItem);
						else SpellEngine.error("Invalid magic item: " + key + ": " + str);

					} else if (config.isSection(path + itemStr + "." + key)) {
						section = config.getSection(path + itemStr + "." + key);
						if (section == null) continue;

						magicItem = MagicItems.getMagicItemFromSection(section);
						if (magicItem != null) MagicItems.getMagicItems().put(key, magicItem);
						else SpellEngine.error("Invalid magic item: " + key + ": (section)");

					} else SpellEngine.error("Invalid magic item: " + key);
				}
			}
		}
		log("..." + MagicItems.getMagicItems().size() + " magic items loaded");
	}

	/**
	 * Registers the listeners that cast spells from items, clicks and dance sequences.
	 */
	private void registerCastListeners(String path) {
		log("Loading cast listeners...");
		registerEvents(new MagicPlayerListener());
		registerEvents(new MagicSpellListener());
		registerEvents(new CastListener());

		LeftClickListener leftClickListener = new LeftClickListener();
		if (leftClickListener.hasLeftClickCastItems()) registerEvents(leftClickListener);

		RightClickListener rightClickListener = new RightClickListener();
		if (rightClickListener.hasRightClickCastItems()) registerEvents(rightClickListener);

		ConsumeListener consumeListener = new ConsumeListener();
		if (consumeListener.hasConsumeCastItems()) registerEvents(consumeListener);
		if (config.getBoolean(path + "enable-dance-casting", true)) new DanceCastListener(this, config);

		log("...done");
	}

	/**
	 * Turns off every spell and its spell effects.
	 */
	private void turnOffSpells() {
		for (Spell spell : spells.values()) {
			EffectPosition position;
			List<SpellEffect> spellEffects;
			Iterator<SpellEffect> iterator;
			SpellEffect effect;
			if (spell.getEffects() != null) {
				for (Map.Entry<EffectPosition, List<SpellEffect>> entry : spell.getEffects().entrySet()) {
					if (entry == null) continue;

					position = entry.getKey();
					spellEffects = entry.getValue();
					if (position == null || spellEffects == null) continue;

					iterator = spellEffects.iterator();
					while (iterator.hasNext()) {
						effect = iterator.next();
						effect.turnOff();
						iterator.remove();
					}
				}
			}

			spell.turnOff();
		}
	}

	/**
	 * Clears the loaded spells, options and managers, so nothing outlives the unload.
	 */
	private void clearLoadedState() {
		spells.clear();
		spells = null;
		spellNames.clear();
		spellNames = null;
		spellsOrdered.clear();
		spellsOrdered = null;
		spellbooks.clear();
		spellbooks = null;
		spellsByTag.clear();
		spellsByTag = null;
		incantations.clear();
		incantations = null;
		// These may never have been set if load() stopped early on a config error.
		if (entityNames != null) {
			entityNames.clear();
			entityNames = null;
		}
		if (losTransparentBlocks != null) {
			losTransparentBlocks.clear();
			losTransparentBlocks = null;
		}
		if (ignoreCastItemDurability != null) {
			ignoreCastItemDurability.clear();
			ignoreCastItemDurability = null;
		}

		profiler.stop();

		if (manaHandler != null) {
			manaHandler.disable();
			manaHandler = null;
		}

		if (zoneManager != null) {
			zoneManager.disable();
			zoneManager = null;
		}

		if (magicLogger != null) {
			magicLogger.disable();
			magicLogger = null;
		}

		if (variableManager != null) {
			variableManager.disable();
			variableManager = null;
		}

		if (bossBarManager != null) {
			bossBarManager.disable();
			bossBarManager = null;
		}

		if (volatileCodeHandle != null) {
			volatileCodeHandle = null;
		}

		config = null;
		consoleName = null;
		strCantCast = null;
		strCantBind = null;
		expBarManager = null;
		strOnCooldown = null;
		strWrongWorld = null;
		strSpellChange = null;
		strUnknownSpell = null;
		cleanserManager = null;
		lifeLengthTracker = null;
		deprecationHandler = null;
		customGoalsManager = null;
		strMissingReagents = null;
		strSpellChangeEmpty = null;
		soundFailOnCooldown = null;
		expressionDictionary = null;
		soundFailMissingReagents = null;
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

	private void initializeSpells() {
		log("Initializing spells...");

		Iterator<Map.Entry<String, Spell>> it = spells.entrySet().iterator();
		while (it.hasNext()) {
			Spell spell = it.next().getValue();

			DependsOn dependsOn = spell.getClass().getAnnotation(DependsOn.class);
			if (dependsOn != null && !Util.checkPluginsEnabled(dependsOn.value())) {
				spellsOrdered.remove(spell);
				it.remove();

				SpellEngine.error(spell.getClass().getSimpleName() + " '" + spell.internalName + "' could not be loaded.");
				continue;
			}

			spellNames.put(Util.getPlainString(Util.getMiniMessage(spell.getName().toLowerCase())), spell);

			for (String tag : spell.getTags())
				spellsByTag.put(tag, spell);

			String[] aliases = spell.getAliases();
			if (aliases != null) {
				for (String alias : aliases) {
					if (!spellNames.containsKey(alias.toLowerCase())) spellNames.put(alias.toLowerCase(), spell);
				}
			}

			List<String> incs = spell.getIncantations();
			if (incs != null && !incs.isEmpty()) {
				for (String s : incs) {
					incantations.put(s.toLowerCase(), spell);
				}
			}
		}

		spells.values().forEach(Spell::initialize);

		zoneManager.load(config);
		if (!incantations.isEmpty()) registerEvents(new MagicChatListener());

		log("...done");
	}

	private void loadExternalData() {
		log("Loading external data...");

		initializeSpells();
		loadVariables();
		loadSpellEffects();
		loadConditions();
		loadPassiveListeners();

		log("...done");

		// Call loaded event
		Bukkit.getPluginManager().callEvent(new SpellEngineLoadedEvent(this));
		loaded = true;

		deprecationHandler.printDeprecationNotices();
		reportUnknownOptions();

		log("SpellEngine loading complete!");
	}

	/**
	 * Warns about the options written in the configuration files that nothing read: usually typos.
	 */
	private void reportUnknownOptions() {
		// Only read when a spell needs them.
		if (spells.values().stream().noneMatch(GlowSpell.class::isInstance)) config.markUsed("general.glow-spell-scoreboard-teams");

		boolean warn = config.getBoolean("general.warn-unknown-options", true);
		config.getUsage().stop();
		if (!warn) return;

		List<ConfigUsage.UnknownOption> unknown = getUnknownOptions();
		if (unknown.isEmpty()) return;

		getLogger().warning(unknown.size() + " option" + (unknown.size() == 1 ? " is never read and has" : "s are never read and have") + " no effect:"
			+ " a typo, an option of another spell or effect type, or an option that only applies with another setting"
			+ " (warn-unknown-options: false in general.yml hides this).");
		for (ConfigUsage.UnknownOption option : unknown) getLogger().warning("  " + option);
	}

	/**
	 * @return the options written in the configuration files that nothing read during the last load
	 */
	public static List<ConfigUsage.UnknownOption> getUnknownOptions() {
		// Spells that failed to load already reported why.
		return plugin.config.getUsage().findUnknownOptions(path -> {
			if (!path.startsWith("spells.")) return false;
			String name = path.substring("spells.".length());
			int dot = name.indexOf('.');
			if (dot >= 0) name = name.substring(0, dot);
			return getSpellByInternalName(name) == null;
		});
	}

	private void loadVariables() {
		// Load variables
		log("Loading variables...");
		String path = "general.";
		ConfigurationSection varSec = null;
		if (config.contains(path + "variables") && config.isSection(path + "variables")) {
			varSec = config.getSection(path + "variables");
		}
		variableManager = new VariableManager();

		// Call variable event
		Bukkit.getPluginManager().callEvent(new VariablesLoadingEvent(plugin, variableManager));

		variableManager.loadVariables(varSec);

		spells.values().forEach(Spell::initializeVariables);

		if (!variableManager.getVariables().isEmpty()) registerEvents(new VariableListener());

		log("...variable meta types loaded: " + variableManager.getMetaVariables().size());
		log("...variable types loaded: " + variableManager.getVariableTypes().size());
		log("...variables loaded: " + (variableManager.getVariables().size() - variableManager.getMetaVariables().size()));
	}

	private void loadSpellEffects() {
		// Load spell effects
		log("Loading spell effect types...");
		spellEffectManager = new SpellEffectManager();

		// Call spell effect event
		Bukkit.getPluginManager().callEvent(new SpellEffectsLoadingEvent(plugin, spellEffectManager));

		spells.values().forEach(Spell::initializeSpellEffects);

		log("...spell effect types loaded: " + spellEffectManager.getSpellEffects().size());
	}

	private void loadConditions() {
		// Load conditions
		log("Loading conditions...");
		conditionManager = new ConditionManager();

		// Call condition event
		Bukkit.getPluginManager().callEvent(new ConditionsLoadingEvent(plugin, conditionManager));

		for (Spell spell : spells.values()) {
			spell.initializeModifiers();
		}

		if (enableManaSystem) {
			// setup mana bar conditions
			manaHandler.initialize();

			// Setup online player mana bars
			Util.forEachPlayerOnline(p -> manaHandler.createManaBar(p));
		}

		ModifierSet.initializeModifierListeners();
		log("...conditions loaded: " + conditionManager.getConditions().size());
	}

	private void loadPassiveListeners() {
		// Load passive listeners
		log("Loading passive listeners...");
		passiveManager = new PassiveManager();

		// Call passive event
		Bukkit.getPluginManager().callEvent(new PassiveListenersLoadingEvent(plugin, passiveManager));

		for (Spell spell : spells.values()) {
			if (!(spell instanceof PassiveSpell)) continue;
			((PassiveSpell) spell).initializeListeners();
		}

		log("...passive listeners loaded: " + passiveManager.getListeners().size());
	}

	private static final int LONG_LOAD_THRESHOLD = 50;
	// DEBUG INFO: level 2, loaded spell spellName
	private void loadSpells() {
		log("Loading spells...");

		long startTimePre = System.currentTimeMillis();

		// Load classes from folders inside the plugin
		for (File directoryFile : getDataFolder().listFiles(CLASS_DIRECTORY_FILTER)) {
			if (!directoryFile.isDirectory()) continue;

			classLoaders.add(createSpellClassLoader(directoryFile));
		}

		// Load classes from the plugin folder
		classLoaders.add(createSpellClassLoader(getDataFolder()));

		// Get spells from config
		Set<String> spellKeys = config.getSpellKeys();
		if (spellKeys == null) return;

		Map<String, Constructor<? extends Spell>> constructors = new HashMap<>();
		// Spell classes that use a plugin that is not installed, with the class that was missing.
		Map<String, String> missingClasses = new HashMap<>();

		long startTime;
		long elapsed;
		long finalElapsed;

		String className;
		String permName;

		Constructor<? extends Spell> constructor;
		Class<? extends Spell> spellClass;
		Spell spell;

		for (String spellName : spellKeys) {
			if (!config.getBoolean("spells." + spellName + ".enabled", true)) continue;
			startTime = System.currentTimeMillis();
			className = "";
			if (config.contains("spells." + spellName + ".spell-class")) className = config.getString("spells." + spellName + ".spell-class", "");

			if (className == null || className.isEmpty()) {
				error("Spell '" + spellName + "' does not have a spell-class property");
				continue;
			}

			if (className.startsWith(".")) className = "me.afterchange.spellengine.spells" + className;

			constructor = constructors.get(className);

			// Load spell class
			if (constructor == null) {
				for (ClassLoader cl : classLoaders) {
					try {
						spellClass = cl.loadClass(className).asSubclass(Spell.class);
					} catch (ClassNotFoundException e) {
						continue;
					}

					try {
						constructor = spellClass.getConstructor(MagicConfig.class, String.class);
					} catch (NoSuchMethodException e) {
						continue;
					} catch (LinkageError e) {
						// The class uses another plugin (WorldEdit...) that is not installed.
						missingClasses.put(className, e.getMessage());
						continue;
					}

					constructor.setAccessible(true);
					constructors.put(className, constructor);
				}
			}

			constructor = constructors.get(className);
			if (constructor == null) {
				String missing = missingClasses.get(className);
				if (missing != null) {
					error("Unable to load spell " + spellName + ": " + className + " needs a plugin that is not installed (missing class " + missing.replace('/', '.') + ")");
					continue;
				}

				error("Unable to load spell " + spellName + " (missing/malformed class " + className + ')');
				continue;
			}

			try {
				spell = constructor.newInstance(config, spellName);
			} catch (Exception | LinkageError e) {
				error("Unable to load spell " + spellName + " (general error)", e);
				continue;
			}

			spells.put(spellName.toLowerCase(), spell);
			spellsOrdered.add(spell);

			// Done
			debug(2, "Loaded spell: " + spellName);

			elapsed = System.currentTimeMillis() - startTime;
			// The first load also pays for loading the classes, so only reloads are timed per spell.
			if (lastReloadTime != 0 && elapsed > LONG_LOAD_THRESHOLD) getLogger().warning("Spell '" + spellName + "' took " + elapsed + "ms to load");
		}

		finalElapsed = System.currentTimeMillis() - startTimePre;
		if (lastReloadTime != 0) log("Spells loaded in " + finalElapsed + "ms (previous load: " + lastReloadTime + "ms)");
		lastReloadTime = finalElapsed;

		log("...spells loaded: " + spells.size());
	}

	private void initPermissions() {
		log("Initializing permissions...");
		SpellPermissions.register(spellsOrdered, config, defaultAllPermsFalse, areTempGrantPermsEnabled());
		log("...permissions initialized.");
	}

	public static List<ClassLoader> getClassLoaders() {
		return classLoaders;
	}

	// Create class loader with jar files within the directory
	public ClassLoader createSpellClassLoader(File dataFolder) {
		final List<File> jarList = new ArrayList<>();
		for (File file : dataFolder.listFiles()) {
			if (file.getName().endsWith(".jar")) jarList.add(file);
		}
		return createSpellClassLoader(jarList, dataFolder);
	}

	// Create class loader
	public ClassLoader createSpellClassLoader(List<File> jarList, File dataFolder) {
		URL[] urls = new URL[jarList.size() + 1];
		ClassLoader cl = null;
		try {
			urls[0] = dataFolder.toURI().toURL();
			for (int i = 1; i <= jarList.size(); i++) {
				urls[i] = jarList.get(i - 1).toURI().toURL();
			}
			cl = new URLClassLoader(urls, getClassLoader());
		} catch (MalformedURLException e) {
			error("Failed to create the spell class loader.", e);
		}

		return cl;
	}

	public static void setupEffectlib() {
		if (plugin.effectManager != null) return;
		plugin.effectManager = new EffectManager(plugin);
		plugin.effectManager.enableDebug(plugin.debug);
	}

	public static void disposeEffectlib() {
		if (plugin.effectManager == null) return;
		plugin.effectManager.cancel(true);
		plugin.effectManager.dispose();
		plugin.effectManager = null;
	}

	public static void resetEffectlib() {
		for (Spell s : SpellEngine.getSpells().values()) {
			Set<EffectTracker> effectTrackers = s.getEffectTrackers();
			for (EffectTracker tracker : effectTrackers) {
				if (!(tracker.getEffect() instanceof EffectLibEffect)) continue;
				tracker.stop();
			}

			Set<AsyncEffectTracker> asyncEffectTrackers = s.getAsyncEffectTrackers();
			for (AsyncEffectTracker tracker : asyncEffectTrackers) {
				if (!(tracker.getEffect() instanceof EffectLibEffect)) continue;
				tracker.stop();
			}
		}
	}

	public static boolean isLoaded() {
		SpellEngine instance = plugin;
		return instance != null && instance.loaded;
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

	/**
	 * @return whether SpellEngine is being unloaded (or is disabled), during which no subspell is cast
	 */
	public static boolean isUnloading() {
		return plugin == null || plugin.unloading;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return the SpellEngine plugin
	 */
	public static SpellEngine getInstance() {
		return plugin;
	}

	/**
	 * Gets all the spells currently loaded
	 * @return a Collection of Spell objects
	 */
	public static Collection<Spell> spells() {
		return plugin.spells.values();
	}

	/**
	 * Gets a spell by its internal name (the key name in the config file)
	 * @param spellName the internal name of the spell to find
	 * @return {@link Spell} found, or null if no spell with that name was found
	 */
	public static Spell getSpellByInternalName(String spellName) {
		return plugin.spells.get(spellName.toLowerCase());
	}

	/**
	 * Gets a spell by its in-game name (<code>aliases</code>, the name specified with the <code>name</code>
	 * config option, or the internal spell name if <code>name</code> was not specified).
	 * @param spellName the in-game name of the spell to find
	 * @return {@link Spell} found, or null if no spell with that name was found
	 */
	public static Spell getSpellByInGameName(String spellName) {
		return plugin.spellNames.get(spellName.toLowerCase());
	}

	/**
	 * Gets a spell by its internal name, <code>aliases</code> or <code>name</code>).
	 * @param spellName the name of the spell to find
	 * @return {@link Spell} found, or null
	 */
	public static Spell getSpellByName(String spellName) {
		Spell spell = getSpellByInternalName(spellName);
		return spell == null ? getSpellByInGameName(spellName) : spell;
	}

	/**
	 * Gets a player's spellbook, which contains known spells and handles spell permissions.
	 * If a player does not have a spellbook, one will be created.
	 * @param player the player to get a spellbook for
	 * @return the player's spellbook
	 */
	public static Spellbook getSpellbook(Player player) {
		return plugin.spellbooks.computeIfAbsent(player.getUniqueId(), uuid -> new Spellbook(player));
	}

	public static NamedTextColor getLegacyTextColor() {
		return plugin.textColor;
	}

	public static String getTextFormat() {
		return plugin.textFormat;
	}

	/**
	 * Gets a list of blocks that are considered transparent
	 * @return set of block types
	 */
	public static Set<Material> getTransparentBlocks() {
		return plugin.losTransparentBlocks;
	}

	public static double getLosRaySize() {
		return plugin.losRaySize;
	}

	public static boolean isIgnoringPassableBlocks() {
		return plugin.losIgnorePassableBlocks;
	}

	public static FluidCollisionMode getFluidCollisionMode() {
		return plugin.losFluidCollisionMode;
	}

	/**
	 * Gets a map of entity types and their configured names, to be used when sending messages to players
	 * @return the map
	 */
	public static Map<EntityType, String> getEntityNames() {
		return plugin.entityNames;
	}

	/**
	 * Checks whether to ignore the durability on the given type when using it as a cast item.
	 * @param type the type to check
	 * @return whether to ignore durability
	 */
	public static boolean ignoreCastItemDurability(Material type) {
		return plugin.ignoreCastItemDurability != null && plugin.ignoreCastItemDurability.contains(type);
	}

	public static boolean ignoreCastItemEnchants() {
		return plugin.ignoreCastItemEnchants;
	}

	public static boolean ignoreCastItemAmount() {
		return plugin.ignoreCastItemAmount;
	}

	public static boolean ignoreCastItemBreakability() {
		return plugin.ignoreCastItemBreakability;
	}

	public static boolean ignoreCastItemColor() {
		return plugin.ignoreCastItemColor;
	}

	public static boolean ignoreCastItemPotionType() {
		return plugin.ignoreCastItemPotionType;
	}

	public static boolean ignoreCastItemTitle() {
		return plugin.ignoreCastItemTitle;
	}

	public static boolean ignoreCastItemAuthor() {
		return plugin.ignoreCastItemAuthor;
	}

	public static boolean ignoreCastItemLore() {
		return plugin.ignoreCastItemLore;
	}

	public static boolean ignoreCastItemCustomModelData() {
		return plugin.ignoreCastItemCustomModelData;
	}

	public static boolean ignoreCastItemItemModel() {
		return plugin.ignoreCastItemItemModel;
	}

	public static boolean ignoreCastItemNames() {
		return plugin.ignoreCastItemNames;
	}

	public static boolean ignoreCastItemNameColors() {
		return plugin.ignoreCastItemNameColors;
	}

	public static boolean showStrCostOnMissingReagents() {
		return plugin.showStrCostOnMissingReagents;
	}

	public static boolean hideMagicItemTooltips() {
		return plugin.hideMagicItemTooltips;
	}

	public static boolean isManaSystemEnabled() {
		return plugin.enableManaSystem;
	}

	public static boolean isDebug() {
		return plugin.debug;
	}

	public static boolean isDebugNull() {
		return plugin.debugNull;
	}

	public static boolean isDebugNumberFormat() {
		return plugin.debugNumberFormat;
	}

	public static boolean isDebugExceptions() {
		return plugin.debugExceptions;
	}

	public static boolean areBowCycleButtonsReversed() {
		return plugin.reverseBowCycleButtons;
	}

	public static boolean canBowCycleSpellsSneaking() {
		return plugin.bowCycleSpellsSneaking;
	}

	public static boolean castBoundBowSpellsFromOffhand() {
		return plugin.castBoundBowSpellsFromOffhand;
	}

	public static boolean tabCompleteInternalNames() {
		return plugin.tabCompleteInternalNames;
	}

	public static boolean shouldTerminateEffectlibEffects() {
		return plugin.terminateEffectlibInstances;
	}

	public static boolean isCastingOnAnimate() {
		return plugin.castOnAnimate;
	}

	public static boolean isCyclingSpellsOnOffhandAction() {
		return plugin.cycleSpellsOnOffhandAction;
	}

	public static boolean canCastWithFist() {
		return plugin.allowCastWithFist;
	}

	public static boolean arePlayerSpellsSeparatedPerWorld() {
		return plugin.separatePlayerSpellsPerWorld;
	}

	public static int getBroadcastRange() {
		return plugin.broadcastRange;
	}

	public static int getEffectlibInstanceLimit() {
		return plugin.effectlibInstanceLimit;
	}

	public static int getSpellIconSlot() {
		return plugin.spellIconSlot;
	}

	public static int getGlobalRadius() {
		return plugin.globalRadius;
	}

	public static int getGlobalCooldown() {
		return plugin.globalCooldown;
	}

	public static int getDebugLevelOriginal() {
		return plugin.debugLevelOriginal;
	}

	public static int getDebugLevel() {
		return plugin.debugLevel;
	}

	public static int getErrorLogLimit() {
		return plugin.errorLogLimit;
	}

	public static void setDebug(boolean debug) {
		plugin.debug = debug;
	}

	public static void setDebugLevel(int level) {
		plugin.debugLevel = level;
	}

	public static boolean hasProfilingEnabled() {
		return plugin.profiler.isRunning();
	}

	public static boolean hasCastPermsIgnored() {
		return plugin.ignoreCastPerms;
	}

	public static boolean grantOpsAllSpells() {
		return plugin.opsHaveAllSpells;
	}

	public static boolean ignoreGrantPerms() {
		return plugin.ignoreGrantPerms;
	}

	public static boolean canCastWithLeftClick() {
		return plugin.castWithLeftClick;
	}

	public static boolean canCastWithRightClick() {
		return plugin.castWithRightClick;
	}

	public static boolean isRespectingItemCooldowns() {
		return plugin.respectItemCooldowns;
	}

	public static boolean profilingEnabled() {
		return plugin.profiler.isRunning();
	}

	public static boolean errorLoggingEnabled() {
		return plugin.enableErrorLogging;
	}

	public static boolean canCycleToNoSpell() {
		return plugin.allowCycleToNoSpell;
	}

	public static boolean checkScoreboardTeams() {
		return plugin.checkScoreboardTeams;
	}

	public static boolean areTempGrantPermsEnabled() {
		return plugin.enableTempGrantPerms;
	}

	public static boolean checkWorldPvpFlag() {
		return plugin.checkWorldPvpFlag;
	}

	public static boolean ignoreGrantPermsFakeValue() {
		return plugin.ignoreGrantPermsFakeValue;
	}

	/**
	 * @return whether spells are removed from spellbooks once their grant permission is gone
	 */
	public static boolean removeUngrantedSpells() {
		return plugin.removeUngrantedSpells && !plugin.ignoreGrantPerms;
	}

	public static boolean ignoreDefaultBindings() {
		return plugin.ignoreDefaultBindings;
	}

	public static boolean useExpBarAsCastTimeBar() {
		return plugin.useExpBarAsCastTimeBar;
	}

	public static boolean showMessageOnCycle() {
		return plugin.alwaysShowMessageOnCycle;
	}

	public static boolean cycleToCastableSpells() {
		return plugin.onlyCycleToCastableSpells;
	}

	public static boolean cooldownsPersistThroughReload() {
		return plugin.cooldownsPersistThroughReload;
	}

	public static String getCantCastMessage() {
		return plugin.strCantCast;
	}

	public static String getCantBindMessage() {
		return plugin.strCantBind;
	}

	public static String getWrongWorldMessage() {
		return plugin.strWrongWorld;
	}

	public static String getOnCooldownMessage() {
		return plugin.strOnCooldown;
	}

	public static String getSpellChangeMessage() {
		return plugin.strSpellChange;
	}

	public static String getUnknownSpellMessage() {
		return plugin.strUnknownSpell;
	}

	public static String getMissingReagentsMessage() {
		return plugin.strMissingReagents;
	}

	public static String getSpellChangeEmptyMessage() {
		return plugin.strSpellChangeEmpty;
	}

	public static String getConsoleName() {
		return plugin.consoleName;
	}

	public static String getCooldownSound() {
		return plugin.soundFailOnCooldown;
	}

	public static String getMissingReagentsSound() {
		return plugin.soundFailMissingReagents;
	}

	/**
	 * Gets the handler for no-magic zones.
	 * @return the no-magic zone handler
	 */
	public static NoMagicZoneManager getNoMagicZoneManager() {
		return plugin.zoneManager;
	}

	/**
	 * Gets the handler for CleanseSpell cleansers.
	 * @return the CleanseSpell cleanser handler
	 */
	public static CleanserManager getCleanserManager() {
		return plugin.cleanserManager;
	}

	/**
	 * Gets the handler for mob goals.
	 * @return the mob goals handler
	 */
	public static CustomGoalsManager getCustomGoalsManager() {
		return plugin.customGoalsManager;
	}

	public static BuffManager getBuffManager() {
		return plugin.buffManager;
	}

	/**
	 * Gets the mana handler, which handles all mana transactions.
	 * @return the mana handler
	 */
	public static ManaHandler getManaHandler() {
		return plugin.manaHandler;
	}

	public static VolatileCodeHandle getVolatileCodeHandler() {
		return plugin.volatileCodeHandle;
	}

	public static ExperienceBarManager getExpBarManager() {
		return plugin.expBarManager;
	}

	public static BossBarManager getBossBarManager() {
		return plugin.bossBarManager;
	}

	public static ConditionManager getConditionManager() {
		return plugin.conditionManager;
	}

	public static PassiveManager getPassiveManager() {
		return plugin.passiveManager;
	}

	public static SpellEffectManager getSpellEffectManager() {
		return plugin.spellEffectManager;
	}

	public static ExpressionDictionary getExpressionDictionary() {
		return plugin.expressionDictionary;
	}

	/**
	 * Creates the storage handler set in general.yml. Falls back to text files if the configuration is invalid.
	 */
	private StorageHandler createStorageHandler(String path) {
		String type = config.getString(path + "type", "txt").toLowerCase();
		String tablePrefix = config.getString(path + "table-prefix", "spellengine_");

		// The settings of the other storage types are not read, but they are not mistakes either.
		for (String other : List.of("sqlite", "mysql"))
			if (!other.equals(type)) config.markUsed(path + other);

		if (type.equals("none")) {
			storageType = type;
			log("...spellbooks are not saved (storage type 'none')...");
			return new NoStorage(this);
		}

		try {
			AsyncStorageHandler storage = createStorage(type, tablePrefix, path);
			storageType = type;
			if (!type.equals("txt")) log("...using " + type + " storage...");
			return storage;
		} catch (IllegalArgumentException e) {
			error(e.getMessage() + " Or use 'none' to save no spellbooks. Using txt storage.");
			storageType = "txt";
			return new TXTFileStorage(this);
		}
	}

	/**
	 * Creates a storage of the given type with the settings of general.yml, without initializing it.
	 *
	 * @param type txt, sqlite or mysql
	 * @throws IllegalArgumentException if the type or the table prefix is invalid
	 */
	public static AsyncStorageHandler createStorage(String type) {
		String path = "general.storage.";
		return plugin.createStorage(type.toLowerCase(), plugin.config.getString(path + "table-prefix", "spellengine_"), path);
	}

	private AsyncStorageHandler createStorage(String type, String tablePrefix, String path) {
		Database database = switch (type) {
			case "txt" -> null;
			case "sqlite" -> new SQLiteDatabase(new File(getDataFolder(), config.getString(path + "sqlite.file", "spellbooks.db")));
			case "mysql" -> new MySQLDatabase(
				config.getString(path + "mysql.host", "localhost"),
				config.getInt(path + "mysql.port", 3306),
				config.getString(path + "mysql.database", "spellengine"),
				config.getString(path + "mysql.username", "spellengine"),
				config.getString(path + "mysql.password", ""),
				config.getString(path + "mysql.properties", "")
			);
			default -> throw new IllegalArgumentException("Invalid storage type '" + type + "': use txt, sqlite or mysql.");
		};
		if (database == null) return new TXTFileStorage(this);
		return new DatabaseStorage(this, database, tablePrefix);
	}

	/**
	 * @return the storage type set in general.yml and in use: txt, sqlite, mysql or none
	 */
	public static String getStorageType() {
		return plugin.storageType;
	}

	/**
	 * @return the storage, or {@code null} while SpellEngine is not loaded. Safe to call from any thread.
	 */
	public static StorageHandler getStorageHandler() {
		SpellEngine instance = plugin;
		return instance == null ? null : instance.storageHandler;
	}

	/**
	 * @return the variable manager, or {@code null} while SpellEngine is not loaded. Safe to call from any thread.
	 */
	public static VariableManager getVariableManager() {
		SpellEngine instance = plugin;
		return instance == null ? null : instance.variableManager;
	}

	public static LifeLengthTracker getLifeLengthTracker() {
		return plugin.lifeLengthTracker;
	}

	public static DeprecationHandler getDeprecationManager() {
		return plugin.deprecationHandler;
	}

	public static Map<UUID, Spellbook> getSpellbooks() {
		return plugin.spellbooks;
	}

	public static Map<String, Spell> getSpells() {
		return plugin.spells;
	}

	public static List<Spell> getSpellsOrdered() {
		return plugin.spellsOrdered;
	}

	public static SetMultimap<String, Spell> getSpellsByTag() {
		return plugin.spellsByTag;
	}

	public static Map<String, Spell> getSpellNames() {
		return plugin.spellNames;
	}

	public static Map<String, Spell> getIncantations() {
		return plugin.incantations;
	}

	public static Map<String, Long> getProfilingTotalTime() {
		return plugin.profiler.getTotalTimes();
	}

	public static Map<String, Integer> getProfilingRuns() {
		return plugin.profiler.getRuns();
	}

	/**
	 * @return the profiler measuring spell casts, event handlers and passive tick triggers
	 */
	public static Profiler getProfiler() {
		return plugin.profiler;
	}

	public static EffectManager getEffectManager() {
		return plugin.effectManager;
	}

	public static PaperCommandManager<CommandSourceStack> getCommandManager() {
		return plugin.commandManager;
	}

	/**
	 * Sets the mana handler, which handles all mana transactions.
	 * @param handler the mana handler
	 */
	public static void setManaHandler(ManaHandler handler) {
		plugin.manaHandler.disable();
		plugin.manaHandler = handler;
	}

	/**
	 * Sets the storage handler, which handles data storage.
	 * @param handler the storage handler
	 */
	public static void setStorageHandler(StorageHandler handler) {
		plugin.storageHandler.disable();
		plugin.storageHandler = handler;
	}

	public static void registerEvents(final Listener listener) {
		registerEvents(listener, EventPriority.NORMAL);
	}

	public static void registerEvents(final Listener listener, EventPriority customPriority) {
		if (customPriority == null) customPriority = EventPriority.NORMAL;
		Class<?> listenerClass = listener.getClass();

		Set<Method> methods;
		try {
			methods = Sets.union(
				Set.of(listenerClass.getMethods()),
				Set.of(listenerClass.getDeclaredMethods())
			);
		} catch (NoClassDefFoundError e) {
			DebugHandler.debugNoClassDefFoundError(e);
			return;
		}

		MethodHandles.Lookup lookup;
		try {
			lookup = MethodHandles.privateLookupIn(listenerClass, MethodHandles.lookup());
		} catch (IllegalAccessException e) {
			DebugHandler.debugIllegalAccessException(e);
			return;
		}

		for (final Method method : methods) {
			final EventHandler handler = method.getAnnotation(EventHandler.class);
			if (handler == null) continue;
			EventPriority priority = handler.priority();

			if (method.getAnnotation(OverridePriority.class) != null) priority = customPriority;

			final Class<?>[] paramTypes = method.getParameterTypes();
			if (paramTypes.length != 1 || !Event.class.isAssignableFrom(paramTypes[0])) {
				plugin.getLogger().severe("Wrong method arguments used for event type registered");
				continue;
			}

			final Class<? extends Event> eventClass = paramTypes[0].asSubclass(Event.class);
			final MethodHandle methodHandle;
			try {
				MethodHandle handle = lookup.unreflect(method);
				if (!Modifier.isStatic(method.getModifiers())) handle = handle.bindTo(listener);
				methodHandle = handle.asType(MethodType.methodType(void.class, Event.class));
			} catch (IllegalAccessException e) {
				plugin.getLogger().severe("Failed to create method handle for " + method.getName() + ": " + e.getMessage());
				continue;
			}

			EventExecutor executor = new EventExecutor() {
				// Built even when profiling is off: it can be started later with /se profile start.
				final String eventKey = "Event:" + listenerClass.getName().replace("me.afterchange.spellengine.", "") + '.' + method.getName() + '(' + eventClass.getSimpleName() + ')';

				@Override
				public void execute(@NotNull Listener listener, @NotNull Event event) {
					try {
						if (!eventClass.isAssignableFrom(event.getClass())) return;
						long start = System.nanoTime();
						methodHandle.invokeExact((Event) event);
						plugin.profiler.add(eventKey, System.nanoTime() - start);
					} catch (Throwable ex) {
						if (ex instanceof Error e) throw e;
						handleException(ex instanceof Exception exception ? exception : new RuntimeException(ex));
					}
				}
			};
			Bukkit.getPluginManager().registerEvent(eventClass, listener, priority, executor, plugin, handler.ignoreCancelled());
		}
	}

	public static int scheduleDelayedTask(final Runnable task, long delay) {
		return Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, !plugin.enableErrorLogging ? task : () -> {
			try {
				task.run();
			} catch (Exception e) {
				handleException(e);
			}
		}, delay);
	}

	public static int scheduleRepeatingTask(final Runnable task, long delay, long interval) {
		return Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, !plugin.enableErrorLogging ? task : () -> {
			try {
				task.run();
			} catch (Exception e) {
				handleException(e);
			}
		}, delay, interval);
	}

	public static void cancelTask(int taskId) {
		Bukkit.getScheduler().cancelTask(taskId);
	}

	// Errors repeated within this time are counted instead of logged again.
	private static final long ERROR_REPEAT_WINDOW_MILLIS = 60_000;
	private static final int ERROR_REPEAT_MAX_TRACKED = 100;
	private static final Map<String, RepeatedError> repeatedErrors = new HashMap<>();

	private static final class RepeatedError {

		private final long since;
		private int hidden;

		private RepeatedError(long since) {
			this.since = since;
		}

	}

	/**
	 * Whether to log an exception: an identical one (same type, thrown from the same place) logged less than
	 * a minute ago is only counted, so an error repeated every tick does not flood the console and the errors folder.
	 */
	private static synchronized boolean shouldLogError(Throwable ex) {
		StringBuilder key = new StringBuilder(ex.getClass().getName());
		StackTraceElement[] trace = ex.getStackTrace();
		for (int i = 0; i < Math.min(3, trace.length); i++) key.append('|').append(trace[i]);

		long now = System.currentTimeMillis();
		RepeatedError previous = repeatedErrors.get(key.toString());
		if (previous != null && now - previous.since < ERROR_REPEAT_WINDOW_MILLIS) {
			previous.hidden++;
			return false;
		}

		if (previous != null && previous.hidden > 0)
			plugin.getLogger().warning("The next error also happened " + previous.hidden + " more time(s) in the minute after it was last logged.");

		if (repeatedErrors.size() >= ERROR_REPEAT_MAX_TRACKED)
			repeatedErrors.values().removeIf(error -> now - error.since >= ERROR_REPEAT_WINDOW_MILLIS);
		repeatedErrors.put(key.toString(), new RepeatedError(now));
		return true;
	}

	/**
	 * Forgets the errors logged so far: the next one is logged even if it repeats an earlier one.
	 */
	@ApiStatus.Internal
	public static synchronized void clearRepeatedErrors() {
		repeatedErrors.clear();
	}

	public static void handleException(@NotNull Exception ex) {
		if (!shouldLogError(ex)) return;

		if (!plugin.enableErrorLogging) {
			plugin.getLogger().log(Level.SEVERE, "AN EXCEPTION HAS OCCURED:", ex);
			return;
		}

		File folder = new File(plugin.getDataFolder(), "errors");
		if (!folder.exists()) folder.mkdir();

		plugin.getLogger().severe("AN EXCEPTION HAS OCCURED (identical errors in the next minute are only counted):");
		try (PrintWriter writer = new PrintWriter(new File(folder, System.currentTimeMillis() + ".txt"))) {
			String previous = null;
			for (Throwable t = ex; t != null; t = t.getCause()) {
				String message = t.getMessage();
				// An exception wrapping another often repeats its message: log it once.
				if (previous != null && (previous.equals(message) || previous.equals(t.toString()))) continue;

				plugin.getLogger().severe("    " + message + " (" + t.getClass().getName() + ')');
				previous = message;
			}

			// The stack trace already contains the causes.
			ex.printStackTrace(writer);
			writer.println();

			plugin.getLogger().severe("This error has been saved in the errors folder.");
			writer.println("Server version: " + Bukkit.getVersion());
			writer.println("SpellEngine version: " + plugin.getPluginMeta().getVersion());
			writer.println("Error log date: " + new Date());
		} catch (Exception e) {
			plugin.getLogger().log(Level.SEVERE, "ERROR WHILE HANDLING EXCEPTION:", e);
			plugin.getLogger().log(Level.SEVERE, "Original exception:", ex);
		}

		// Delete old errors if the folder exceeds the limit.
		int limit = getErrorLogLimit();
		if (limit > 0) {
			try (Stream<Path> errorPaths = Files.list(folder.toPath())) {
				errorPaths
					.map(Path::toFile)
					.sorted(Comparator.comparing(File::lastModified, Comparator.reverseOrder()))
					.skip(limit)
					.forEach(File::delete);
			} catch (Exception e) {
				plugin.getLogger().log(Level.SEVERE, "Error while cleaning up error folder:", e);
			}
		}
	}

	/**
	 * Writes what the profiler measured since it started or since the last report to
	 * {@code profiling_report_<time>.txt}, then starts measuring again from zero. Nothing is written if nothing was
	 * measured.
	 *
	 * @return the report, or {@code null} if it could not be written
	 */
	public static Profiler.Report profilingReport() {
		Profiler.Report report = plugin.profiler.takeReport();
		if (report.entries().isEmpty()) return report;
		File file = new File(plugin.getDataFolder(), "profiling_report_" + System.currentTimeMillis() + ".txt");
		try {
			Profiler.write(report, file);
			return report;
		} catch (IOException e) {
			error("Failed to save the profiling report.", e);
			return null;
		}
	}

	/**
	 * Writes a debug message to the console if the debug option is enabled.
	 * Uses debug level 2.
	 * @param message the message to write to the console
	 */
	public static void debug(String message) {
		debug(2, message);
	}

	/**
	 * Writes a debug message to the console if the debug option is enabled.
	 * @param level the debug level to log with
	 * @param message the message to write to the console
	 */
	public static void debug(int level, String message) {
		if (plugin.debug && level <= plugin.debugLevel) log(Level.INFO, message);
	}

	public static void log(String message) {
		log(Level.INFO, message);
	}

	public static void error(String message) {
		log(Level.WARNING, message);
	}

	/**
	 * Writes an error message and the stack trace of its cause to the console.
	 * @param message the error message
	 * @param cause the exception that caused the error
	 */
	public static void error(String message, Throwable cause) {
		plugin.getLogger().log(Level.WARNING, message, cause);
	}

	/**
	 * Writes an error message to the console.
	 * @param level the error level
	 * @param message the error message
	 */
	public static void log(Level level, String message) {
		plugin.getLogger().log(level, message);
	}

	public static void addProfile(String key, long time) {
		plugin.profiler.add(key, time);
	}

	/**
	 * Teaches a player a spell (adds it to their spellbook)
	 * @param player the player to teach
	 * @param spellName the spell name, either the in-game name or the internal name
	 * @return whether the spell was taught to the player
	 */
	public static boolean teachSpell(Player player, String spellName) {
		Spell spell = plugin.spellNames.get(spellName.toLowerCase());
		if (spell == null) {
			spell = plugin.spells.get(spellName.toLowerCase());
			if (spell == null) return false;
		}

		Spellbook spellbook = getSpellbook(player);

		if (spellbook.hasSpell(spell) || !spellbook.canLearn(spell)) return false;

		// Call event
		SpellLearnEvent event = new SpellLearnEvent(spell, player, LearnSource.OTHER, null);
		EventUtil.call(event);
		if (event.isCancelled()) return false;

		spellbook.addSpell(spell);
		spellbook.save();
		return true;
	}

	public void unload() {
		loaded = false;
		loadGeneration++;
		unloading = true;

		// Stop reacting to events first: turning spells off below can fire events (spell-on-break, buff ends...)
		// that other, already turned off, spells would otherwise handle.
		HandlerList.unregisterAll(this);

		// save player data and disable storage
		if (storageHandler != null) {
			for (Spellbook spellBook : spellbooks.values()) {
				spellBook.save();
			}
			storageHandler.disable();
			storageHandler = null;
		}

		turnOffSpells();
		clearRepeatedErrors();
		// Whatever a spell did not release (a spell that failed to load...) is closed too.
		SharedResource.closeAll();

		// Clear spell animations.
		for (SpellAnimation animation : SpellAnimation.getAnimations()) {
			animation.stop(false);
		}
		SpellAnimation.getAnimations().clear();

		if (cooldownsPersistThroughReload) SavedCooldowns.save(new File(getDataFolder(), SavedCooldowns.FILE_NAME), spells.values());

		// Turn off buff manager
		if (buffManager != null) {
			buffManager.turnOff();
			buffManager = null;
		}

		clearLoadedState();

		SpellPermissions.removeStarPermissions();

		// Cancel all tasks
		Bukkit.getScheduler().cancelTasks(this);
		Bukkit.getAsyncScheduler().cancelTasks(this);

		ModifierSet.unload();
		CustomRecipes.clearRecipes();

		classLoaders.clear();
		effectManager.dispose();
		effectManager = null;
		plugin = null;
	}

	@Override
	public void onDisable() {
		if (metrics != null) {
			metrics.shutdown();
			metrics = null;
		}

		unload();
	}

	public ClassLoader getPluginClassLoader() {
		return getClassLoader();
	}

	public static MagicConfig getMagicConfig() {
		return plugin.config;
	}

}
