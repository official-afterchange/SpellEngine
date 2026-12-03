package dev.spellengine.variables.meta;

import org.bukkit.Bukkit;

import dev.spellengine.variables.variabletypes.MetaVariable;

public class PlayersOnlineVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		return Bukkit.getOnlinePlayers().size();
	}

}
