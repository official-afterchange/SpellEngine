package dev.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import dev.spellengine.util.Util;
import dev.spellengine.util.SpellUtil;
import dev.spellengine.variables.variabletypes.MetaVariable;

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
