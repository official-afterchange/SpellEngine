package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class ManaVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		ManaHandler handler = SpellEngine.getManaHandler();
		if (handler == null) return 0d;

		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return 0d;

		return handler.getMana(p);
	}

	@Override
	public void set(String player, double amount) {
		ManaHandler handler = SpellEngine.getManaHandler();
		if (handler == null) return;

		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return;

		handler.setMana(p, (int) amount, ManaChangeReason.OTHER);
	}

}
