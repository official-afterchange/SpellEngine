package me.afterchange.spellengine.variables.variabletypes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.variables.Variable;

@Name("distancetolocation")
public class DistanceToLocationVariable extends Variable {

	// If true, distance will be calculated across worlds.
	protected boolean crossWorld = false;
	
	protected Location targetLocation;
	
	// When calculating distance between locations between multiple worlds, the distance is multiplied by this value.
	protected double crossWorldDistanceMultiplier = 1.0;
	
	public DistanceToLocationVariable() {
		super();
	}
	
	@Override
	protected void init() {
		super.init();
		permanent = false;
	}
	
	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p == null) return defaultValue;
		
		if (targetLocation == null) return defaultValue;
		Location targetLoc = targetLocation.clone();

		Location originLocation = p.getLocation();
		if (!crossWorld && !LocationUtil.isSameWorld(originLocation, targetLoc)) return defaultValue;
		
		double multiplier = !LocationUtil.isSameWorld(originLocation, targetLoc) ? crossWorldDistanceMultiplier : 1.0;
		targetLoc.setWorld(originLocation.getWorld());
		return calculateReportedDistance(multiplier, originLocation, targetLoc);
	}

	@Override
	public void set(String player, double amount) {
		// No op
	}

	@Override
	public void reset(String player) {
		// No op with this
	}
	
	@Override
	public void loadExtraData(ConfigurationSection section) {
		super.loadExtraData(section);
		crossWorld = section.getBoolean("cross-world", false);
		targetLocation = LocationUtil.fromString(section.getString("target-location", "world,0,0,0"));
		crossWorldDistanceMultiplier = section.getDouble("cross-world-distance-multiplier", 1.0);
	}
	
	protected double calculateReportedDistance(double multiplier, Location origin, Location target) {
		return target.distance(origin) * multiplier;
	}

}
