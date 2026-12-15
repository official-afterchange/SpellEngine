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
	private static final Map<Block, Object> SHOWN = new HashMap<>();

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

		Object token = new Object();
		SHOWN.put(block, token);

		MagicScheduler.runLater(() -> {
			if (!SHOWN.remove(block, token)) return;

			BlockData real = block.getBlockData();
			for (UUID id : viewers) {
				Player viewer = Bukkit.getPlayer(id);
				if (viewer != null && viewer.getWorld().equals(world)) viewer.sendBlockChange(block.getLocation(), real);
			}
		}, Math.max(1, duration.get(data)));

		return null;
	}

}
