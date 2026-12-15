package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("alive")
public class AliveCondition extends OperatorCondition {

	private int time;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.length() < 2 || !super.initialize(var)) return false;

		try {
			time = Integer.parseInt(var.substring(1));
			return true;
		} catch (NumberFormatException e) {
			DebugHandler.debugNumberFormat(e);
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return alive(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return alive(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean alive(LivingEntity target) {
		if (!(target instanceof Player p)) return false;
		return compare(SpellEngine.getLifeLengthTracker().getCurrentLifeLength(p), time);
	}

}
