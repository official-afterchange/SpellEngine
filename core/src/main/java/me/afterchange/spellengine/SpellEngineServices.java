package me.afterchange.spellengine;

import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.logging.Level;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import de.slikey.effectlib.EffectManager;

import me.afterchange.spellengine.events.*;
import me.afterchange.spellengine.listeners.*;
import me.afterchange.spellengine.mana.ManaSystem;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;
import me.afterchange.spellengine.storage.Database;
import me.afterchange.spellengine.storage.StorageHandler;
import me.afterchange.spellengine.storage.AsyncStorageHandler;
import me.afterchange.spellengine.storage.types.NoStorage;
import me.afterchange.spellengine.storage.types.TXTFileStorage;
import me.afterchange.spellengine.storage.types.DatabaseStorage;
import me.afterchange.spellengine.storage.databases.MySQLDatabase;
import me.afterchange.spellengine.storage.databases.SQLiteDatabase;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.spells.targeted.GlowSpell;
import me.afterchange.spellengine.config.GeneralSettings;
import me.afterchange.spellengine.events.SpellLearnEvent.LearnSource;
import me.afterchange.spellengine.handlers.LifeLengthTracker;
import me.afterchange.spellengine.handlers.DeprecationHandler;
import me.afterchange.spellengine.castmodifiers.ModifierListener;
import me.afterchange.spellengine.zones.NoMagicZoneManager;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spelleffects.trackers.EffectTracker;
import me.afterchange.spellengine.spelleffects.trackers.AsyncEffectTracker;
import me.afterchange.spellengine.spelleffects.effecttypes.EffectLibEffect;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.SharedResource;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.util.config.expression.ExpressionDictionary;
import me.afterchange.spellengine.util.ai.CustomGoalsManager;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.recipes.CustomRecipes;
import me.afterchange.spellengine.util.managers.BuffManager;
import me.afterchange.spellengine.util.managers.BossBarManager;
import me.afterchange.spellengine.util.managers.PassiveManager;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.util.managers.ConditionManager;
import me.afterchange.spellengine.util.managers.SpellEffectManager;
import me.afterchange.spellengine.util.managers.ExperienceBarManager;
import me.afterchange.spellengine.volatilecode.ManagerVolatile;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;
import me.afterchange.spellengine.spells.targeted.cleanse.util.CleanserManager;

/**
 * What one load of SpellEngine makes: the options of general.yml, the spells, the spellbooks of the players, the
 * managers and the magic items and recipes. Each load (start or /se reload) makes a new one, and the unload closes
 * it: keep it no longer than the objects of the same load. A spell keeps the one it was loaded with, for example.
 * <p>
 * Get the current one from {@link SpellEngine#services()}, or {@link Spell#getServices()} in a spell.
 */
public final class SpellEngineServices {

	/**
	 * Given by {@link SpellEngine#services()} while SpellEngine is not loaded: the default options of general.yml,
	 * and no spell, spellbook or manager.
	 */
	static final SpellEngineServices NONE = new SpellEngineServices(null);

	private static final String PATH = "general.";

	// Null for NONE.
	private final SpellEngine plugin;

	// Made by load(), in this order.
	private GeneralSettings settings = GeneralSettings.DEFAULTS;
	private DeprecationHandler deprecationHandler;
	private EffectManager effectManager;
	private final SpellRegistry spellRegistry = new SpellRegistry();
	private Map<UUID, Spellbook> spellbooks;
	private MagicConfig config;
	private VolatileCodeHandle volatileCodeHandle;

	private NoMagicZoneManager zoneManager;
	private CleanserManager cleanserManager;
	private CustomGoalsManager customGoalsManager;
	private BuffManager buffManager;
	private ExperienceBarManager expBarManager;
	private BossBarManager bossBarManager;
	private LifeLengthTracker lifeLengthTracker;
	private ExpressionDictionary expressionDictionary;

	private final Map<String, MagicItem> magicItems = new HashMap<>();
	private final CustomRecipes customRecipes = new CustomRecipes();
	private final Set<SpellAnimation> animations = new HashSet<>();

