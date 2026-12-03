package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class FreezeTicksVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		return p == null ? 0 : p.getFreezeTicks();
	}

	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) p.setFreezeTicks((int) amount);
	}

}
