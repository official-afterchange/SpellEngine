package me.afterchange.spellengine.spells.instant;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Collections;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.command.CommandSender;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.DeprecationNotice;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.text.TxtUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;

/**
 * Teleports the caster to their mark. {@code .targeted.RecallSpell} brings the entity the caster looks at to the mark instead.
 */
public class RecallSpell extends InstantSpell implements TargetedEntitySpell, BlockingSuggestionProvider.Strings<CommandSourceStack> {

	private static final DeprecationNotice RECALL_TARGET_DEPRECATION = new DeprecationNotice(
		"The 'recall-target' option of '.instant.RecallSpell' does not belong to an instant spell.",
		"Use '.targeted.RecallSpell', which brings the entity the caster looks at to the mark, and remove 'recall-target'.",
		"It will be removed in 2.0.0."
	);

	private final ConfigData<Double> maxRange;

	private final ConfigData<Boolean> useRespawnLocation;
	private final ConfigData<Boolean> allowCrossWorld;
	private final ConfigData<Boolean> recallTarget;

	private String strNoMark;
	private String strTooFar;
	private String strOtherWorld;
	private String strRecallFailed;

	private MarkSpell markSpell;
	private final String markSpellName;

	public RecallSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		maxRange = getConfigDataDouble("max-range", 0);

		useRespawnLocation = getConfigDataBoolean("use-respawn-location", getConfigDataBoolean("use-bed-location", false));
		allowCrossWorld = getConfigDataBoolean("allow-cross-world", true);
		recallTarget = getConfigDataBoolean("recall-target", false);
		SpellEngine.getDeprecationManager().addDeprecation(this, RECALL_TARGET_DEPRECATION, configKeyExists("recall-target") && getClass() == RecallSpell.class);

		strNoMark = getConfigString("str-no-mark", "You have no mark to recall to.");
		strTooFar = getConfigString("str-too-far", "You mark is too far away.");
		strOtherWorld = getConfigString("str-other-world", "Your mark is in another world.");
		strRecallFailed = getConfigString("str-recall-failed", "Could not recall.");
		markSpellName = getConfigString("mark-spell", "mark");
	}

	@Override
	public void initialize() {
		super.initialize();

		Spell spell = SpellEngine.getSpellByInternalName(markSpellName);
		if (spell instanceof MarkSpell) markSpell = (MarkSpell) spell;
		else SpellEngine.error("RecallSpell '" + internalName + "' has an invalid mark-spell defined!");
	}

	@Override
	public CastResult cast(SpellData data) {
		// Deprecated, see RECALL_TARGET_DEPRECATION: .targeted.RecallSpell does this.
		if (recallTarget.get(data)) {
			TargetInfo<LivingEntity> info = getTargetedEntity(data);
			if (info.noTarget()) return noTarget(info);

			return castAtEntity(info.spellData());
		}

		Location markLocation;

		boolean hasPerm = data.caster() instanceof Player caster && SpellEngine.getSpellbook(caster).hasAdvancedPerm(internalName);
		if (data.hasArgs() && data.args().length == 1 && hasPerm) {
			Player target = PlayerUtil.matchSinglePlayer(data.args()[0]);
			// An unknown player has no mark: do not fall back to the default mark.
			markLocation = target == null ? null : getRecallLocation(target, data);
		} else markLocation = getRecallLocation(data.caster(), data);

		return recall(data, data.caster(), markLocation);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		return recall(data, data.target(), getRecallLocation(data.caster(), data));
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<CommandSourceStack> context, @NotNull CommandInput input) {
		CommandSourceStack stack = context.sender();

		CommandSender executor = Objects.requireNonNullElse(stack.getExecutor(), stack.getSender());
		if (!(executor instanceof Player caster)) return Collections.emptyList();

		Spellbook spellbook = SpellEngine.getSpellbook(caster);
		if (!spellbook.hasAdvancedPerm(internalName)) return Collections.emptyList();

		return TxtUtil.tabCompletePlayerName(executor);
	}

	private CastResult recall(SpellData data, LivingEntity entity, Location markLocation) {
		if (markLocation == null) {
			sendMessage(strNoMark, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		if (!allowCrossWorld.get(data) && !entity.getWorld().equals(markLocation.getWorld())) {
			sendMessage(strOtherWorld, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Location from = entity.getLocation();

		double maxRange = this.maxRange.get(data);
		if (maxRange > 0 && markLocation.distanceSquared(from) > maxRange * maxRange) {
			sendMessage(strTooFar, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		if (data.caster() instanceof Vehicle || !data.caster().isValid()) {
			SpellEngine.error("Recall teleport blocked for " + data.caster().getName());
			sendMessage(strRecallFailed, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		entity.teleportAsync(markLocation);
		playSpellEffects(EffectPosition.CASTER, data.caster(), data);
		playSpellEffects(EffectPosition.TARGET, markLocation, data);
		playSpellEffects(EffectPosition.START_POSITION, from, data);
		playSpellEffects(EffectPosition.END_POSITION, markLocation, data);
		playSpellEffectsTrail(from, markLocation, data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private Location getRecallLocation(LivingEntity entity, SpellData data) {
		if (useRespawnLocation.get(data)) {
			if (!(entity instanceof Player player)) return null;
			Location location = player.getRespawnLocation();
			return location == null ? player.getWorld().getSpawnLocation() : location;
		}
		return markSpell == null ? null : markSpell.getEffectiveMark(entity);
	}

	public String getStrNoMark() {
		return strNoMark;
	}

	public void setStrNoMark(String strNoMark) {
		this.strNoMark = strNoMark;
	}

	public String getStrTooFar() {
		return strTooFar;
	}

	public void setStrTooFar(String strTooFar) {
		this.strTooFar = strTooFar;
	}

	public String getStrOtherWorld() {
		return strOtherWorld;
	}

	public void setStrOtherWorld(String strOtherWorld) {
		this.strOtherWorld = strOtherWorld;
	}

	public String getStrRecallFailed() {
		return strRecallFailed;
	}

	public void setStrRecallFailed(String strRecallFailed) {
		this.strRecallFailed = strRecallFailed;
	}

	public MarkSpell getMarkSpell() {
		return markSpell;
	}

	public void setMarkSpell(MarkSpell markSpell) {
		this.markSpell = markSpell;
	}

}
