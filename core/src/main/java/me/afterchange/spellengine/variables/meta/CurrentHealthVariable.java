package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class CurrentHealthVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) return p.getHealth();
		return 0D;
	}

	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return;

		double max = Util.getMaxHealth(p);
		if (amount < 0) amount = 0;
		if (amount > max) amount = max;

		p.setHealth(amount);
		SpellUtil.updateManaBar(p);
	}

}
