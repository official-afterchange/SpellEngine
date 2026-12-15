package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class ModifyCooldownSpell extends TargetedSpell implements TargetedEntitySpell {

	private SpellFilter filter;

	private final ConfigData<Float> seconds;
	private final ConfigData<Float> multiplier;

	private final ConfigData<Boolean> powerAffectsSeconds;
	private final ConfigData<Boolean> powerAffectsMultiplier;

	public ModifyCooldownSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		seconds = getConfigDataFloat("seconds", 1F);
		multiplier = getConfigDataFloat("multiplier", 0F);

		powerAffectsSeconds = getConfigDataBoolean("power-affects-seconds", true);
		powerAffectsMultiplier = getConfigDataBoolean("power-affects-multiplier", true);
	}

	@Override
	protected void initialize() {
		super.initialize();

		filter = getConfigSpellFilter();
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		float sec = seconds.get(data);
		if (powerAffectsSeconds.get(data)) sec *= data.power();

		float mult = multiplier.get(data);
		if (powerAffectsMultiplier.get(data)) mult /= data.power();

		for (Spell spell : SpellEngine.spells()) {
			if (!filter.check(spell)) continue;

			float cd = spell.getCooldown(data.target()) - sec;
			if (mult > 0) cd *= mult;
			if (cd < 0) cd = 0;
			spell.setCooldown(data.target(), cd, data, false);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
