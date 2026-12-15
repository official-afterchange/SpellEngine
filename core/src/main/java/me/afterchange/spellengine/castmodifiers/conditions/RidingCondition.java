package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.entity.MobUtil;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("riding")
public class RidingCondition extends Condition {

	private EntityType entityType;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return true;
		entityType = MobUtil.getEntityType(var);
		return entityType != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return isRiding(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return isRiding(target);
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean isRiding(LivingEntity target) {
		Entity vehicle = target.getVehicle();
		if (vehicle == null) return false;
		return entityType == null || vehicle.getType() == entityType;
	}

}
