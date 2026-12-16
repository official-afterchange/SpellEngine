package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.FluidCollisionMode;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.RayTraceResult;
import org.bukkit.event.player.PlayerMoveEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.item.ItemUtil;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Lights up the player's path with a fake block (a light block by default), sent to the clients only: nothing is
 * written in the world.
 * <p>
 * {@code visible-to: everyone} also sends it to the players within {@code view-distance}, and
 * {@code follow: look} puts it where the player looks instead of at their position. Both are kept up to date
 * every {@code update-interval} ticks (players coming into range, the player turning their head).
 */
public class LightwalkSpell extends BuffSpell {

	private final Map<UUID, LightWalkData> players;

	private final Set<Material> allowedTypes;

	private final ConfigData<Double> yOffset;
	private final ConfigData<BlockData> blockType;

	private final ConfigData<String> visibleTo;
	private final ConfigData<String> follow;
	private final ConfigData<Double> viewDistance;
	private final ConfigData<Double> maxDistance;

	private final int updateInterval;

	private int taskId = -1;

	public LightwalkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		yOffset = getConfigDataDouble("y-offset", 0);
		blockType = getConfigDataBlockData("block-type", Material.LIGHT.createBlockData());

		visibleTo = getConfigDataString("visible-to", "caster");
		follow = getConfigDataString("follow", "feet");
		viewDistance = getConfigDataDouble("view-distance", 48);
		maxDistance = getConfigDataDouble("max-distance", 20);
		updateInterval = Math.max(1, getConfigInt("update-interval", 5));

		players = new HashMap<>();

		allowedTypes = new HashSet<>();

		List<String> blockList = getConfigStringList("allowed-types", Collections.singletonList("air"));
		if (blockList == null) return;
		for (String str : blockList) {
			Material material = ItemUtil.getMaterial(str);
			if (material == null)
				MagicLog.error("LightwalkSpell " + internalName + " has an invalid block defined: " + str);
			else allowedTypes.add(material);
		}
	}

	@Override
	public boolean castBuff(SpellData data) {
		if (!(data.target() instanceof Player target)) return false;

		boolean everyone = visibleTo.get(data).equalsIgnoreCase("everyone");
		boolean look = follow.get(data).equalsIgnoreCase("look");

		LightWalkData walkData = new LightWalkData(
			blockType.get(data),
			yOffset.get(data) + 0.5,
			everyone,
			look,
			Math.max(0, viewDistance.get(data)),
			Math.max(1, maxDistance.get(data))
		);
		players.put(target.getUniqueId(), walkData);

		update(target, walkData, target.getLocation(), false);

		if ((everyone || look) && taskId == -1)
			taskId = MagicScheduler.runRepeating(this::tick, updateInterval, updateInterval);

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
		return players.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		LightWalkData data = players.remove(entity.getUniqueId());
		if (data != null) data.clear();

		if (players.isEmpty()) stopTask();
	}

	@Override
	protected void turnOff() {
		super.turnOff();
		stopTask();
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return players.keySet();
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerMove(PlayerMoveEvent event) {
		if (players.isEmpty() || !event.hasChangedBlock()) return;

		Player player = event.getPlayer();

		LightWalkData data = players.get(player.getUniqueId());
		if (data == null) return;

		if (isExpired(player)) {
			turnOff(player);
			return;
		}

		update(player, data, event.getTo(), true);
	}

	private void tick() {
		for (UUID id : new ArrayList<>(players.keySet())) {
			LightWalkData data = players.get(id);
			if (data == null || !(data.everyone || data.look)) continue;

			Player player = Bukkit.getPlayer(id);
			if (player == null) continue;

			if (isExpired(player)) {
				turnOff(player);
				continue;
			}

			update(player, data, player.getLocation(), false);
		}
	}

	private void stopTask() {
		if (taskId == -1) return;
		MagicScheduler.cancel(taskId);
		taskId = -1;
	}

	private void update(Player player, LightWalkData data, Location location, boolean moved) {
		Block block = data.look ? lookedAt(player, data.maxDistance) : location.clone().add(0, data.yOffset, 0).getBlock();
		if (block != null && !allowedTypes.contains(block.getType())) block = null;

		if (!Objects.equals(block, data.current)) {
			data.clear();
			data.current = block;
			if (block != null && moved) addUseAndChargeCost(player);
		}

		if (block == null) return;

		Set<Player> viewers = new HashSet<>();
		viewers.add(player);
		if (data.everyone) {
			Location center = block.getLocation();
			double distanceSq = data.viewDistance * data.viewDistance;
			for (Player other : block.getWorld().getPlayers())
				if (other.getLocation().distanceSquared(center) <= distanceSq) viewers.add(other);
		}

		Location loc = block.getLocation();
		for (Iterator<UUID> it = data.viewers.iterator(); it.hasNext(); ) {
			Player viewer = Bukkit.getPlayer(it.next());
			if (viewer != null && viewers.contains(viewer)) continue;

			it.remove();
			if (viewer != null && viewer.getWorld().equals(block.getWorld())) viewer.sendBlockChange(loc, block.getBlockData());
		}

		for (Player viewer : viewers)
			if (data.viewers.add(viewer.getUniqueId())) viewer.sendBlockChange(loc, data.blockType);
	}

	private static Block lookedAt(Player player, double maxDistance) {
		Location eyes = player.getEyeLocation();
		RayTraceResult result = player.getWorld().rayTraceBlocks(eyes, eyes.getDirection(), maxDistance, FluidCollisionMode.NEVER, true);
		if (result == null || result.getHitBlock() == null || result.getHitBlockFace() == null) return null;

		return result.getHitBlock().getRelative(result.getHitBlockFace());
	}

	public Set<Material> getAllowedTypes() {
		return allowedTypes;
	}

	private static final class LightWalkData {

		private final BlockData blockType;
		private final double yOffset;
		private final boolean everyone;
		private final boolean look;
		private final double viewDistance;
		private final double maxDistance;

		private final Set<UUID> viewers = new HashSet<>();

		private Block current;

		private LightWalkData(BlockData blockType, double yOffset, boolean everyone, boolean look, double viewDistance, double maxDistance) {
			this.blockType = blockType;
			this.yOffset = yOffset;
			this.everyone = everyone;
			this.look = look;
			this.viewDistance = viewDistance;
			this.maxDistance = maxDistance;
		}

		/**
		 * Sends the real block back to everyone who was shown the fake one.
		 */
		private void clear() {
			if (current != null) {
				Location loc = current.getLocation();
				BlockData real = current.getBlockData();
				for (UUID id : viewers) {
					Player viewer = Bukkit.getPlayer(id);
					if (viewer != null && viewer.getWorld().equals(current.getWorld())) viewer.sendBlockChange(loc, real);
				}
			}

			viewers.clear();
			current = null;
		}

	}

}
