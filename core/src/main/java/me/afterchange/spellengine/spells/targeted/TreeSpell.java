package me.afterchange.spellengine.spells.targeted;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class TreeSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<TreeType> treeType;

	private final ConfigData<Integer> speed;

	private final ConfigData<Boolean> checkPlugins;
	
	public TreeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		treeType = getConfigDataEnum("tree-type", TreeType.class, TreeType.TREE);

		speed = getConfigDataInt("animation-speed", 20);

		checkPlugins = getConfigDataBoolean("check-plugins", true);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Location> info = getTargetedBlockLocation(data, false);
		if (info.noTarget()) return noTarget(info);

		return castAtLocation(info.spellData());
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Block target = data.location().getBlock().getRelative(BlockFace.UP);
		if (!target.getType().isAir()) return noTarget(data);

		Location loc = target.getLocation();
		data = data.location(loc);

		TreeType treeType = this.treeType.get(data);

		int speed = this.speed.get(data);
		boolean checkPlugins = this.checkPlugins.get(data) && data.caster() instanceof Player;
		if (speed > 0 || checkPlugins) {
			List<BlockState> blockStates = new ArrayList<>();
			loc.getWorld().generateTree(loc, random, treeType, state -> {
				blockStates.add(state);
				return false;
			});

			if (!blockStates.isEmpty()) {
				// Half a tree is no use: one refused block refuses it all.
				if (checkPlugins) {
					for (BlockState state : blockStates)
						if (!BlockUtils.canPlace(data.caster(), state.getBlock(), state.getBlockData())) return noTarget(data);
				}

				if (speed <= 0) blockStates.forEach(state -> state.update(true));
				else new GrowAnimation(data, loc.getBlockX(), loc.getBlockZ(), blockStates, speed);

				playSpellEffects(data);
				return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
			}

			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		if (loc.getWorld().generateTree(loc, random, treeType)) {
			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		return new CastResult(PostCastAction.ALREADY_HANDLED, data);
	}

	private class GrowAnimation extends SpellAnimation {
		
		private final List<BlockState> blockStates;
		private final int blocksPerTick;
		private final SpellData data;

		private GrowAnimation(SpellData data, int centerX, int centerZ, List<BlockState> blocks, int speed) {
			super(speed < 20 ? 20 / speed : 1, true);

			this.data = data;
			this.blockStates = blocks;
			this.blocksPerTick = speed/20 + 1;
			blockStates.sort((o1, o2) -> {
				if (o1.getY() < o2.getY()) return -1;
				if (o1.getY() > o2.getY()) return 1;

				int dist1 = Math.abs(o1.getX() - centerX) + Math.abs(o1.getZ() - centerZ);
				int dist2 = Math.abs(o2.getX() - centerX) + Math.abs(o2.getZ() - centerZ);
				return Integer.compare(dist1, dist2);
			});
		}

		@Override
		protected void onTick(int tick) {
			for (int i = 0; i < blocksPerTick; i++) {
				BlockState state = blockStates.remove(0);
				state.update(true);
				playSpellEffects(EffectPosition.SPECIAL, state.getLocation(), data);
				if (blockStates.isEmpty()) {
					stop(true);
					break;
				}
			}
		}
		
	}

}
