package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("playercount")
public class PlayerCountCondition extends OperatorCondition {

	private int count;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.length() < 2 || !super.initialize(var)) return false;

		try {
			count = Integer.parseInt(var.substring(1));
			return true;
		} catch (NumberFormatException e) {
			MagicLog.error("Invalid player count '" + var.substring(1) + "' in 'playercount' condition.", e);
		}
		return false;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return playerCount();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return playerCount();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return playerCount();
	}

	private boolean playerCount() {
		return compare(Bukkit.getOnlinePlayers().size(), count);
	}

}
