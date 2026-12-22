package me.afterchange.spellengine.config;

import java.util.*;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.FluidCollisionMode;

import me.afterchange.spellengine.util.entity.MobUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.item.ItemUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

/**
 * The options of general.yml (and mana.yml's enable-mana-system), read once per load.
 * Get the current ones with {@link me.afterchange.spellengine.SpellEngineServices#getSettings()}.
 */
public final class GeneralSettings {

	private static final String PATH = "general.";

	/**
	 * The default values, used before a configuration was loaded or when it failed to load.
	 */
	public static final GeneralSettings DEFAULTS = new GeneralSettings(null);

	@Nullable
	private final MagicConfig config;

	private final boolean debug;
	private final boolean debugNull;
	private final boolean debugNumberFormat;
	private final boolean debugExceptions;
	private final int debugLevel;
	private final boolean tabCompleteInternalNames;
	private final boolean terminateEffectlibInstances;

	private final boolean enableErrorLogging;
	private final int errorLogLimit;
	private final boolean enableProfiling;
	private final boolean checkForUpdates;
	private final int broadcastRange;
	private final int effectlibInstanceLimit;

	private final boolean opsHaveAllSpells;
	private final boolean defaultAllPermsFalse;
	private final boolean ignoreGrantPerms;
	private final boolean ignoreGrantPermsFakeValue;
	private final boolean removeUngrantedSpells;
	private final boolean ignoreCastPerms;
	private final boolean enableTempGrantPerms;

	private final boolean separatePlayerSpellsPerWorld;
	private final boolean allowCycleToNoSpell;
	private final boolean reverseBowCycleButtons;
	private final boolean castBoundBowSpellsFromOffhand;
	private final boolean bowCycleSpellsSneaking;
	private final boolean alwaysShowMessageOnCycle;
	private final boolean onlyCycleToCastableSpells;
	private final int spellIconSlot;
	private final boolean allowCastWithFist;
	private final boolean castWithLeftClick;
	private final boolean castWithRightClick;
	private final boolean respectItemCooldowns;
	private final boolean cycleSpellsOnOffhandAction;

	private final boolean ignoreDefaultBindings;
	private final boolean ignoreCastItemEnchants;
	private final boolean ignoreCastItemNames;
	private final boolean ignoreCastItemAmount;
	private final boolean ignoreCastItemNameColors;
	private final boolean ignoreCastItemBreakability;
	private final boolean ignoreCastItemColor;
	private final boolean ignoreCastItemPotionType;
	private final boolean ignoreCastItemTitle;
	private final boolean ignoreCastItemAuthor;
	private final boolean ignoreCastItemLore;
	private final boolean ignoreCastItemCustomModelData;
	private final boolean ignoreCastItemItemModel;
	private final List<Material> ignoreCastItemDurability;
	private final boolean hideMagicItemTooltips;

	private final boolean checkWorldPvpFlag;
	private final boolean checkScoreboardTeams;
	private final boolean showStrCostOnMissingReagents;
	private final Set<Material> losTransparentBlocks;
	private final double losRaySize;
	private final boolean losIgnorePassableBlocks;
	private final FluidCollisionMode losFluidCollisionMode;
	private final int globalRadius;
	private final int globalCooldown;
	private final boolean castOnAnimate;
	private final boolean useExpBarAsCastTimeBar;
	private final boolean cooldownsPersistThroughReload;
	private final boolean enableManaSystem;

	private final Map<EntityType, String> entityNames;

	private final NamedTextColor textColor;
	private final String textFormat;

	private final String soundFailOnCooldown;
	private final String soundFailMissingReagents;

	private final String strUnknownSpell;
	private final String strSpellChange;
	private final String strSpellChangeEmpty;
	private final String strOnCooldown;
	private final String strMissingReagents;
	private final String strCantCast;
	private final String strCantBind;
	private final String strWrongWorld;
	private final String consoleName;

