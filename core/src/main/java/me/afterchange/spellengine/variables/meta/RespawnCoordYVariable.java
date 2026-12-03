package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class RespawnCoordYVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return 0D;

		Location loc = p.getRespawnLocation();
		if (loc != null) return loc.getY();
		return p.getWorld().getSpawnLocation().getY();
	}

	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return;

		Location to = p.getRespawnLocation();
		if (to == null) return;
		to.setY(amount);
		p.setRespawnLocation(to, true);
	}

}
