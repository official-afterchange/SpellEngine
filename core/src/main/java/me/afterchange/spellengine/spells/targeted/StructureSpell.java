package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BlockVector;
import org.bukkit.block.BlockState;
import org.bukkit.structure.Palette;
import org.jetbrains.annotations.VisibleForTesting;
import org.bukkit.NamespacedKey;
import org.bukkit.structure.Structure;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class StructureSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<String> structureKey;
	private final ConfigData<StructureRotation> rotation;
	private final ConfigData<Mirror> mirror;
	private final ConfigData<Integer> palette;
	private final ConfigData<Float> integrity;
	private final ConfigData<Boolean> includeEntities;

	private final ConfigData<Vector> relativeOffset;

	private final ConfigData<Vector> absoluteOffset;

	private final ConfigData<Boolean> pointBlank;
	private final ConfigData<Boolean> checkPlugins;

	public StructureSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		structureKey = getConfigDataString("structure-key", "");

		rotation = getConfigDataEnum("rotation", StructureRotation.class, StructureRotation.NONE);
		mirror = getConfigDataEnum("mirror", Mirror.class, Mirror.NONE);
		palette = getConfigDataInt("palette", 0);
		integrity = getConfigDataFloat("integrity", 1);
		includeEntities = getConfigDataBoolean("include-entities", true);

		relativeOffset = getConfigDataVector("relative-offset", new Vector());
		absoluteOffset = getConfigDataVector("absolute-offset", new Vector());

		pointBlank = getConfigDataBoolean("point-blank", false);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (pointBlank.get(data)) {
			SpellTargetLocationEvent targetEvent = new SpellTargetLocationEvent(this, data, data.caster().getLocation());
			if (!targetEvent.callEvent()) return noTarget(targetEvent);
			data = targetEvent.getSpellData();
		} else {
			TargetInfo<Location> info = getTargetedBlockLocation(data);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();
		}

		return castAtLocation(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		String keyString = structureKey.get(data);
		NamespacedKey key = null;
		try {
			key = NamespacedKey.fromString(keyString);
		} catch (IllegalArgumentException ignored) {
			// Reported below.
		}
		if (key == null) {
			MagicLog.error("StructureSpell '" + internalName + "' has an invalid 'structure' key: '" + keyString + "'.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Structure structure = Bukkit.getStructureManager().loadStructure(key);
		if (structure == null) {
			MagicLog.error("StructureSpell '" + internalName + "' could not find structure '" + key + "'.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Location target = data.location();

		Vector relativeOffset = this.relativeOffset.get(data);
		LocationUtil.applyRelativeOffset(target, relativeOffset);
		data = data.location(target);

		Vector absoluteOffset = this.absoluteOffset.get(data);
		target.add(absoluteOffset);
		data = data.location(target);

		StructureRotation rotation = this.rotation.get(data);
		Mirror mirror = this.mirror.get(data);
		int palette = this.palette.get(data);
		if (checkPlugins.get(data) && data.caster() instanceof Player player && !canPlace(player, structure, target, rotation, mirror, palette))
			return noTarget(data);

		structure.place(data.location(), includeEntities.get(data), rotation, mirror, palette, integrity.get(data), random);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	/**
	 * Whether the player may place every block of the structure that is not there already: one refused block refuses the
	 * whole structure.
	 */
	private static boolean canPlace(Player player, Structure structure, Location origin, StructureRotation rotation, Mirror mirror, int palette) {
		if (structure.getPaletteCount() == 0) return true;

		// The palettes have the same positions, only other blocks: any of them does for a random one (-1).
		Palette blocks = structure.getPalettes().get(Math.clamp(palette, 0, structure.getPaletteCount() - 1));
		for (BlockState state : blocks.getBlocks()) {
			BlockVector offset = transform(state.getX(), state.getY(), state.getZ(), rotation, mirror);
			Block block = origin.getWorld().getBlockAt(origin.getBlockX() + offset.getBlockX(), origin.getBlockY() + offset.getBlockY(), origin.getBlockZ() + offset.getBlockZ());

			if (block.getType().isAir() && state.getType().isAir()) continue;
			if (!BlockUtils.canPlace(player, block, state.getBlockData())) return false;
		}

		return true;
	}

	/**
	 * Where Minecraft places a block of a structure, from its corner: mirrored first, then rotated around the corner.
	 */
	@VisibleForTesting
	static BlockVector transform(int x, int y, int z, StructureRotation rotation, Mirror mirror) {
		if (mirror == Mirror.LEFT_RIGHT) z = -z;
		else if (mirror == Mirror.FRONT_BACK) x = -x;

		return switch (rotation) {
			case NONE -> new BlockVector(x, y, z);
			case CLOCKWISE_90 -> new BlockVector(-z, y, x);
			case CLOCKWISE_180 -> new BlockVector(-x, y, -z);
			case COUNTERCLOCKWISE_90 -> new BlockVector(z, y, -x);
		};
	}

}