	/**
	 * Reads the settings from a configuration.
	 * @param config the loaded configuration, or null for the default values
	 */
	@ApiStatus.Internal
	public GeneralSettings(@Nullable MagicConfig config) {
		this.config = config;

		debug = bool("debug", false);
		debugNull = bool("debug-null", true);
		debugNumberFormat = bool("debug-number-format", true);
		debugExceptions = bool("debug-exceptions", true);
		debugLevel = integer("debug-level", 3);

		tabCompleteInternalNames = bool("tab-complete-internal-names", false);
		terminateEffectlibInstances = bool("terminate-effectlib-instances", true);

		enableErrorLogging = bool("enable-error-logging", true);
		errorLogLimit = integer("error-log-limit", 100);
		enableProfiling = bool("enable-profiling", false);
		checkForUpdates = bool("update-checker", true);
		broadcastRange = integer("broadcast-range", 20);
		effectlibInstanceLimit = integer("effectlib-instance-limit", 20000);

		opsHaveAllSpells = bool("ops-have-all-spells", true);
		defaultAllPermsFalse = bool("default-all-perms-false", false);
		ignoreGrantPerms = bool("ignore-grant-perms", false);
		ignoreGrantPermsFakeValue = bool("ignore-grant-perms-fake-value", true);
		removeUngrantedSpells = bool("remove-ungranted-spells", false);
		ignoreCastPerms = bool("ignore-cast-perms", false);
		enableTempGrantPerms = bool("enable-tempgrant-perms", true);

		separatePlayerSpellsPerWorld = bool("separate-player-spells-per-world", false);
		allowCycleToNoSpell = bool("allow-cycle-to-no-spell", false);
		reverseBowCycleButtons = bool("reverse-bow-cycle-buttons", true);
		castBoundBowSpellsFromOffhand = bool("cast-bound-bow-spells-from-offhand", false);
		bowCycleSpellsSneaking = bool("bow-cycle-spells-sneaking", true);
		alwaysShowMessageOnCycle = bool("always-show-message-on-cycle", false);
		onlyCycleToCastableSpells = bool("only-cycle-to-castable-spells", true);
		spellIconSlot = integer("spell-icon-slot", -1);
		allowCastWithFist = bool("allow-cast-with-fist", false);
		castWithLeftClick = bool("cast-with-left-click", true);
		castWithRightClick = bool("cast-with-right-click", false);
		respectItemCooldowns = bool("respect-item-cooldowns", false);
		cycleSpellsOnOffhandAction = bool("cycle-spells-with-offhand-action", false);

		ignoreDefaultBindings = bool("ignore-default-bindings", false);
		ignoreCastItemEnchants = bool("ignore-cast-item-enchants", true);
		ignoreCastItemNames = bool("ignore-cast-item-names", false);
		ignoreCastItemAmount = bool("ignore-cast-item-amount", true);
		ignoreCastItemNameColors = bool("ignore-cast-item-name-colors", false);
		ignoreCastItemBreakability = bool("ignore-cast-item-breakability", true);
		ignoreCastItemColor = bool("ignore-cast-item-color", true);
		ignoreCastItemPotionType = bool("ignore-cast-item-potion-types", true);
		ignoreCastItemTitle = bool("ignore-cast-item-title", true);
		ignoreCastItemAuthor = bool("ignore-cast-item-author", true);
		ignoreCastItemLore = bool("ignore-cast-item-lore", true);
		ignoreCastItemCustomModelData = bool("ignore-cast-item-custom-model-data", true);
		ignoreCastItemItemModel = bool("ignore-cast-item-item-model", true);
		ignoreCastItemDurability = ItemUtil.getMaterialList(stringList("ignore-cast-item-durability"), ArrayList::new);
		hideMagicItemTooltips = bool("hide-magic-items-tooltips", false);

		checkWorldPvpFlag = bool("check-world-pvp-flag", true);
		checkScoreboardTeams = bool("check-scoreboard-teams", false);
		showStrCostOnMissingReagents = bool("show-str-cost-on-missing-reagents", true);

		Set<Material> transparent = ItemUtil.getMaterialList(stringList("los-transparent-blocks"), HashSet::new);
		if (transparent.isEmpty()) transparent.addAll(List.of(Material.AIR, Material.VOID_AIR, Material.CAVE_AIR));
		losTransparentBlocks = transparent;
		losRaySize = config == null ? 0.2 : config.getDouble(PATH + "los-ray-size", 0.2);
		losIgnorePassableBlocks = bool("los-ignore-passable-blocks", true);
		FluidCollisionMode fluidMode;
		try {
			fluidMode = FluidCollisionMode.valueOf(string("los-fluid-collision-mode", "ALWAYS").toUpperCase());
		} catch (IllegalArgumentException e) {
			fluidMode = FluidCollisionMode.ALWAYS;
		}
		losFluidCollisionMode = fluidMode;
		globalRadius = integer("global-radius", 500);
		globalCooldown = integer("global-cooldown", 500);
		castOnAnimate = bool("cast-on-animate", false);
		useExpBarAsCastTimeBar = bool("use-exp-bar-as-cast-time-bar", true);
		cooldownsPersistThroughReload = bool("cooldowns-persist-through-reload", true);
		enableManaSystem = config != null && config.getBoolean("mana.enable-mana-system", false);

		Map<EntityType, String> names = new HashMap<>();
		if (config != null && config.contains(PATH + "entity-names")) {
			for (String key : config.getSection(PATH + "entity-names").getKeys(false)) {
				EntityType entityType = MobUtil.getEntityType(key);
				if (entityType == null) continue;
				names.put(entityType, string("entity-names." + key, ""));
			}
		}
		entityNames = names;

		textColor = ComponentUtil.getLegacyColor(string("text-color", null), NamedTextColor.DARK_AQUA);
		textFormat = string("text-format", "<" + textColor + "><text></" + textColor + ">");

		soundFailOnCooldown = string("sound-on-cooldown", null);
		soundFailMissingReagents = string("sound-missing-reagents", null);

		strUnknownSpell = string("str-unknown-spell", "You do not know a spell with that name.");
		strSpellChange = string("str-spell-change", "You are now using the %s spell.");
		strSpellChangeEmpty = string("str-spell-change-empty", "You are no longer using a spell.");
		strOnCooldown = string("str-on-cooldown", "That spell is on cooldown (%c seconds remaining).");
		strMissingReagents = string("str-missing-reagents", "You do not have the reagents for that spell.");
		strCantCast = string("str-cant-cast", "You can't cast that spell right now.");
		strCantBind = string("str-cant-bind", "You cannot bind that spell to that item.");
		strWrongWorld = string("str-wrong-world", "You cannot cast that spell here.");
		consoleName = string("console-name", "Admin");
	}

