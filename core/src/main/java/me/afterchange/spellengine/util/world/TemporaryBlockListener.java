package me.afterchange.spellengine.util.world;

import java.util.List;
import java.util.Iterator;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.Listener;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

import com.destroystokyo.paper.event.block.BlockDestroyEvent;

import me.afterchange.spellengine.events.SpellEngineBlockPlaceEvent;

/**
 * Guards the blocks a spell placed for a while: they drop nothing, pistons do not move them away from the spell, and
 * the spell forgets the ones that are gone, so that it never removes a block a player placed there since then.
 */
public abstract class TemporaryBlockListener implements Listener {

	/**
	 * @return whether the spell placed this block, which is still there
	 */
	protected abstract boolean isTemporary(Block block);

	/**
	 * Stops tracking a block, tracked or not: it is no longer the one the spell placed.
	 */
	protected abstract void forget(Block block);

	/**
	 * @return whether this block is there for a while only: otherwise it drops, and pistons move it, like any other
	 */
	protected boolean isGuarded(Block block) {
		return true;
	}

	/**
	 * @return whether this guarded block drops nothing
	 */
	protected boolean preventsDrops(Block block) {
		return true;
	}

	/**
	 * @return whether explosions leave this temporary block alone
	 */
	protected boolean isUnbreakable(Block block) {
		return false;
	}

	private boolean shouldGuard(Block block) {
		return isTemporary(block) && isGuarded(block);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryBreak(BlockBreakEvent event) {
		if (!shouldGuard(event.getBlock()) || !preventsDrops(event.getBlock())) return;
		event.setDropItems(false);
		event.setExpToDrop(0);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTemporaryBroken(BlockBreakEvent event) {
		forget(event.getBlock());
	}

	// Without the block that supported it, for example.
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryDestroy(BlockDestroyEvent event) {
		if (shouldGuard(event.getBlock()) && preventsDrops(event.getBlock())) event.setWillDrop(false);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onTemporaryDestroyed(BlockDestroyEvent event) {
		forget(event.getBlock());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlaceOverTemporary(BlockPlaceEvent event) {
		// The spells only ask the protection plugins with this one.
		if (event instanceof SpellEngineBlockPlaceEvent) return;

		if (event instanceof BlockMultiPlaceEvent multiPlace) {
			for (BlockState state : multiPlace.getReplacedBlockStates()) forget(state.getBlock());
			return;
		}
		forget(event.getBlockPlaced());
	}

	// A liquid washes carpets, torches... away, with their drops.
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryFlood(BlockFromToEvent event) {
		Block block = event.getToBlock();
		if (!block.isLiquid() && shouldGuard(block)) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryPush(BlockPistonExtendEvent event) {
		cancelMove(event, event.getBlocks());
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryPull(BlockPistonRetractEvent event) {
		cancelMove(event, event.getBlocks());
	}

	private void cancelMove(Cancellable event, List<Block> blocks) {
		for (Block block : blocks) {
			if (!shouldGuard(block)) continue;
			event.setCancelled(true);
			return;
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryExplode(EntityExplodeEvent event) {
		explode(event.blockList());
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onTemporaryExplode(BlockExplodeEvent event) {
		explode(event.blockList());
	}

	private void explode(List<Block> blocks) {
		Iterator<Block> iterator = blocks.iterator();
		while (iterator.hasNext()) {
			Block block = iterator.next();
			if (!isTemporary(block)) continue;

			if (isUnbreakable(block)) {
				iterator.remove();
				continue;
			}

			// Left to the explosion, it would drop.
			if (isGuarded(block) && preventsDrops(block)) {
				iterator.remove();
				block.setType(Material.AIR);
			}
			forget(block);
		}
	}

}
