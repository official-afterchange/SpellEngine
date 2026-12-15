package me.afterchange.spellengine.spells;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.config.MagicConfig;

public abstract class TargetedSpell extends InstantSpell {

	public TargetedSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	/**
	 * Checks whether two locations are within a certain distance from each other.
	 *
	 * @param loc1  The first location
	 * @param loc2  The second location
	 * @param range The maximum distance
	 * @return true if the distance is less than the range, false otherwise
	 */
	protected boolean inRange(Location loc1, Location loc2, int range) {
		return loc1.distanceSquared(loc2) < range * range;
	}

}
