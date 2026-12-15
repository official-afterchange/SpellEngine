package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("storm")
public class StormCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return stormy(caster.getLocation());
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return stormy(target.getLocation());
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return stormy(location);
	}

	private boolean stormy(Location location) {
		return location.getWorld().hasStorm() || location.getWorld().isThundering();
	}

}
