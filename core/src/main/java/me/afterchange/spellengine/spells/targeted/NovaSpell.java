package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.util.Vector;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.LocationUtil;

public class NovaSpell extends TargetedSpell implements TargetedLocationSpell, TargetedEntitySpell {

	private final ConfigData<BlockData> blockData;

	private final ConfigData<Vector> relativeOffset;

	private final ConfigData<Integer> radius;
	private final ConfigData<Integer> startRadius;
	private final ConfigData<Integer> heightPerTick;
	private final ConfigData<Integer> expandInterval;
	private final ConfigData<Integer> expandingRadiusChange;

	private final ConfigData<Double> visibleRange;

	private final ConfigData<Boolean> fakeBlocks;
	private final ConfigData<Boolean> pointBlank;
	private final ConfigData<Boolean> circleShape;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> removePreviousBlocks;

	private Subspell spellOnEnd;
	private Subspell locationSpell;
	private Subspell spellOnWaveRemove;

	private final String spellOnEndName;
	private final String locationSpellName;
	private final String spellOnWaveRemoveName;

	// The novas in progress, ended when the spell is turned off: a reload would otherwise leave their blocks.
	private final Set<NovaTracker> trackers = new HashSet<>();

	public NovaSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		blockData = getConfigDataBlockData("type", Bukkit.createBlockData(Material.WATER));

		relativeOffset = getConfigDataVector("relative-offset", new Vector());

		locationSpellName = getConfigString("spell", "");
		spellOnEndName = getConfigString("spell-on-end", "");
		spellOnWaveRemoveName = getConfigString("spell-on-wave-remove", "");

		radius = getConfigDataInt("radius", 3);
		startRadius = getConfigDataInt("start-radius", 0);
		heightPerTick = getConfigDataInt("height-per-tick", 0);
		expandInterval = getConfigDataInt("expand-interval", 5);
		expandingRadiusChange = getConfigDataInt("expanding-radius-change", 1);

		visibleRange = getConfigDataDouble("visible-range", 20);

