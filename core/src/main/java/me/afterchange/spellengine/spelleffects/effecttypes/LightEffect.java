package me.afterchange.spellengine.spelleffects.effecttypes;

import java.util.*;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * Lights up the block at the location for a few ticks with a fake light block, sent to the players within
 * {@code view-distance}: nothing is placed in the world. Played on a projectile's {@code special} position at every
 * tick, it lights up the projectile's path.
 */
@Name("light")
public class LightEffect extends SpellEffect {

	/** The newest light shown on each block: an older one does not take it away when it ends. */
	private static final Map<Block, Shown> SHOWN = new HashMap<>();

	/**
	 * A light shown to some players. Compared by identity: a newer light on the same block is another one.
	 */
	private static final class Shown {

		private final Block block;
		private final World world;
		private final List<UUID> viewers;

		private Shown(Block block, World world, List<UUID> viewers) {
			this.block = block;
			this.world = world;
			this.viewers = viewers;
		}

		/**
		 * Shows the viewers the real block again.
		 */
		private void hide() {
			BlockData real = block.getBlockData();
			for (UUID id : viewers) {
				Player viewer = Bukkit.getPlayer(id);
				if (viewer != null && viewer.getWorld().equals(world)) viewer.sendBlockChange(block.getLocation(), real);
			}
		}

	}

	private ConfigData<Integer> level;
	private ConfigData<Integer> duration;
	private ConfigData<Double> viewDistance;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		level = ConfigDataUtil.getInteger(config, "level", 15);
		duration = ConfigDataUtil.getInteger(config, "duration", 10);
		viewDistance = ConfigDataUtil.getDouble(config, "view-distance", 48);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		World world = location.getWorld();
		if (world == null) return null;

		Block block = location.getBlock();
		if (!block.getType().isAir()) return null;

		int level = Math.clamp(this.level.get(data), 0, 15);
		BlockData light = Material.LIGHT.createBlockData(d -> ((Levelled) d).setLevel(level));

		double distance = viewDistance.get(data);
		double distanceSq = distance * distance;
		Location center = block.getLocation().clone().add(0.5, 0.5, 0.5);

		List<UUID> viewers = new ArrayList<>();
		for (Player player : world.getPlayers()) {
			if (player.getLocation().distanceSquared(center) > distanceSq) continue;
			player.sendBlockChange(block.getLocation(), light);
			viewers.add(player.getUniqueId());
		}
		if (viewers.isEmpty()) return null;

		Shown shown = new Shown(block, world, viewers);
		SHOWN.put(block, shown);

		MagicScheduler.runLater(() -> {
			if (SHOWN.remove(block, shown)) shown.hide();
		}, Math.max(1, duration.get(data)));

		return null;
	}

	@Override
	public void turnOff() {
		// The tasks that would hide them are cancelled by the unload: hidden now, or the light would stay.
		for (Shown shown : SHOWN.values()) shown.hide();
		SHOWN.clear();
	}

}
