package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("gamemode")
public class GameModeCondition extends Condition {

	private GameMode mode;

	@Override
	public boolean initialize(@NotNull String var) {
		try {
			mode = GameMode.valueOf(var.toUpperCase());
			return true;
		} catch (IllegalArgumentException e) {
			mode = null;
			DebugHandler.debugIllegalArgumentException(e);
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return gameMode(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return gameMode(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean gameMode(LivingEntity target) {
		if (mode == null) return false;
		if (!(target instanceof Player pl)) return false;
		return pl.getGameMode() == mode;
	}

}
