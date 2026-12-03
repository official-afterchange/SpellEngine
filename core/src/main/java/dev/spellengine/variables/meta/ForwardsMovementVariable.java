package dev.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import dev.spellengine.variables.variabletypes.MetaVariable;

public class ForwardsMovementVariable extends MetaVariable {

	@Override
	public double getValue(String p) {
		Player player = Bukkit.getPlayerExact(p);
		if (player == null) return 0D;
		return player.getForwardsMovement();
	}

}