	private boolean bool(String key, boolean def) {
		return config == null ? def : config.getBoolean(PATH + key, def);
	}

	private int integer(String key, int def) {
		return config == null ? def : config.getInt(PATH + key, def);
	}

	private String string(String key, String def) {
		return config == null ? def : config.getString(PATH + key, def);
	}

	@NotNull
	private List<String> stringList(String key) {
		return config == null ? new ArrayList<>() : config.getStringList(PATH + key, new ArrayList<>());
	}

	// Debug and logging

	/**
	 * @return whether debug messages are on when the plugin loads; /se debug changes it at runtime
	 */
	public boolean debug() {
		return debug;
	}

	/**
	 * @return the debug level configured, before any change with /se debug
	 */
	public int getDebugLevelOriginal() {
		return debugLevel;
	}

	public boolean isDebugNull() {
		return debugNull;
	}

	public boolean isDebugNumberFormat() {
		return debugNumberFormat;
	}

	public boolean isDebugExceptions() {
		return debugExceptions;
	}

	public boolean errorLoggingEnabled() {
		return enableErrorLogging;
	}

	public int getErrorLogLimit() {
		return errorLogLimit;
	}

	public boolean profilingEnabled() {
		return enableProfiling;
	}

	public boolean checkForUpdates() {
		return checkForUpdates;
	}

	public boolean tabCompleteInternalNames() {
		return tabCompleteInternalNames;
	}

	public boolean shouldTerminateEffectlibEffects() {
		return terminateEffectlibInstances;
	}

	public int getEffectlibInstanceLimit() {
		return effectlibInstanceLimit;
	}

	public int getBroadcastRange() {
		return broadcastRange;
	}

	// Permissions

	public boolean grantOpsAllSpells() {
		return opsHaveAllSpells;
	}

	public boolean defaultAllPermsFalse() {
		return defaultAllPermsFalse;
	}

	public boolean ignoreGrantPerms() {
		return ignoreGrantPerms;
	}

	/**
	 * @return the value given to grant permissions when they are ignored
	 */
	public boolean ignoreGrantPermsFakeValue() {
		return ignoreGrantPermsFakeValue;
	}

	public boolean removeUngrantedSpells() {
		return removeUngrantedSpells;
	}

	public boolean hasCastPermsIgnored() {
		return ignoreCastPerms;
	}

	public boolean areTempGrantPermsEnabled() {
		return enableTempGrantPerms;
	}

	// Casting and cycling

	public boolean arePlayerSpellsSeparatedPerWorld() {
		return separatePlayerSpellsPerWorld;
	}

	public boolean canCycleToNoSpell() {
		return allowCycleToNoSpell;
	}

	public boolean areBowCycleButtonsReversed() {
		return reverseBowCycleButtons;
	}

	public boolean castBoundBowSpellsFromOffhand() {
		return castBoundBowSpellsFromOffhand;
	}

	public boolean canBowCycleSpellsSneaking() {
		return bowCycleSpellsSneaking;
	}