	// Volatile: read by threads other than the main one (login, chat, storage).
	private volatile StorageHandler storageHandler;
	private String storageType;
	private ManaHandler manaHandler;
	private MagicLogger magicLogger;

	// Made by initialize(), a tick after load().
	private volatile VariableManager variableManager;
	private SpellEffectManager spellEffectManager;
	private ConditionManager conditionManager;
	private ModifierListener modifierListener;
	private PassiveManager passiveManager;

	SpellEngineServices(SpellEngine plugin) {
		this.plugin = plugin;
	}

	// Loading

	/**
	 * Reads the configuration files, then loads the spells, the spellbooks of the online players and what they need.
	 * @return whether the spells are loaded; if not, the reason was logged and nothing else is to be loaded
	 */
	boolean load() {
		deprecationHandler = new DeprecationHandler();

		effectManager = new EffectManager(plugin);
		effectManager.enableDebug(MagicLog.isDebug());

		spellbooks = new HashMap<>();

		config = new MagicConfig();
		if (!config.isLoaded()) {
			MagicLog.log(Level.SEVERE, "Error in config file, stopping config load");
			return false;
		}

		volatileCodeHandle = ManagerVolatile.constructVolatileCodeHandler();

		settings = new GeneralSettings(config);
		MagicLog.setDebug(settings.debug());
		MagicLog.setDebugLevel(settings.getDebugLevelOriginal());

		createManagers();

		Bukkit.getPluginManager().callEvent(new SpellEngineLoadingEvent(plugin));

		loadMagicItems();

		if (config.isSection(PATH + "recipes")) {
			MagicLog.log("Loading recipes...");
			customRecipes.load(config.getSection(PATH + "recipes"));
			MagicLog.log("..." + customRecipes.getRecipes().size() + " recipes loaded");
		}

		spellRegistry.load(plugin, config);
		if (spellRegistry.isEmpty()) {
			MagicLog.error("No spells loaded!");
			return false;
		}

		MagicLog.log("Initializing permissions...");
		SpellPermissions.register(spellRegistry.getSpellsOrdered(), config, settings.defaultAllPermsFalse(), settings.areTempGrantPermsEnabled());
		MagicLog.log("...permissions initialized.");

		MagicLog.log("Initializing storage handler...");
		storageHandler = createStorageHandler(PATH + "storage.");
		storageHandler.initialize();
		MagicLog.log("...done");

		MagicLog.log("Loading online player spellbooks...");
		PlayerUtil.forEachPlayerOnline(player -> spellbooks.put(player.getUniqueId(), new Spellbook(this, player)));
		MagicLog.log("...done");

		if (settings.cooldownsPersistThroughReload()) {
			SavedCooldowns.restore(new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME));
			MagicLog.log("Restored cooldowns");
		}

		if (settings.isManaSystemEnabled()) {
			MagicLog.log("Enabling mana system...");
			manaHandler = new ManaSystem(config);
			MagicLog.log("...done");
		} else if (config.contains("mana.enable-mana-system")) {
			// Turned off on purpose: the mana settings are kept for later, not unused.
			config.markUsed("mana");
		}

		registerCastListeners();

		if (config.getBoolean(PATH + "enable-logging", false)) magicLogger = new MagicLogger(plugin);

