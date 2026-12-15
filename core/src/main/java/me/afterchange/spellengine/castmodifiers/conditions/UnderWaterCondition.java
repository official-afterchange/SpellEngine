package me.afterchange.spellengine.castmodifiers.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("underwater")
public class UnderWaterCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return caster.isUnderWater();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return target.isUnderWater();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
