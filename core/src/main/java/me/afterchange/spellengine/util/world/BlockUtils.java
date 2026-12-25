package me.afterchange.spellengine.util.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.papermc.paper.block.fluid.FluidData;

import org.bukkit.Effect;
import org.bukkit.Fluid;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Powerable;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.VoxelShape;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.events.SpellEngineBlockPlaceCheckEvent;
import me.afterchange.spellengine.runtime.MagicLog;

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

	/**
	 * Asks the other plugins (protections...) whether {@code entity} may place {@code data} at {@code block}. The block
	 * is put back as it was, allowed or not.
	 *
	 * @param entity who places the block; only players are checked
	 */
	public static boolean canPlace(@Nullable LivingEntity entity, @NotNull Block block, @NotNull BlockData data) {
		if (!(entity instanceof Player player)) return true;

		BlockState previous = block.getState();
		block.setBlockData(data, false);
		try {
			return new SpellEngineBlockPlaceCheckEvent(block, previous, block.getRelative(BlockFace.DOWN), player.getInventory().getItemInMainHand(), player).callEvent();
		} finally {
			previous.update(true, false);
		}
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
			return entity.getTargetBlock(SpellEngine.services().getSettings().getTransparentBlocks(), range);
		} catch (IllegalStateException e) {
			MagicLog.debugException(e);
			return null;
		}
	}

	public static List<Block> getLastTwoTargetBlock(Spell spell, LivingEntity entity, int range) {
		try {
			return entity.getLastTwoTargetBlocks(spell.getLosTransparentBlocks(), range);
		} catch (IllegalStateException e) {
			MagicLog.debugException(e);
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

	public static boolean hasCollisionsIn(@NotNull World world, @NotNull BoundingBox box, boolean ignorePassableBlocks, @NotNull FluidCollisionMode fluidCollisionMode, @NotNull Predicate<Block> predicate) {
		int minX = (int) Math.floor(box.getMinX() - 1.0E-7D) - 1;
		int minY = (int) Math.floor(box.getMinY() - 1.0E-7D) - 1;
		int minZ = (int) Math.floor(box.getMinZ() - 1.0E-7D) - 1;
		int maxX = (int) Math.floor(box.getMaxX() + 1.0E-7D) + 1;
		int maxY = (int) Math.floor(box.getMaxY() + 1.0E-7D) + 1;
		int maxZ = (int) Math.floor(box.getMaxZ() + 1.0E-7D) + 1;

		BoundingBox fluidShape = null;
		Location location = null;

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					if ((x == minX || x == maxX) && (y == minY || y == maxY) && (z == minZ || z == maxZ))
						continue;

					Block block = world.getBlockAt(x, y, z);

					Material type = block.getType();
					if (type.isAir() || !predicate.test(block)) continue;

					VoxelShape shape = block.getCollisionShape();

					Collection<BoundingBox> boxes = shape.getBoundingBoxes();
					if (!boxes.isEmpty()) {
						for (BoundingBox boundingBox : boxes) {
							boundingBox.shift(x, y, z);
							if (collides(boundingBox, box)) return true;
						}
					} else if (!ignorePassableBlocks) {
						BoundingBox boundingBox = block.getBoundingBox();
						if (collides(boundingBox, box)) return true;
					}

					if (fluidCollisionMode == FluidCollisionMode.NEVER) continue;

					FluidData data = world.getFluidData(x, y, z);
					if (data.getFluidType() == Fluid.EMPTY || !data.isSource() && fluidCollisionMode == FluidCollisionMode.SOURCE_ONLY)
						continue;

					if (location != null) location.set(x, y, z);
					else {
						location = new Location(world, x, y, z);
						fluidShape = new BoundingBox();
					}

					float height = data.computeHeight(location);
					fluidShape.resize(x, y, z, x + 1, y + height, z + 1);

					if (collides(fluidShape, box)) return true;
				}
			}
		}

		return false;
	}

	/**
	 * Whether {@code box} is in {@code shape}. A side of {@code box} can have no size (a projectile without a
	 * ground-hit-radius is a point), which {@link BoundingBox#overlaps(BoundingBox)} never finds on the limit between two
	 * blocks: like a block position, such a side belongs to the shape that starts there, not to the one that ends there.
	 */
	static boolean collides(@NotNull BoundingBox shape, @NotNull BoundingBox box) {
		return collides(shape.getMinX(), shape.getMaxX(), box.getMinX(), box.getMaxX())
			&& collides(shape.getMinY(), shape.getMaxY(), box.getMinY(), box.getMaxY())
			&& collides(shape.getMinZ(), shape.getMaxZ(), box.getMinZ(), box.getMaxZ());
	}

	private static boolean collides(double shapeMin, double shapeMax, double min, double max) {
		return min == max ? shapeMin <= min && min < shapeMax : shapeMin < max && min < shapeMax;
	}

	public static List<BoundingBox> getCollidingBoxes(@NotNull World world, @NotNull BoundingBox box, boolean ignorePassableBlocks, @NotNull FluidCollisionMode fluidCollisionMode, @NotNull Predicate<Block> predicate) {
		List<BoundingBox> collidingBoxes = new ArrayList<>();

		int minX = (int) Math.floor(box.getMinX() - 1.0E-7D) - 1;
		int minY = (int) Math.floor(box.getMinY() - 1.0E-7D) - 1;
		int minZ = (int) Math.floor(box.getMinZ() - 1.0E-7D) - 1;
		int maxX = (int) Math.floor(box.getMaxX() + 1.0E-7D) + 1;
		int maxY = (int) Math.floor(box.getMaxY() + 1.0E-7D) + 1;
		int maxZ = (int) Math.floor(box.getMaxZ() + 1.0E-7D) + 1;

		BoundingBox fluidShape = null;
		Location location = null;

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					if ((x == minX || x == maxX) && (y == minY || y == maxY) && (z == minZ || z == maxZ))
						continue;

					Block block = world.getBlockAt(x, y, z);

					Material type = block.getType();
					if (type.isAir() || !predicate.test(block)) continue;

					VoxelShape shape = block.getCollisionShape();

					Collection<BoundingBox> boxes = shape.getBoundingBoxes();
					if (!boxes.isEmpty()) {
						for (BoundingBox boundingBox : boxes) {
							boundingBox.shift(x, y, z);
							if (boundingBox.overlaps(box)) collidingBoxes.add(boundingBox);
						}
					} else if (!ignorePassableBlocks) {
						BoundingBox boundingBox = block.getBoundingBox();
						if (boundingBox.overlaps(box)) collidingBoxes.add(boundingBox);
					}

					if (fluidCollisionMode == FluidCollisionMode.NEVER) continue;

					FluidData data = world.getFluidData(x, y, z);
					if (data.getFluidType() == Fluid.EMPTY || !data.isSource() && fluidCollisionMode == FluidCollisionMode.SOURCE_ONLY)
						continue;

					if (location != null) location.set(x, y, z);
					else {
						location = new Location(world, x, y, z);
						fluidShape = new BoundingBox();
					}

					float height = data.computeHeight(location);
					fluidShape.resize(x, y, z, x + 1, y + height, z + 1);

					if (fluidShape.overlaps(box)) collidingBoxes.add(fluidShape);
				}
			}
		}

		return collidingBoxes;
	}

}
