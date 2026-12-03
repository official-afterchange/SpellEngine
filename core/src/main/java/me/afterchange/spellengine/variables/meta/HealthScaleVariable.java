package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class HealthScaleVariable extends MetaVariable {
	
	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) return p.getHealthScale();
		return 0D;
	}
	
	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return;

		p.setHealthScale(amount);
		SpellUtil.updateManaBar(p);
	}

}
