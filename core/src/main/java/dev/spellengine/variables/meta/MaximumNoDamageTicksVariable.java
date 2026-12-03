package dev.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import dev.spellengine.variables.variabletypes.MetaVariable;

public class MaximumNoDamageTicksVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) return p.getMaximumNoDamageTicks();
		return 0;
	}
	
	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) p.setMaximumNoDamageTicks((int) amount);
	}

}
