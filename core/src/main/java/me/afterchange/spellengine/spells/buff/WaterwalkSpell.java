package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.VisibleForTesting;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;

/**
 * Makes the surface of water solid for the buffed player. The water blocks of the surface around the player are
 * replaced, for that player only, by waterlogged barriers: they look like water but have a full collision box, so the
 * player walks on them like on any block. The server still sees water, and so do other players and mobs.
 */
public class WaterwalkSpell extends BuffSpell {

	/**
	 * Blocks that hold water and have no collision box: a waterlogged barrier can stand in for them.
	 */
	private static final Set<Material> REPLACEABLE = EnumSet.of(
		Material.WATER,
		Material.BUBBLE_COLUMN,
		Material.KELP,
		Material.KELP_PLANT,
		Material.SEAGRASS,
		Material.TALL_SEAGRASS
	);

	/**
	 * How far under the feet the surface is looked for, so it is already solid when a falling player reaches it.
	 */
	private static final int SCAN_DEPTH = 4;

	private static final int REFRESH_INTERVAL = 5;
	private static final int USE_INTERVAL = 20;

	private static final BlockData SURFACE = Material.BARRIER.createBlockData(data -> ((Waterlogged) data).setWaterlogged(true));

	private final Map<UUID, Walker> walkers;

	private final ConfigData<Integer> radius;
	private final ConfigData<Boolean> diveOnSneak;
	private final ConfigData<Double> liftHeight;

	private int taskId = -1;
	private int ticks;

	public WaterwalkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		radius = getConfigDataInt("radius", 2);
		diveOnSneak = getConfigDataBoolean("dive-on-sneak", true);
		liftHeight = getConfigDataDouble("lift-height", 0.9);

