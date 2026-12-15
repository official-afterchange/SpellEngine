package me.afterchange.spellengine.spells.instant;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.MobUtil;

public class PurgeSpell extends InstantSpell implements TargetedLocationSpell {

	private List<EntityType> entities;

	private final ConfigData<Double> radius;

	private final ConfigData<Boolean> powerAffectsRadius;

	public PurgeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		radius = getConfigDataDouble("radius", 15);

		powerAffectsRadius = getConfigDataBoolean("power-affects-radius", true);

		List<String> list = getConfigStringList("entities", null);
		if (list != null && !list.isEmpty()) {
			entities = new ArrayList<>();
			for (String s : list) {
				EntityType t = MobUtil.getEntityType(s);
				if (t != null) entities.add(t);
				else SpellEngine.error("PurgeSpell '" + internalName + "' has an invalid entity defined: " + s);
			}

			if (entities.isEmpty()) entities = null;
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		return castAtLocation(data.location(data.caster().getLocation()));
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Location loc = data.location();

		double radius = this.radius.get(data);
		if (powerAffectsRadius.get(data)) radius *= data.power();
		radius = Math.min(radius, SpellEngine.getSettings().getGlobalRadius());

		boolean killed = false;
		for (LivingEntity target : loc.getNearbyLivingEntities(radius)) {
			if (target instanceof Player) continue;
			if (!validTargetList.canTarget(data.caster(), target)) continue;
			if (entities != null && !entities.contains(target.getType())) continue;

			SpellData subData = data.target(target);
			playSpellEffectsTrail(loc, target.getLocation(), subData);
			playSpellEffects(EffectPosition.TARGET, target, subData);

			target.setHealth(0);
			killed = true;
		}
		if (!killed) return noTarget(data);

		if (data.hasCaster()) playSpellEffects(EffectPosition.CASTER, data.caster(), data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public List<EntityType> getEntities() {
		return entities;
	}

}
