package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class PlayersOnlineVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		return Bukkit.getOnlinePlayers().size();
	}

}
