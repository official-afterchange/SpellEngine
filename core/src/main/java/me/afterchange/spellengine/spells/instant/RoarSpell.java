package me.afterchange.spellengine.spells.instant;

import org.bukkit.entity.Mob;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;

public class RoarSpell extends InstantSpell {

	private final ConfigData<Double> radius;

	private final ConfigData<Boolean> cancelIfNoTargets;

	public RoarSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		radius = getConfigDataDouble("radius", 8F);

		strNoTarget = getConfigString("str-no-target", "No targets found.");

		cancelIfNoTargets = getConfigDataBoolean("cancel-if-no-targets", true);
	}

	@Override
	public CastResult cast(SpellData data) {
		double radius = Math.min(this.radius.get(data), SpellEngine.getSettings().getGlobalRadius());

		int count = 0;
		for (Entity entity : data.caster().getNearbyEntities(radius, radius, radius)) {
			if (!(entity instanceof Mob mob) || !validTargetList.canTarget(data.caster(), mob)) continue;

			SpellTargetEvent targetEvent = new SpellTargetEvent(this, data, mob);
			if (!targetEvent.callEvent()) continue;
			SpellData subData = targetEvent.getSpellData();

			LivingEntity le = targetEvent.getTarget();
			if (!(le instanceof Mob target)) continue;

			target.setTarget(subData.caster());
			count++;

			playSpellEffects(EffectPosition.TARGET, target, subData);
			playSpellEffectsTrail(subData.caster().getLocation(), target.getLocation(), subData);
		}

		if (cancelIfNoTargets.get(data) && count == 0) return noTarget(data);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public String getStrNoTarget() {
		return strNoTarget;
	}

	public void setStrNoTarget(String strNoTarget) {
		this.strNoTarget = strNoTarget;
	}

}
