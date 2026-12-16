package me.afterchange.spellengine.spells.instant;

import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.AtomicFile;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Marks where the caster is. {@code .targeted.MarkSpell} marks the entity the caster looks at instead.
 */
public class MarkSpell extends InstantSpell implements TargetedLocationSpell {

	private Map<UUID, Location> marks;
	// Marks of players, offline ones included: only these are saved.
	private final Set<UUID> playerMarks = new HashSet<>();
	// Marks placed on an entity: they follow it. Owner -> marked entity.
	private final Map<UUID, UUID> entityMarks = new HashMap<>();
	// Saved marks in worlds that are not loaded, as read from the file: written back as they are.
	private final Map<UUID, String> unloadedMarks = new HashMap<>();

	private Location defaultMark;

	private boolean permanentMarks;
	private boolean enableDefaultMarks;
	private boolean useAsRespawnLocation;

	public MarkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		marks = new HashMap<>();

		if (configKeyExists("mark-entities"))
			MagicLog.error("MarkSpell '" + internalName + "': 'mark-entities' was removed in 2.0.0. Use '.targeted.MarkSpell', which marks the entity the caster looks at.");
		permanentMarks = getConfigBoolean("permanent-marks", true);
		enableDefaultMarks = getConfigBoolean("enable-default-marks", false);
		useAsRespawnLocation = getConfigBoolean("use-as-respawn-location", false);

		if (enableDefaultMarks) {
			defaultMark = LocationUtil.fromString(getConfigString("default-mark", "world,0,0,0"));
			if (defaultMark == null) {
				MagicLog.error("MarkSpell '" + internalName + "' has an invalid default-mark defined!");
				MagicLog.error("Invalid default mark on MarkSpell '" + spellName + '\'');
			}
		}