		return true;
	}

	/**
	 * Creates the managers that do not depend on spells.
	 */
	private void createManagers() {
		zoneManager = new NoMagicZoneManager();
		cleanserManager = new CleanserManager();
		customGoalsManager = new CustomGoalsManager();
		buffManager = new BuffManager(config.getInt(PATH + "buff-check-interval", 1));
		expBarManager = new ExperienceBarManager();
		bossBarManager = new BossBarManager();
		lifeLengthTracker = new LifeLengthTracker();
		expressionDictionary = new ExpressionDictionary();
	}

	/**
	 * Loads the magic items of general.yml.
	 */
	private void loadMagicItems() {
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
					if (magicItem != null) magicItems.put(key, magicItem);
					else MagicLog.error("Invalid magic item: " + key + ": " + str);
				} else if (config.isSection(itemPath)) {
					ConfigurationSection section = config.getSection(itemPath);
					if (section == null) continue;

					MagicItem magicItem = MagicItems.getMagicItemFromSection(section);
					if (magicItem != null) magicItems.put(key, magicItem);
					else MagicLog.error("Invalid magic item: " + key + ": (section)");
				} else MagicLog.error("Invalid magic item: " + key);
			}
		}

		MagicLog.log("..." + magicItems.size() + " magic items loaded");
	}

	/**
	 * Registers the listeners that cast spells from items, clicks and dance sequences.
	 */
	private void registerCastListeners() {
		MagicLog.log("Loading cast listeners...");
		MagicEvents.register(new MagicPlayerListener(this));
		MagicEvents.register(new MagicSpellListener(this));
		MagicEvents.register(new CastListener(this));

		LeftClickListener leftClickListener = new LeftClickListener(this);
		if (leftClickListener.hasLeftClickCastItems()) MagicEvents.register(leftClickListener);

		RightClickListener rightClickListener = new RightClickListener(this);
		if (rightClickListener.hasRightClickCastItems()) MagicEvents.register(rightClickListener);

		ConsumeListener consumeListener = new ConsumeListener(this);
		if (consumeListener.hasConsumeCastItems()) MagicEvents.register(consumeListener);
		if (config.getBoolean(PATH + "enable-dance-casting", true)) new DanceCastListener(plugin, config);

		MagicLog.log("...done");
	}

	/**
	 * Initializes the spells, then loads what other plugins add during their own start: variables, spell effects,
	 * conditions and passive triggers. Run a tick after {@link #load()}.
	 */
	void initialize() {
		MagicLog.log("Loading external data...");

		MagicLog.log("Initializing spells...");
		spellRegistry.initialize();
		Bukkit.getPluginManager().callEvent(new NoMagicZonesLoadingEvent(plugin, zoneManager));
		zoneManager.load(config);
		if (!spellRegistry.getIncantations().isEmpty()) MagicEvents.register(new MagicChatListener(this));
		MagicLog.log("...done");

		loadVariables();
		loadSpellEffects();
		loadConditions();
		loadPassiveListeners();

		MagicLog.log("...done");
	}

	private void loadVariables() {
		MagicLog.log("Loading variables...");
		ConfigurationSection section = config.isSection(PATH + "variables") ? config.getSection(PATH + "variables") : null;
		variableManager = new VariableManager();

		Bukkit.getPluginManager().callEvent(new VariablesLoadingEvent(plugin, variableManager));

		variableManager.loadVariables(section);

		spellRegistry.getSpells().forEach(Spell::initializeVariables);

		if (!variableManager.getVariables().isEmpty()) MagicEvents.register(new VariableListener(this));

		MagicLog.log("...variable meta types loaded: " + variableManager.getMetaVariables().size());
		MagicLog.log("...variable types loaded: " + variableManager.getVariableTypes().size());
		MagicLog.log("...variables loaded: " + (variableManager.getVariables().size() - variableManager.getMetaVariables().size()));
	}

	private void loadSpellEffects() {
		MagicLog.log("Loading spell effect types...");
		spellEffectManager = new SpellEffectManager();

		Bukkit.getPluginManager().callEvent(new SpellEffectsLoadingEvent(plugin, spellEffectManager));

		spellRegistry.getSpells().forEach(Spell::initializeSpellEffects);

		MagicLog.log("...spell effect types loaded: " + spellEffectManager.getSpellEffects().size());
	}

	private void loadConditions() {
		MagicLog.log("Loading conditions...");
		conditionManager = new ConditionManager();

		Bukkit.getPluginManager().callEvent(new ConditionsLoadingEvent(plugin, conditionManager));

		spellRegistry.getSpells().forEach(Spell::initializeModifiers);

		if (settings.isManaSystemEnabled()) {
			// Mana bar conditions, then the mana bars of the online players.
			manaHandler.initialize();
			PlayerUtil.forEachPlayerOnline(player -> manaHandler.createManaBar(player));
		}

		modifierListener = new ModifierListener();
		MagicEvents.register(modifierListener);

		MagicLog.log("...conditions loaded: " + conditionManager.getConditions().size());
	}

	private void loadPassiveListeners() {
		MagicLog.log("Loading passive listeners...");
		passiveManager = new PassiveManager();

		Bukkit.getPluginManager().callEvent(new PassiveListenersLoadingEvent(plugin, passiveManager));

		for (Spell spell : spellRegistry.getSpells()) {
			if (spell instanceof PassiveSpell passive) passive.initializeListeners();
		}

		MagicLog.log("...passive listeners loaded: " + passiveManager.getListeners().size());
	}

	/**
	 * Logs what the configuration files use that is deprecated, then the options nothing read (usually typos).
	 */
	void reportProblems() {
		deprecationHandler.printDeprecationNotices();

		// Only read when a spell needs them.
		if (spellRegistry.getSpells().stream().noneMatch(GlowSpell.class::isInstance)) config.markUsed("general.glow-spell-scoreboard-teams");

		boolean warn = config.getBoolean("general.warn-unknown-options", true);
		config.getUsage().stop();
		if (!warn) return;

		List<ConfigUsage.UnknownOption> unknown = getUnknownOptions();
		if (unknown.isEmpty()) return;

		MagicLog.error(unknown.size() + " option" + (unknown.size() == 1 ? " is never read and has" : "s are never read and have") + " no effect:"
			+ " a typo, an option of another spell or effect type, or an option that only applies with another setting"
			+ " (warn-unknown-options: false in general.yml hides this).");
		for (ConfigUsage.UnknownOption option : unknown) MagicLog.error("  " + option);
	}

	/**
	 * Saves the spellbooks, turns the spells off and disposes of everything this load made, so nothing outlives it.
	 * Its listeners are unregistered and its tasks cancelled by {@link SpellEngine#unload()}.
	 */
	void close() {
		if (storageHandler != null) {
			for (Spellbook spellbook : spellbooks.values()) spellbook.save();
			storageHandler.disable();
			storageHandler = null;
		}

		turnOffSpells();
		// Whatever a spell did not release (a spell that failed to load...) is closed too.
		SharedResource.closeAll();

		for (SpellAnimation animation : animations) animation.stop(false);
		animations.clear();

		if (settings.cooldownsPersistThroughReload()) SavedCooldowns.save(new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME), spellRegistry.getSpells());

		if (buffManager != null) {
			buffManager.turnOff();
			buffManager = null;
		}

		spellRegistry.clear();
		spellbooks.clear();
		spellbooks = null;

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

		config = null;
		volatileCodeHandle = null;
		expBarManager = null;
		cleanserManager = null;
		lifeLengthTracker = null;
		deprecationHandler = null;
		customGoalsManager = null;
		expressionDictionary = null;

		SpellPermissions.removeStarPermissions();

		if (modifierListener != null) {
			modifierListener.unload();
			modifierListener = null;
		}

		customRecipes.clearRecipes();
		magicItems.clear();

		effectManager.dispose();
		effectManager = null;
	}

	/**
	 * Turns off every spell and its spell effects.
	 */
	private void turnOffSpells() {
		for (Spell spell : spellRegistry.getSpells()) {
			if (spell.getEffects() != null) {
				for (Map.Entry<EffectPosition, List<SpellEffect>> entry : spell.getEffects().entrySet()) {
					if (entry == null || entry.getKey() == null || entry.getValue() == null) continue;

					Iterator<SpellEffect> iterator = entry.getValue().iterator();
					while (iterator.hasNext()) {
						iterator.next().turnOff();
						iterator.remove();
					}
				}
			}

			spell.turnOff();
		}
	}

	// Configuration

	/**
	 * Gets the options of general.yml, read by this load.
	 * @return the settings, or the default values before the load read them
	 */
	@NotNull
	public GeneralSettings getSettings() {
		return settings;
	}

	/**
	 * @return the configuration files of this load, or {@code null} once it is unloaded
	 */
	public MagicConfig getMagicConfig() {
		return config;
	}

	/**
	 * @return the options written in the configuration files that nothing read during this load
	 */
	@NotNull
	public List<ConfigUsage.UnknownOption> getUnknownOptions() {
		// Spells that failed to load already reported why.
		return config.getUsage().findUnknownOptions(path -> {
			if (!path.startsWith("spells.")) return false;
			String name = path.substring("spells.".length());
			int dot = name.indexOf('.');
			if (dot >= 0) name = name.substring(0, dot);
			return spellRegistry.getByInternalName(name) == null;
		});
	}

	public DeprecationHandler getDeprecationManager() {
		return deprecationHandler;
	}

	// Spells and spellbooks

	/**
	 * Gets the spells of this load, to find them by name, tag or incantation.
	 * @return the spell registry
	 */
	@NotNull
	public SpellRegistry getSpellRegistry() {
		return spellRegistry;
	}

	/**
	 * Gets a player's spellbook, which contains known spells and handles spell permissions.
	 * If a player does not have a spellbook, one will be created.
	 * @param player the player to get a spellbook for
	 * @return the player's spellbook
	 */
	@NotNull
	public Spellbook getSpellbook(@NotNull Player player) {
		return spellbooks.computeIfAbsent(player.getUniqueId(), uuid -> new Spellbook(this, player));
	}

	/**
	 * @return the spellbooks of the players, by unique id; {@code null} once this load is unloaded
	 */
	public Map<UUID, Spellbook> getSpellbooks() {
		return spellbooks;
	}

	/**
	 * Teaches a player a spell (adds it to their spellbook)
	 * @param player the player to teach
	 * @param spellName the spell name, either the in-game name or the internal name
	 * @return whether the spell was taught to the player
	 */
	public boolean teachSpell(@NotNull Player player, @NotNull String spellName) {
		Spell spell = spellRegistry.getByInGameName(spellName);
		if (spell == null) spell = spellRegistry.getByInternalName(spellName);
		if (spell == null) return false;

		Spellbook spellbook = getSpellbook(player);

		if (spellbook.hasSpell(spell) || !spellbook.canLearn(spell)) return false;

		SpellLearnEvent event = new SpellLearnEvent(spell, player, LearnSource.OTHER, null);
		EventUtil.call(event);
		if (event.isCancelled()) return false;

		spellbook.addSpell(spell);
		spellbook.save();
		return true;
	}

	// Magic items, recipes and animations

	/**
	 * @return the magic items of general.yml, by name; read them with {@link MagicItems}
	 */
	@NotNull
	public Map<String, MagicItem> getMagicItems() {
		// Not loaded: nothing to keep.
		return plugin == null ? new HashMap<>() : magicItems;
	}

	/**
	 * @return the recipes of general.yml
	 */
	@NotNull
	public CustomRecipes getCustomRecipes() {
		return customRecipes;
	}

	/**
	 * @return the spell animations playing, stopped when this load is unloaded
	 */
	@NotNull
	public Set<SpellAnimation> getAnimations() {
		// Not loaded: nothing to stop later.
		return plugin == null ? new HashSet<>() : animations;
	}

	// Storage

	/**
	 * @return the storage, or {@code null} while SpellEngine is not loaded. Safe to call from any thread.
	 */
	@Nullable
	public StorageHandler getStorageHandler() {
		return storageHandler;
	}

	/**
	 * Sets the storage handler, which handles data storage.
	 * @param handler the storage handler
	 */
	public void setStorageHandler(@NotNull StorageHandler handler) {
		storageHandler.disable();
		storageHandler = handler;
	}

	/**
	 * @return the storage type set in general.yml and in use: txt, sqlite, mysql or none
	 */
	public String getStorageType() {
		return storageType;
	}

	/**
	 * Creates a storage of the given type with the settings of general.yml, without initializing it.
	 *
	 * @param type txt, sqlite or mysql
	 * @throws IllegalArgumentException if the type or the table prefix is invalid
	 */
	@NotNull
	public AsyncStorageHandler createStorage(@NotNull String type) {
		String path = PATH + "storage.";
		return createStorage(type.toLowerCase(), config.getString(path + "table-prefix", "spellengine_"), path);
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
			MagicLog.log("...spellbooks are not saved (storage type 'none')...");
			return new NoStorage(plugin);
		}

		try {
			AsyncStorageHandler storage = createStorage(type, tablePrefix, path);
			storageType = type;
			if (!type.equals("txt")) MagicLog.log("...using " + type + " storage...");
			return storage;
		} catch (IllegalArgumentException e) {
			MagicLog.error(e.getMessage() + " Or use 'none' to save no spellbooks. Using txt storage.");
			storageType = "txt";
			return new TXTFileStorage(plugin);
		}
	}

	private AsyncStorageHandler createStorage(String type, String tablePrefix, String path) {
		Database database = switch (type) {
			case "txt" -> null;
			case "sqlite" -> new SQLiteDatabase(new File(plugin.getDataFolder(), config.getString(path + "sqlite.file", "spellbooks.db")));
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
		if (database == null) return new TXTFileStorage(plugin);
		return new DatabaseStorage(plugin, database, tablePrefix);
	}

	// Managers

	/**
	 * Gets the mana handler, which handles all mana transactions.
	 * @return the mana handler, or {@code null} if the mana system is off
	 */
	public ManaHandler getManaHandler() {
		return manaHandler;
	}

	/**
	 * Sets the mana handler, which handles all mana transactions.
	 * @param handler the mana handler
	 */
	public void setManaHandler(@NotNull ManaHandler handler) {
		manaHandler.disable();
		manaHandler = handler;
	}

	/**
	 * @return the variable manager, or {@code null} while SpellEngine is not loaded. Safe to call from any thread.
	 */
	@Nullable
	public VariableManager getVariableManager() {
		return variableManager;
	}

	/**
	 * @return the listener running the modifiers of the spells on their casts and targets, made with the conditions
	 */
	public ModifierListener getModifierListener() {
		return modifierListener;
	}

	/**
	 * Gets the handler for no-magic zones.
	 * @return the no-magic zone handler
	 */
	public NoMagicZoneManager getNoMagicZoneManager() {
		return zoneManager;
	}

	/**
	 * Gets the handler for CleanseSpell cleansers.
	 * @return the CleanseSpell cleanser handler
	 */
	public CleanserManager getCleanserManager() {
		return cleanserManager;
	}

	/**
	 * Gets the handler for mob goals.
	 * @return the mob goals handler
	 */
	public CustomGoalsManager getCustomGoalsManager() {
		return customGoalsManager;
	}

	public BuffManager getBuffManager() {
		return buffManager;
	}

	public VolatileCodeHandle getVolatileCodeHandler() {
		return volatileCodeHandle;
	}

	public ExperienceBarManager getExpBarManager() {
		return expBarManager;
	}

	public BossBarManager getBossBarManager() {
		return bossBarManager;
	}

	public ConditionManager getConditionManager() {
		return conditionManager;
	}

	public PassiveManager getPassiveManager() {
		return passiveManager;
	}

	public SpellEffectManager getSpellEffectManager() {
		return spellEffectManager;
	}

	public ExpressionDictionary getExpressionDictionary() {
		return expressionDictionary;
	}

	public LifeLengthTracker getLifeLengthTracker() {
		return lifeLengthTracker;
	}

	// EffectLib

	public EffectManager getEffectManager() {
		return effectManager;
	}

	public void setupEffectlib() {
		if (effectManager != null) return;
		effectManager = new EffectManager(plugin);
		effectManager.enableDebug(MagicLog.isDebug());
	}

	public void disposeEffectlib() {
		if (effectManager == null) return;
		effectManager.cancel(true);
		effectManager.dispose();
		effectManager = null;
	}

	/**
	 * Stops the EffectLib effects that the spells of this load are playing.
	 */
	public void resetEffectlib() {
		for (Spell s : spellRegistry.getSpells()) {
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

}
