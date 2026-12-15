package me.afterchange.spellengine.variables.variabletypes;

import org.bukkit.Location;

import me.afterchange.spellengine.util.config.Name;

@Name("squareddistancetolocation")
public class SquaredDistanceToLocationVariable extends DistanceToLocationVariable {

	public SquaredDistanceToLocationVariable() {
		super();
	}
	
	@Override
	protected double calculateReportedDistance(double multiplier, Location origin, Location target) {
		return target.distanceSquared(origin) * multiplier;
	}
	
}