		if (permanentMarks) loadMarks();
	}

	@Override
	public CastResult cast(SpellData data) {
		putMark(data.caster(), data.caster().getLocation());
		if (permanentMarks) saveMarks();
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		putMark(data.caster(), data.location());
		if (permanentMarks) saveMarks();
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	/**
	 * Puts the caster's mark on the target: it follows the entity.
	 * <p>
	 * Not a TargetedEntitySpell: as a sub-spell, the mark keeps going to a location, as it always did.
	 */
	public CastResult markEntity(SpellData data) {
		if (!data.hasCaster() || !data.hasTarget()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		putMark(data.caster(), data.target().getLocation());
		entityMarks.put(getKey(data.caster()), data.target().getUniqueId());
		if (permanentMarks) saveMarks();
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		if (permanentMarks) return;

		UUID key = getKey(event.getPlayer());
		marks.remove(key);
		entityMarks.remove(key);
	}

	@EventHandler
	public void onPlayerRespawn(PlayerRespawnEvent event) {
		if (!useAsRespawnLocation) return;
		Location loc = getMark(getKey(event.getPlayer()));
		if (loc != null) event.setRespawnLocation(loc);
		else if (enableDefaultMarks && defaultMark != null) event.setRespawnLocation(defaultMark);
	}

	public Location getDefaultMark() {
		return defaultMark;
	}

	public void setDefaultMark(Location defaultMark) {
		this.defaultMark = defaultMark;
	}

	public boolean shouldMarksBePermanent() {
		return permanentMarks;
	}

	public void setPermanentMarks(boolean permanentMarks) {
		this.permanentMarks = permanentMarks;
	}

	public boolean areDefaultMarksEnabled() {
		return enableDefaultMarks;
	}

	public void setEnableDefaultMarks(boolean enableDefaultMarks) {
		this.enableDefaultMarks = enableDefaultMarks;
	}

	public boolean shouldUseAsRespawnLocation() {
		return useAsRespawnLocation;
	}

	public void setUseAsRespawnLocation(boolean useAsRespawnLocation) {
		this.useAsRespawnLocation = useAsRespawnLocation;
	}

	public Map<UUID, Location> getMarks() {
		return marks;
	}

	/**
	 * @return the marks placed on an entity: the owner's UUID, then the marked entity's
	 */
	public Map<UUID, UUID> getEntityMarks() {
		return entityMarks;
	}

	public void setMarks(Map<UUID, Location> newMarks) {
		marks = newMarks;
		entityMarks.keySet().retainAll(newMarks.keySet());
		playerMarks.clear();
		for (UUID uuid : newMarks.keySet())
			if (Bukkit.getEntity(uuid) instanceof Player || Bukkit.getOfflinePlayer(uuid).hasPlayedBefore()) playerMarks.add(uuid);
		if (permanentMarks) saveMarks();
	}

	private File marksFile() {
		return new File(SpellEngine.getInstance().getDataFolder(), "marks-" + internalName + ".txt");
	}

	private void loadMarks() {
		File file = marksFile();
		if (!file.exists()) return;

		List<String> lines;
		try {
			lines = Files.readAllLines(file.toPath());
		} catch (IOException e) {
			MagicLog.error("MarkSpell '" + internalName + "' failed to read its marks.", e);
			return;
		}

		for (String line : lines) {
			if (line.isEmpty()) continue;
			try {
				String[] data = line.split(":");

				UUID uuid = UUID.fromString(data[0].toLowerCase());
				World world = Bukkit.getWorld(data[1]);
				if (world == null) {
					// Its world is not loaded (deleted, renamed, or loaded later): kept as it is, for when it is back.
					unloadedMarks.put(uuid, line);
					continue;
				}

				double x = Double.parseDouble(data[2]);
				double y = Double.parseDouble(data[3]);
				double z = Double.parseDouble(data[4]);
				float yaw = Float.parseFloat(data[5]);
				float pitch = Float.parseFloat(data[6]);

				marks.put(uuid, new Location(world, x, y, z, yaw, pitch));
				if (data.length > 7) entityMarks.put(uuid, UUID.fromString(data[7]));
				playerMarks.add(uuid);
			} catch (Exception e) {
				MagicLog.error("MarkSpell '" + internalName + "' failed to load mark: " + line);
			}
		}
	}

	private void putMark(LivingEntity entity, Location location) {
		UUID key = getKey(entity);
		marks.put(key, location);
		unloadedMarks.remove(key);
		entityMarks.remove(key);
		if (entity instanceof Player) playerMarks.add(key);
		else playerMarks.remove(key);
	}

	private void saveMarks() {
		StringBuilder content = new StringBuilder();
		for (Map.Entry<UUID, Location> entry : marks.entrySet()) {
			UUID uuid = entry.getKey();
			// Only players' marks are kept, offline players' included: an offline player is no entity.
			if (!playerMarks.contains(uuid)) continue;

			// For a mark on an entity, its last known location, then the entity.
			Location loc = getMark(uuid);
			if (loc == null || loc.getWorld() == null) continue;

			content.append(uuid)
				.append(':').append(loc.getWorld().getName())
				.append(':').append(loc.getX())
				.append(':').append(loc.getY())
				.append(':').append(loc.getZ())
				.append(':').append(loc.getYaw())
				.append(':').append(loc.getPitch());

			UUID marked = entityMarks.get(uuid);
			if (marked != null) content.append(':').append(marked);

			content.append('\n');
		}

		for (String line : unloadedMarks.values()) content.append(line).append('\n');

		try {
			AtomicFile.write(marksFile(), content.toString());
		} catch (IOException e) {
			MagicLog.error("Error saving marks with MarkSpell: " + internalName, e);
		}
	}

	public UUID getKey(LivingEntity livingEntity) {
		if (livingEntity == null) return null;
		return livingEntity.getUniqueId();
	}

	public boolean usesDefaultMark() {
		return enableDefaultMarks;
	}

	/**
	 * The mark of this key. A mark placed on an entity is where the entity is now, or where it was last seen when it is
	 * not loaded or no longer exists.
	 */
	public Location getMark(UUID key) {
		if (key == null) return null;

		UUID marked = entityMarks.get(key);
		if (marked != null) {
			Entity entity = Bukkit.getEntity(marked);
			if (entity != null && entity.isValid()) {
				Location location = entity.getLocation();
				marks.put(key, location);
				return location.clone();
			}
		}

		Location mark = marks.get(key);
		return mark == null ? null : mark.clone();
	}

	public Location getEffectiveMark(LivingEntity livingEntity) {
		Location mark = getMark(getKey(livingEntity));
		if (mark == null) return enableDefaultMarks ? defaultMark : null;
		return mark;
	}

	public Location getEffectiveMark(String player) {
		Player pl = Bukkit.getPlayerExact(player);
		if (pl == null) return null;
		if (!pl.isOnline()) return null;
		Location mark = getMark(pl.getUniqueId());
		if (mark == null) return enableDefaultMarks ? defaultMark : null;
		return mark;
	}

}
