package me.afterchange.spellengine.castmodifiers.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("silent")
public class SilentCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return var.isEmpty();
	}

	@Override
	public boolean check(LivingEntity caster) {
		return caster.isSilent();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return target.isSilent();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
