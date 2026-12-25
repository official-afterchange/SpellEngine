package me.afterchange.spellengine.zones;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.zones.NoMagicZone.ZoneCheckResult;
import me.afterchange.spellengine.runtime.MagicLog;

public class NoMagicZoneManager {

	private Map<String, Class<? extends NoMagicZone>> zoneTypes;
	private Map<String, NoMagicZone> zones;
	private Set<NoMagicZone> zonesOrdered;

	public NoMagicZoneManager() {
		// Create zone types
		zoneTypes = new HashMap<>();
		addZoneType(NoMagicZoneCuboid.class);
	}

	// DEBUG INFO: level 3, loaded no magic zone, zoneName
	// DEBUG INFO: level 1, no magic zones loaded #
	public void load(MagicConfig config) {
		// Get zones
		zones = new HashMap<>();
		zonesOrdered = new TreeSet<>();

		Set<String> zoneNodes = config.getKeys("no-magic-zones");
		if (zoneNodes != null) {

			ConfigurationSection zoneConfig;
			String type;
			Class<? extends NoMagicZone> clazz;
			NoMagicZone zone;

			for (String node : zoneNodes) {
				zoneConfig = config.getSection("no-magic-zones." + node);
				if (zoneConfig == null) {
					MagicLog.error("Invalid no-magic zone '" + node + "': its options are missing.");
					continue;
				}

				// Check enabled
				if (!zoneConfig.getBoolean("enabled", true)) continue;

				// Get zone type
				type = zoneConfig.getString("type", "");
				if (type.isEmpty()) {
					MagicLog.error("Invalid no-magic zone type '" + type + "' on zone '" + node + "'");
					continue;
				}

				clazz = zoneTypes.get(type);
				if (clazz == null) {
					// Moved to the addon in 2.0.0.
					String hint = type.equalsIgnoreCase("worldguard") ? " (needs the SpellEngineWorldGuard addon)" : "";
					MagicLog.error("Invalid no-magic zone type '" + type + "' on zone '" + node + "'" + hint);
					continue;
				}

				DependsOn dependsOn = clazz.getAnnotation(DependsOn.class);
				if (dependsOn != null && !Util.checkPluginsEnabled(dependsOn.value())) {
					MagicLog.error("Could not load no magic zone type '" + type + "'.");
					continue;
				}

				// Create zone. An error in one zone (such as "point1: 1,2") skips it: thrown, it would stop the
				// whole load, and no spell could be cast.
				try {
					zone = clazz.getDeclaredConstructor().newInstance();
					zone.create(node, zoneConfig);
				} catch (Exception e) {
					MagicLog.error("Failed to create no-magic zone '" + node + "'", e);
					continue;
				}
				zones.put(node, zone);
				zonesOrdered.add(zone);
				MagicLog.debug(3, "Loaded no-magic zone: " + node);
			}
		}

		MagicLog.debug(1, "No-magic zones loaded: " + zones.size());
	}

	public boolean willFizzle(LivingEntity livingEntity, Spell spell) {
		return willFizzle(livingEntity.getLocation(), spell);
	}

	public boolean willFizzle(Location location, Spell spell) {
		if (zonesOrdered == null || zonesOrdered.isEmpty()) return false;
		for (NoMagicZone zone : zonesOrdered) {
			if (zone == null) return false;
			ZoneCheckResult result = zone.check(location, spell);
			if (result == ZoneCheckResult.DENY) return true;
			if (result == ZoneCheckResult.ALLOW) return false;
		}
		return false;
	}

	public boolean inZone(Player player, String zoneName) {
		return inZone(player.getLocation(), zoneName);
	}

	public boolean inZone(Location loc, String zoneName) {
		NoMagicZone zone = zones.get(zoneName);
		return zone != null && zone.inZone(loc);
	}

	public void sendNoMagicMessage(Spell spell, SpellData data) {
		for (NoMagicZone zone : zonesOrdered) {
			ZoneCheckResult result = zone.check(data.caster().getLocation(), spell);
			if (result != ZoneCheckResult.DENY) continue;
			MessageUtil.sendMessage(zone.getMessage(), data.caster(), data);
			return;
		}
	}

	public Map<String, Class<? extends NoMagicZone>> getZoneTypes() {
		return zoneTypes;
	}

	public Map<String, NoMagicZone> getZones() {
		return zones;
	}

	/**
	 * @param type must be annotated with {@link Name}.
	 */
	public void addZoneType(Class<? extends NoMagicZone> type) {
		Name name = type.getAnnotation(Name.class);
		if (name == null) throw new IllegalStateException("Missing 'Name' annotation on NoMagicZone class: " + type.getName());
		zoneTypes.put(name.value(), type);
	}

	public void disable() {
		if (zoneTypes != null) zoneTypes.clear();
		if (zones != null) zones.clear();
		zoneTypes = null;
		zones = null;
	}

}
