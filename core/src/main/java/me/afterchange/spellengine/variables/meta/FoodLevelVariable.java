package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class FoodLevelVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) return p.getFoodLevel();
		return 0;
	}
	
	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return;

		p.setFoodLevel((int) amount);
		SpellUtil.updateManaBar(p);
	}

}
