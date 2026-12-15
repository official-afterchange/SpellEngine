package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("raining")
public class RainingCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return isRaining(caster.getLocation());
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return isRaining(target.getLocation());
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return isRaining(location);
	}

	private boolean isRaining(Location location) {
		return location.getWorld().hasStorm();
	}

}
