package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.item.ItemUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class LifewalkSpell extends BuffSpell {
	
	private final Set<UUID> entities;

	private final Map<Material, Integer> blocks;

	private Grower grower;

	private int tickInterval;

	private final boolean checkPlugins;
	
	public LifewalkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		tickInterval = getConfigInt("tick-interval", 15);

		checkPlugins = getConfigBoolean("check-plugins", true);

		blocks = new HashMap<>();

		entities = new HashSet<>();

		List<String> blockList = getConfigStringList("blocks", null);
		if (blockList != null) {
			for (String str : blockList) {
				String[] string = str.split(" ");
				Material material;
				int chance = 0;
				if (string.length < 2) MagicLog.error("LifewalkSpell " + internalName + " has an invalid block defined");

				material = ItemUtil.getMaterial(string[0]);
				if (material == null) MagicLog.error("LifewalkSpell " + internalName + " has an invalid block defined: " + string[0]);
				if (string.length >= 2 && string[1] == null) MagicLog.error("LifewalkSpell " + internalName + " has an invalid chance defined for block: " + string[0]);
				else if (string.length >= 2) chance = Integer.parseInt(string[1]);

				if (material != null && chance > 0) blocks.put(material, chance);
			}
		} else {
			blocks.put(Material.TALL_GRASS, 25);
			blocks.put(Material.FERN, 20);
			blocks.put(Material.POPPY, 15);
			blocks.put(Material.DANDELION, 10);
			blocks.put(Material.OAK_SAPLING, 5);
		}

	}

	@Override
	public boolean castBuff(SpellData data) {
		entities.add(data.target().getUniqueId());
		if (grower == null) grower = new Grower();
		return true;
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return entities.contains(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		entities.remove(entity.getUniqueId());
		if (!entities.isEmpty()) return;

		if (grower == null) return;
		grower.stop();
		grower = null;
	}
	
	@Override
	protected void turnOff() {
		super.turnOff();

		if (grower == null) return;
		grower.stop();
		grower = null;
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return entities;
	}

	public Set<UUID> getEntities() {
		return entities;
	}

	public Map<Material, Integer> getBlocks() {
		return blocks;
	}

	public int getTickInterval() {
		return tickInterval;
	}

	public void setTickInterval(int tickInterval) {
		this.tickInterval = tickInterval;
	}

	private boolean canPlace(LivingEntity entity, Block block, Material material) {
		return !checkPlugins || BlockUtils.canPlace(entity, block, material.createBlockData());
	}

	private class Grower implements Runnable {
		
		private final int taskId;

		private Grower() {
			taskId = MagicScheduler.runRepeating(this, tickInterval, tickInterval);
		}
		
		public void stop() {
			MagicScheduler.cancel(taskId);
		}
		
		@Override
		public void run() {
			// A copy: ending the buff (expired, out of uses or cost) removes the entity from the set.
			for (UUID id : new ArrayList<>(entities)) {
				Entity entity = Bukkit.getEntity(id);
				if (entity == null) continue;
				if (!entity.isValid()) continue;
				if (!(entity instanceof LivingEntity livingEntity)) continue;
				if (isExpired(livingEntity)) {
					turnOff(livingEntity);
					continue;
				}

				Block feet = livingEntity.getLocation().getBlock();
				Block ground = feet.getRelative(BlockFace.DOWN);

				if (!feet.getType().isAir()) continue;
				if (ground.getType() != Material.DIRT && ground.getType() != Material.GRASS_BLOCK) continue;
				if (ground.getType() == Material.DIRT) {
					if (!canPlace(livingEntity, ground, Material.GRASS_BLOCK)) continue;
					ground.setType(Material.GRASS_BLOCK);
				}

				int rand = random.nextInt(100);

				for (Material m : blocks.keySet()) {
					int chance = blocks.get(m);

					if (rand > chance) continue;

					if (!canPlace(livingEntity, feet, m)) continue;

					feet.setType(m);
					addUseAndChargeCost(livingEntity);

					rand = random.nextInt(100);
				}
			}
		}
	}

}
