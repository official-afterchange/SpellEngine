package me.afterchange.spellengine.worldguard.zones;

import me.afterchange.spellengine.zones.NoMagicZone;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.protection.regions.RegionType;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("worldguard")
@DependsOn("WorldGuard")
public class NoMagicZoneWorldGuard extends NoMagicZone {

	private String worldName;
	private String regionName;

	// Whether the missing region was reported: inZone runs at every cast, the console would be flooded.
	private boolean reportedMissingRegion = false;

	@Override
	public void initialize(ConfigurationSection config) {
		worldName = config.getString("world");
		regionName = config.getString("region");

		// Reported once, when loading: the zone then never applies.
		if (regionName == null) MagicLog.error("No-magic zone '" + getId() + "' has no 'region': it applies nowhere.");
		else if (worldName == null) MagicLog.error("No-magic zone '" + getId() + "' has no 'world': it applies nowhere.");
	}

	@Override
	public boolean inZone(Location location) {
		if (regionName == null || worldName == null) return false;

		World world = location.getWorld();
		if (world == null || !world.getName().equals(worldName)) return false;

		RegionManager regionManager = WorldGuard.getInstance()
			.getPlatform()
			.getRegionContainer()
			.get(BukkitAdapter.adapt(world));

		ProtectedRegion region = regionManager == null ? null : regionManager.getRegion(regionName);
		if (region == null) {
			// Once until it exists: the region can be created later, without a reload.
			if (!reportedMissingRegion) MagicLog.error("No-magic zone '" + getId() + "': there is no WorldGuard region '" + regionName + "' in the world '" + worldName + "'.");
			reportedMissingRegion = true;
			return false;
		}
		reportedMissingRegion = false;

		return region.getType() == RegionType.GLOBAL || region.contains(location.getBlockX(), location.getBlockY(), location.getBlockZ());
	}

}
