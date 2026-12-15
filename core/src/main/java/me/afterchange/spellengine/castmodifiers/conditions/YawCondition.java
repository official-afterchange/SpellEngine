package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("yaw")
public class YawCondition extends OperatorCondition {
	
	private float yaw;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.length() < 2 || !super.initialize(var)) return false;

		try {
			yaw = Float.parseFloat(var.substring(1));
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return yaw(caster.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return yaw(target.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return yaw(location);
	}

	private boolean yaw(Location location) {
		return compare(location.getYaw(), yaw);
	}

}
