package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("night")
public class NightCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return night(caster.getWorld());
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return night(target.getWorld());
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return night(location.getWorld());
	}

	private boolean night(World world) {
		return !world.isFixedTime() && !world.isDayTime();
	}

}