		walkers = new HashMap<>();
	}

	@Override
	public boolean castBuff(SpellData data) {
		if (!(data.target() instanceof Player target)) return false;

		double liftHeight = Math.clamp(this.liftHeight.get(data), 0, 1);
		Walker walker = new Walker(Math.max(radius.get(data), 0), diveOnSneak.get(data), liftHeight);
		walkers.put(target.getUniqueId(), walker);
		update(target, walker, target.isSneaking());

		startTicker();
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		turnOffBuff(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return walkers.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		Walker walker = walkers.remove(entity.getUniqueId());
		if (walker != null && entity instanceof Player player) restore(player, walker, walker.surface);

		if (walkers.isEmpty()) stopTicker();
	}

	@Override
	protected void turnOff() {
		super.turnOff();

		stopTicker();
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return walkers.keySet();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onMove(PlayerMoveEvent event) {
		if (walkers.isEmpty()) return;
		// In the surface block, every move counts: a swimmer holding jump bobs up and down inside it.
		if (!event.hasChangedBlock() && !isSurface(event.getTo().getBlock())) return;

		Player player = event.getPlayer();
		Walker walker = walkers.get(player.getUniqueId());
		if (walker == null) return;

		update(player, walker, event.getTo(), player.isSneaking());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onToggleSneak(PlayerToggleSneakEvent event) {
		if (walkers.isEmpty()) return;

		Player player = event.getPlayer();
		Walker walker = walkers.get(player.getUniqueId());
		if (walker == null || !walker.diveOnSneak) return;

		// The player is not sneaking yet while the event runs.
		update(player, walker, event.isSneaking());
	}

	/**
	 * @return the blocks shown as solid surface to the player, empty if the buff is not active
	 */
	@VisibleForTesting
	public Set<Block> getSurface(Player player) {
		Walker walker = walkers.get(player.getUniqueId());
		return walker == null ? Set.of() : Collections.unmodifiableSet(walker.surface);
	}

	private void update(Player player, Walker walker, boolean sneaking) {
		update(player, walker, player.getLocation(), sneaking);
	}

	private void update(Player player, Walker walker, Location location, boolean sneaking) {
		if (sneaking && walker.diveOnSneak) {
			show(player, walker, Set.of());
			return;
		}

		Block lift = findSurfaceAbove(location, walker.liftHeight);
		if (lift != null) {
			location = location.clone();
			location.setY(lift.getY() + 1);

			show(player, walker, findSurface(location, walker.radius));
			player.teleport(location);
			return;
		}

		show(player, walker, findSurface(location, walker.radius));
	}

	/**
	 * Sends the new surface to the player, and gives back the real blocks of the old one that are not part of it.
	 */
	private void show(Player player, Walker walker, Set<Block> surface) {
		World world = player.getWorld();

		if (walker.world != null && !walker.world.equals(world)) {
			// The fake blocks went away with the old world on the client.
			walker.surface.clear();
		}
		walker.world = world;

		Set<Block> old = new HashSet<>(walker.surface);
		old.removeAll(surface);
		restore(player, walker, old);

		// Sent again every time: a block update from the server replaces a fake block on the client.
		for (Block block : surface) player.sendBlockChange(block.getLocation(), SURFACE);

		walker.surface.clear();
		walker.surface.addAll(surface);
	}

	private void restore(Player player, Walker walker, Collection<Block> blocks) {
		if (blocks.isEmpty()) return;

		if (player.isOnline() && player.getWorld().equals(walker.world)) {
			for (Block block : blocks) player.sendBlockChange(block.getLocation(), block.getBlockData());
		}

		if (blocks != walker.surface) walker.surface.removeAll(blocks);
		else walker.surface.clear();
	}

	/**
	 * @return the surface blocks, within {@code radius} columns, that lie entirely under the feet at {@code location}
	 */
	private static Set<Block> findSurface(Location location, int radius) {
		World world = location.getWorld();
		Set<Block> surface = new HashSet<>();
		if (world == null) return surface;

		// The highest block whose top is at or below the feet.
		int topY = (int) Math.floor(location.getY() + 0.001) - 1;
		int minY = Math.max(topY - SCAN_DEPTH, world.getMinHeight());
		int centerX = location.getBlockX();
		int centerZ = location.getBlockZ();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (dx * dx + dz * dz > radius * radius + radius) continue;

				int x = centerX + dx;
				int z = centerZ + dz;
				if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;

				for (int y = topY; y >= minY; y--) {
					Block block = world.getBlockAt(x, y, z);

					if (isWater(block)) {
						if (isSurface(block)) surface.add(block);
						break;
					}

					if (!block.getType().isAir()) break;
				}
			}
		}

		return surface;
	}

	/**
	 * @return the surface block a swimming player at {@code location} is lifted onto, or null if the feet are not
	 * high enough in it yet: a swimmer is lifted when only the feet are under water, like when holding jump at the
	 * surface. {@code liftHeight} is the height in the block, from 0 (bottom) to 1 (top), the feet must reach.
	 */
	private static Block findSurfaceAbove(Location location, double liftHeight) {
		Block feet = location.getBlock();
		if (!isSurface(feet)) return null;
		if (location.getY() - feet.getY() < liftHeight) return null;

		// Room to stand on it.
		Block above = feet.getRelative(BlockFace.UP);
		if (above.getType().isSolid() || above.getRelative(BlockFace.UP).getType().isSolid()) return null;
		return feet;
	}

	private static boolean isSurface(Block block) {
		return REPLACEABLE.contains(block.getType()) && !isWater(block.getRelative(BlockFace.UP));
	}

	private static boolean isWater(Block block) {
		if (REPLACEABLE.contains(block.getType())) return true;
		return block.getBlockData() instanceof Waterlogged waterlogged && waterlogged.isWaterlogged();
	}

	private void startTicker() {
		if (taskId != -1) return;

		ticks = 0;
		taskId = MagicScheduler.runRepeating(this::tick, REFRESH_INTERVAL, REFRESH_INTERVAL);
	}

	private void stopTicker() {
		if (taskId == -1) return;

		MagicScheduler.cancel(taskId);
		taskId = -1;
	}

	private void tick() {
		ticks += REFRESH_INTERVAL;
		boolean chargeUse = ticks % USE_INTERVAL == 0;

		for (Map.Entry<UUID, Walker> entry : new ArrayList<>(walkers.entrySet())) {
			Player player = Bukkit.getPlayer(entry.getKey());
			if (player == null || !player.isValid()) continue;

			Walker walker = entry.getValue();
			update(player, walker, player.isSneaking());

			if (chargeUse && walker.surface.contains(player.getLocation().getBlock().getRelative(BlockFace.DOWN)))
				addUseAndChargeCost(player);
		}
	}

	private static final class Walker {

		private final int radius;
		private final boolean diveOnSneak;
		private final double liftHeight;
		private final Set<Block> surface = new HashSet<>();

		private World world;

		private Walker(int radius, boolean diveOnSneak, double liftHeight) {
			this.radius = radius;
			this.diveOnSneak = diveOnSneak;
			this.liftHeight = liftHeight;
		}

	}

}
