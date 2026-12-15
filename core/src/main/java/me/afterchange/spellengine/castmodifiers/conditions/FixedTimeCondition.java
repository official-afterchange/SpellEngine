package me.afterchange.spellengine.castmodifiers.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("fixedtime")
public class FixedTimeCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return caster.getWorld().isFixedTime();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return target.getWorld().isFixedTime();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return location.getWorld().isFixedTime();
	}

}
