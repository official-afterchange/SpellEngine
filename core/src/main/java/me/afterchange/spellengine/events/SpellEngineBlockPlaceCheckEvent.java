package me.afterchange.spellengine.events;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.BlockState;
import org.bukkit.inventory.ItemStack;

/**
 * Called before a spell places a block, to ask the protection plugins whether the player may build there: the block is
 * only there during the event. It does not set off the {@code blockplace} passive spells.
 */
public class SpellEngineBlockPlaceCheckEvent extends SpellEngineBlockPlaceEvent {

	public SpellEngineBlockPlaceCheckEvent(Block placedBlock, BlockState replacedBlockState, Block placedAgainst, ItemStack itemInHand, Player player) {
		super(placedBlock, replacedBlockState, placedAgainst, itemInHand, player, true);
	}

}