		fakeBlocks = getConfigDataBoolean("fake-blocks", true);
		pointBlank = getConfigDataBoolean("point-blank", true);
		circleShape = getConfigDataBoolean("circle-shape", false);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		removePreviousBlocks = getConfigDataBoolean("remove-previous-blocks", true);

	}

	@Override
	public void initialize() {
		super.initialize();

		String error = "NovaSpell " + internalName + " has an invalid '%s' defined!";
		locationSpell = initSubspell(locationSpellName,
				error.formatted("spell"),
				true);
		spellOnWaveRemove = initSubspell(spellOnWaveRemoveName,
				error.formatted("spell-on-wave-remove"),
				true);
		spellOnEnd = initSubspell(spellOnEndName,
				error.formatted("spell-on-end"),
				true);
	}

	@Override
	protected void turnOff() {
		for (NovaTracker tracker : new ArrayList<>(trackers)) tracker.stop(false);
		trackers.clear();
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
		if (circleShape.get(data)) new NovaTrackerCircle(data);
		else new NovaTrackerSquare(data);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		data = data.location(data.target().getLocation());

		if (circleShape.get(data)) new NovaTrackerCircle(data);
		else new NovaTrackerSquare(data);

		playSpellEffects(data.caster(), data.target(), data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private abstract class NovaTracker implements Runnable {

		protected final SpellData data;

		protected final Location center;

		// The blocks of the nova, with what they were before, to put back when they are real blocks.
		protected final Map<Block, BlockData> blocks;
		protected final Set<Player> nearby;

		protected final boolean fakeBlocks;
		protected final boolean checkPlugins;
		protected final boolean removePreviousBlocks;

		protected final int taskId;
		protected final int radius;
		protected final int startRadius;
		protected final int heightPerTick;
		protected final int expandingRadiusChange;

		protected final double visibleRange;

		protected final BlockData blockData;

		protected int currentRadius;
		protected int count;

		public NovaTracker(SpellData data) {
			center = data.location();

			Vector relativeOffset = NovaSpell.this.relativeOffset.get(data);
			center.add(0, relativeOffset.getY(), 0);
			LocationUtil.applyRelativeOffset(center, relativeOffset.setY(0));

			data = data.location(center);

			fakeBlocks = NovaSpell.this.fakeBlocks.get(data);
			checkPlugins = !fakeBlocks && NovaSpell.this.checkPlugins.get(data);
			removePreviousBlocks = NovaSpell.this.removePreviousBlocks.get(data);

			radius = NovaSpell.this.radius.get(data);
			startRadius = NovaSpell.this.startRadius.get(data);
			heightPerTick = NovaSpell.this.heightPerTick.get(data);
			expandingRadiusChange = NovaSpell.this.expandingRadiusChange.get(data);

			visibleRange = NovaSpell.this.visibleRange.get(data);

			blockData = NovaSpell.this.blockData.get(data);

			blocks = new HashMap<>();
			nearby = new HashSet<>();

			this.data = data.noTarget();
			taskId = MagicScheduler.runRepeating(this, 0, expandInterval.get(data));
			trackers.add(this);
		}

		protected boolean step() {
			currentRadius = (startRadius + count) * expandingRadiusChange;
			count++;

			if (removePreviousBlocks) removeBlocks(spellOnWaveRemove);

			// A radius that does not grow would never reach the end.
			if (currentRadius > radius + 1 || expandingRadiusChange <= 0 && count > 1) {
				stop();
				return true;
			}

			if (currentRadius <= radius) {
				nearby.addAll(center.getNearbyPlayers(visibleRange));
				return false;
			}

			return true;
		}

		protected void removeBlocks(Subspell spell) {
			Map<Location, BlockData> update = new HashMap<>();
			for (Map.Entry<Block, BlockData> entry : blocks.entrySet()) {
				Block block = entry.getKey();
				if (fakeBlocks) update.put(block.getLocation(), block.getBlockData());
				// A real block of the nova gets back what was there, unless something else replaced it meanwhile.
				else if (block.getBlockData().equals(blockData)) update.put(block.getLocation(), entry.getValue());

				if (spell != null) {
					SpellData subData = data.location(block.getLocation().add(0.5, 0, 0.5));
					spell.subcast(subData);
				}
			}
			updateBlocks(update);

			blocks.clear();
			nearby.clear();
		}

		protected void checkBlock(Block block, Map<Location, BlockData> update) {
			if (block.isPassable()) {
				Block under = block.getRelative(BlockFace.DOWN);
				if (under.isPassable()) block = under;
			} else {
				Block upper = block.getRelative(BlockFace.UP);
				if (upper.isPassable()) block = upper;
			}
			if (!block.isPassable() || blocks.containsKey(block)) return;
			if (checkPlugins && !BlockUtils.canPlace(data.caster(), block, blockData)) return;

			update.put(block.getLocation(), blockData);
			blocks.put(block, block.getBlockData());

			if (locationSpell != null) {
				SpellData subData = data.location(block.getLocation().add(0.5, 0, 0.5));
				locationSpell.subcast(subData);
			}
		}

		protected void updateBlocks(Map<Location, BlockData> update) {
			if (fakeBlocks) {
				nearby.forEach(p -> p.sendMultiBlockChange(update));
				return;
			}
			update.forEach((location, data) -> location.getBlock().setBlockData(data, false));
		}

		protected void stop() {
			stop(true);
		}

		/**
		 * @param castEndSpell whether to cast spell-on-end on the blocks, which a spell being turned off does not
		 */
		protected void stop(boolean castEndSpell) {
			if (!trackers.remove(this)) return;

			removeBlocks(castEndSpell ? spellOnEnd : null);
			MagicScheduler.cancel(taskId);
		}

	}

	private class NovaTrackerSquare extends NovaTracker {

		public NovaTrackerSquare(SpellData data) {
			super(data);
		}

		@Override
		public void run() {
			if (step()) return;

			int bx = center.getBlockX();
			int y = center.getBlockY() + count * heightPerTick;
			int bz = center.getBlockZ();

			Map<Location, BlockData> update = new HashMap<>();
			for (int x = bx - currentRadius; x <= bx + currentRadius; x++) {
				for (int z = bz - currentRadius; z <= bz + currentRadius; z++) {
					if (Math.abs(x - bx) != currentRadius && Math.abs(z - bz) != currentRadius) continue;
					checkBlock(center.getWorld().getBlockAt(x, y, z), update);
				}
			}
			updateBlocks(update);
		}

	}

	private class NovaTrackerCircle extends NovaTracker {

		public NovaTrackerCircle(SpellData data) {
			super(data);
		}

		@Override
		public void run() {
			if (step()) return;

			double cx = center.getBlockX() + 0.5;
			int y = center.getBlockY() + count * heightPerTick;
			double cz = center.getBlockZ() + 0.5;

			Map<Location, BlockData> update = new HashMap<>();

			if (startRadius == 0 && currentRadius == 0) {
				checkBlock(center.getWorld().getBlockAt(Location.locToBlock(cx), y, Location.locToBlock(cz)), update);
				updateBlocks(update);
				return;
			}

			int amount = currentRadius * 64;
			double inc = 2 * Math.PI / amount;
			for (int i = 0; i < amount; i++) {
				double angle = i * inc;
				int x = Location.locToBlock(cx + currentRadius * Math.cos(angle));
				int z = Location.locToBlock(cz + currentRadius * Math.sin(angle));

				checkBlock(center.getWorld().getBlockAt(x, y, z), update);
			}
			updateBlocks(update);
		}

	}

}
