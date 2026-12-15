package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("chance")
public class ChanceCondition extends Condition {

	private double chance;

	@Override
	public boolean initialize(@NotNull String var) {
		try {
			chance = Double.parseDouble(var) / 100D;
			return chance >= 0D && chance <= 1D;
		} catch (NumberFormatException e) {
			DebugHandler.debugNumberFormat(e);
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return chance();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return chance();
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return chance();
	}

	private boolean chance() {
		return chance != 0 && (chance == 1 || ThreadLocalRandom.current().nextDouble() < chance);
	}

}
