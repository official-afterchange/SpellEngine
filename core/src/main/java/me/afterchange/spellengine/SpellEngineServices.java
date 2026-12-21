package me.afterchange.spellengine;

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.entity.Player;

import de.slikey.effectlib.EffectManager;

import me.afterchange.spellengine.events.*;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.storage.StorageFactory;
import me.afterchange.spellengine.storage.StorageHandler;
import me.afterchange.spellengine.storage.AsyncStorageHandler;
import me.afterchange.spellengine.config.GeneralSettings;
import me.afterchange.spellengine.events.SpellLearnEvent.LearnSource;
import me.afterchange.spellengine.handlers.LifeLengthTracker;
import me.afterchange.spellengine.handlers.DeprecationHandler;
import me.afterchange.spellengine.castmodifiers.ModifierListener;
import me.afterchange.spellengine.zones.NoMagicZoneManager;
import me.afterchange.spellengine.spelleffects.trackers.EffectTracker;
import me.afterchange.spellengine.spelleffects.trackers.AsyncEffectTracker;
import me.afterchange.spellengine.spelleffects.effecttypes.EffectLibEffect;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.util.config.expression.ExpressionDictionary;
import me.afterchange.spellengine.util.ai.CustomGoalsManager;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.recipes.CustomRecipes;
import me.afterchange.spellengine.util.managers.BuffManager;
import me.afterchange.spellengine.util.managers.LockOnManager;
import me.afterchange.spellengine.util.managers.BossBarManager;
import me.afterchange.spellengine.util.managers.PassiveManager;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.util.managers.ConditionManager;
import me.afterchange.spellengine.util.managers.SpellEffectManager;
import me.afterchange.spellengine.util.managers.ExperienceBarManager;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;
import me.afterchange.spellengine.spells.targeted.cleanse.util.CleanserManager;

/**
 * What one load of SpellEngine makes: the options of general.yml, the spells, the spellbooks of the players, the
 * managers and the magic items and recipes. Each load (start or /se reload) makes a new one, and the unload closes
 * it: keep it no longer than the objects of the same load. A spell keeps the one it was loaded with, for example.
 * <p>
 * Get the current one from {@link SpellEngine#services()}, or {@link Spell#getServices()} in a spell. They are filled
 * by a {@link SpellEngineLoader}.
 */
public final class SpellEngineServices {

	/**
	 * Given by {@link SpellEngine#services()} while SpellEngine is not loaded: the default options of general.yml,
	 * and no spell, spellbook or manager.
	 */
	static final SpellEngineServices NONE = new SpellEngineServices(null);

	// Null for NONE.
	private final SpellEngine plugin;

	// Written by SpellEngineLoader only: load(), in this order.
	GeneralSettings settings = GeneralSettings.DEFAULTS;
	DeprecationHandler deprecationHandler;
	EffectManager effectManager;
	final SpellRegistry spellRegistry = new SpellRegistry();
	Map<UUID, Spellbook> spellbooks;
	MagicConfig config;
	VolatileCodeHandle volatileCodeHandle;

	NoMagicZoneManager zoneManager;
	CleanserManager cleanserManager;
	CustomGoalsManager customGoalsManager;
	BuffManager buffManager;
	LockOnManager lockOnManager;
	ExperienceBarManager expBarManager;
	BossBarManager bossBarManager;
	LifeLengthTracker lifeLengthTracker;
	ExpressionDictionary expressionDictionary;

	final Map<String, MagicItem> magicItems = new HashMap<>();
	final CustomRecipes customRecipes = new CustomRecipes();
	final Set<SpellAnimation> animations = new HashSet<>();

	// Volatile: read by threads other than the main one (login, chat, storage).
	volatile StorageHandler storageHandler;
	String storageType;
	ManaHandler manaHandler;
	MagicLogger magicLogger;

	// Written by SpellEngineLoader only: initialize(), a tick after load().
	volatile VariableManager variableManager;
	SpellEffectManager spellEffectManager;
	ConditionManager conditionManager;
	ModifierListener modifierListener;
	PassiveManager passiveManager;

	SpellEngineServices(SpellEngine plugin) {
		this.plugin = plugin;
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
		return new StorageFactory(plugin, config).create(type);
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

	/**
	 * @return the lock-ons of {@code .targeted.LockOnSpell}, or null once the load is closed
	 */
	public LockOnManager getLockOnManager() {
		return lockOnManager;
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
