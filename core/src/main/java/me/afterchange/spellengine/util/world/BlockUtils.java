package me.afterchange.spellengine.util.world;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.AnaloguePowerable;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.handlers.DebugHandler;

public class BlockUtils {

	/**
	 * Level event 2001: block break particles with the break sound. Paper 26.3 renamed it DESTROY_BLOCK_WITH_SOUND
	 * and gave the name DESTROY_BLOCK to event 2014, which has no sound; STEP_SOUND, the same on both, is to be removed.
	 */
	private static final Effect DESTROY_BLOCK_WITH_SOUND = getDestroyBlockWithSound();

	private static Effect getDestroyBlockWithSound() {
		try {
			return Effect.valueOf("DESTROY_BLOCK_WITH_SOUND");
		} catch (IllegalArgumentException e) {
			return Effect.DESTROY_BLOCK;
		}
	}

	/**
	 * Shows the particles and plays the sound of {@code block} breaking, without breaking it.
	 */
	public static void playBreakEffect(Block block) {
		block.getWorld().playEffect(block.getLocation(), DESTROY_BLOCK_WITH_SOUND, block.getBlockData());
	}

	public static List<Block> getNearbyBlocks(Location location, int radius, int height) {
		List<Block> blocks = new ArrayList<>();
		for (int x = location.getBlockX() - radius; x <= location.getBlockX() + radius; x++) {
			for (int y = location.getBlockY() - height; y <= location.getBlockY() + height; y++) {
				for (int z = location.getBlockZ() - radius; z <= location.getBlockZ() + radius; z++) {
					blocks.add(location.getWorld().getBlockAt(x, y, z));
				}
			}
		}
		return blocks;
	}

	public static Block getTargetBlock(Spell spell, LivingEntity entity, int range) {
		try {
			if (spell != null) return entity.getTargetBlock(spell.getLosTransparentBlocks(), range);
			return entity.getTargetBlock(SpellEngine.getSettings().getTransparentBlocks(), range);
		} catch (IllegalStateException e) {
			DebugHandler.debugIllegalState(e);
			return null;
		}
	}

	public static List<Block> getLastTwoTargetBlock(Spell spell, LivingEntity entity, int range) {
		try {
			return entity.getLastTwoTargetBlocks(spell.getLosTransparentBlocks(), range);
		} catch (IllegalStateException e) {
			DebugHandler.debugIllegalState(e);
			return null;
		}
	}

	public static void setTypeAndData(Block block, Material material, BlockData data, boolean physics) {
		block.setType(material);
		block.setBlockData(data, physics);
	}

	public static void setBlockFromFallingBlock(Block block, FallingBlock fallingBlock, boolean physics) {
		BlockData blockData = fallingBlock.getBlockData();
		block.setType(blockData.getMaterial());
		block.setBlockData(blockData, physics);
	}

	public static boolean isChest(Block block) {
		return switch (block.getType()) {
			case CHEST, TRAPPED_CHEST -> true;
			default -> false;
		};
	}

	public static boolean isPathable(Material mat) {
		return switch (mat) {
			case LIGHT, SNOW -> true;
			default -> mat.isBlock() && !mat.isCollidable();
		};
	}

	public static boolean isSafeToStand(Location location) {
		if (!location.getBlock().isPassable()) return false;
		if (!location.add(0, 1, 0).getBlock().isPassable()) return false;
		return !location.subtract(0, 2, 0).getBlock().isPassable() || !location.subtract(0, 1, 0).getBlock().isPassable();
	}

	public static void activatePowerable(Block block) {
		if (block.getBlockData() instanceof Powerable powerable) {
			powerable.setPowered(true);
			block.setBlockData(powerable, true);
		}

		if (block.getBlockData() instanceof AnaloguePowerable powerable) {
			powerable.setPower(powerable.getMaximumPower());
			block.setBlockData(powerable, true);
		}
	}

}
