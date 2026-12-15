package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.MobUtil;

public class SwitchHealthSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Boolean> requireLesserHealthPercent;
	private final ConfigData<Boolean> requireGreaterHealthPercent;

	public SwitchHealthSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		requireLesserHealthPercent = getConfigDataBoolean("require-lesser-health-percent", false);
		requireGreaterHealthPercent = getConfigDataBoolean("require-greater-health-percent", false);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		double casterMax = MobUtil.getMaxHealth(data.caster());
		double targetMax = MobUtil.getMaxHealth(data.target());

		double casterPct = data.caster().getHealth() / casterMax;
		double targetPct = data.target().getHealth() / targetMax;

		if (requireGreaterHealthPercent.get(data) && casterPct <= targetPct) return noTarget(data);
		if (requireLesserHealthPercent.get(data) && casterPct >= targetPct) return noTarget(data);

		data.caster().setHealth(targetPct * casterMax);
		data.target().setHealth(casterPct * targetMax);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
