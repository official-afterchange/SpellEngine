package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("uptime")
public class UpTimeCondition extends Condition {

	private static final long startTime = System.currentTimeMillis();
	
	private int ms;
	
	@Override
	public boolean initialize(@NotNull String var) {
		try {
			ms = Integer.parseInt(var) * (int) TimeUtil.MILLISECONDS_PER_SECOND;
			return true;
		} catch (NumberFormatException e) {
			MagicLog.debugNumberFormat(e);
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkUptime();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkUptime();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkUptime();
	}

	private boolean checkUptime() {
		return System.currentTimeMillis() > startTime + ms;
	}

}