	public boolean showMessageOnCycle() {
		return alwaysShowMessageOnCycle;
	}

	public boolean cycleToCastableSpells() {
		return onlyCycleToCastableSpells;
	}

	public int getSpellIconSlot() {
		return spellIconSlot;
	}

	public boolean canCastWithFist() {
		return allowCastWithFist;
	}

	public boolean canCastWithLeftClick() {
		return castWithLeftClick;
	}

	public boolean canCastWithRightClick() {
		return castWithRightClick;
	}

	public boolean isRespectingItemCooldowns() {
		return respectItemCooldowns;
	}

	public boolean isCyclingSpellsOnOffhandAction() {
		return cycleSpellsOnOffhandAction;
	}

	public boolean isCastingOnAnimate() {
		return castOnAnimate;
	}

	public boolean useExpBarAsCastTimeBar() {
		return useExpBarAsCastTimeBar;
	}

	public boolean cooldownsPersistThroughReload() {
		return cooldownsPersistThroughReload;
	}

	public int getGlobalCooldown() {
		return globalCooldown;
	}

	public int getGlobalRadius() {
		return globalRadius;
	}

	public boolean isManaSystemEnabled() {
		return enableManaSystem;
	}

	public boolean checkWorldPvpFlag() {
		return checkWorldPvpFlag;
	}

	public boolean checkScoreboardTeams() {
		return checkScoreboardTeams;
	}

	public boolean showStrCostOnMissingReagents() {
		return showStrCostOnMissingReagents;
	}

	// Cast items

	public boolean ignoreDefaultBindings() {
		return ignoreDefaultBindings;
	}

	public boolean ignoreCastItemDurability(Material type) {
		return ignoreCastItemDurability.contains(type);
	}

	public boolean ignoreCastItemEnchants() {
		return ignoreCastItemEnchants;
	}

	public boolean ignoreCastItemAmount() {
		return ignoreCastItemAmount;
	}

	public boolean ignoreCastItemBreakability() {
		return ignoreCastItemBreakability;
	}

	public boolean ignoreCastItemColor() {
		return ignoreCastItemColor;
	}

	public boolean ignoreCastItemPotionType() {
		return ignoreCastItemPotionType;
	}

	public boolean ignoreCastItemTitle() {
		return ignoreCastItemTitle;
	}

	public boolean ignoreCastItemAuthor() {
		return ignoreCastItemAuthor;
	}

	public boolean ignoreCastItemLore() {
		return ignoreCastItemLore;
	}

	public boolean ignoreCastItemCustomModelData() {
		return ignoreCastItemCustomModelData;
	}

	public boolean ignoreCastItemItemModel() {
		return ignoreCastItemItemModel;
	}

	public boolean ignoreCastItemNames() {
		return ignoreCastItemNames;
	}

	public boolean ignoreCastItemNameColors() {
		return ignoreCastItemNameColors;
	}

	public boolean hideMagicItemTooltips() {
		return hideMagicItemTooltips;
	}

	// Line of sight

	/**
	 * Gets the blocks that are considered transparent for line of sight.
	 * @return set of block types
	 */
	public Set<Material> getTransparentBlocks() {
		return losTransparentBlocks;
	}

	public double getLosRaySize() {
		return losRaySize;
	}

	public boolean isIgnoringPassableBlocks() {
		return losIgnorePassableBlocks;
	}

	public FluidCollisionMode getFluidCollisionMode() {
		return losFluidCollisionMode;
	}

	// Text

	/**
	 * Gets the configured names of entity types, used in messages to players.
	 * @return map of entity types and names
	 */
	public Map<EntityType, String> getEntityNames() {
		return entityNames;
	}

	public NamedTextColor getLegacyTextColor() {
		return textColor;
	}

	public String getTextFormat() {
		return textFormat;
	}

	public String getCantCastMessage() {
		return strCantCast;
	}

	public String getCantBindMessage() {
		return strCantBind;
	}

	public String getWrongWorldMessage() {
		return strWrongWorld;
	}

	public String getOnCooldownMessage() {
		return strOnCooldown;
	}

	public String getSpellChangeMessage() {
		return strSpellChange;
	}

	public String getUnknownSpellMessage() {
		return strUnknownSpell;
	}

	public String getMissingReagentsMessage() {
		return strMissingReagents;
	}

	public String getSpellChangeEmptyMessage() {
		return strSpellChangeEmpty;
	}

	public String getConsoleName() {
		return consoleName;
	}

	public String getCooldownSound() {
		return soundFailOnCooldown;
	}

	public String getMissingReagentsSound() {
		return soundFailMissingReagents;
	}

}
