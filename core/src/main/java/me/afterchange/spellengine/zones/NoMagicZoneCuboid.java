package me.afterchange.spellengine.zones;

import me.afterchange.spellengine.util.config.Name;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

@Name("cuboid")
public class NoMagicZoneCuboid extends NoMagicZone {
	
	private String worldName;

	private int minX;
	private int minY;
	private int minZ;

	private int maxX;
	private int maxY;
	private int maxZ;
	
	@Override
	public void initialize(ConfigurationSection config) {
		worldName = config.getString("world", "");
		
		int[] p1 = parsePoint(config, "point1");
		int[] p2 = parsePoint(config, "point2");

		int x1 = p1[0], y1 = p1[1], z1 = p1[2];
		int x2 = p2[0], y2 = p2[1], z2 = p2[2];
		
		if (x1 < x2) {
			minX = x1;
			maxX = x2;
		} else {
			minX = x2;
			maxX = x1;
		}

		if (y1 < y2) {
			minY = y1;
			maxY = y2;
		} else {
			minY = y2;
			maxY = y1;
		}

		if (z1 < z2) {
			minZ = z1;
			maxZ = z2;
		} else {
			minZ = z2;
			maxZ = z1;
		}
	}

	@Override
	public boolean inZone(Location location) {
		if (!worldName.equalsIgnoreCase(location.getWorld().getName())) return false;
		int x = location.getBlockX();
		int y = location.getBlockY();
		int z = location.getBlockZ();
		return minX <= x && x <= maxX && minY <= y && y <= maxY && minZ <= z && z <= maxZ;
	}
	
	private static int[] parsePoint(ConfigurationSection config, String key) {
		String value = config.getString(key, "0,0,0");
		String[] parts = value.replace(" ", "").split(",");
		if (parts.length != 3) throw new IllegalArgumentException("'" + key + "' must be 'x,y,z', not '" + value + "'");

		try {
			return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("'" + key + "' must be three whole numbers, not '" + value + "'");
		}
	}

}
