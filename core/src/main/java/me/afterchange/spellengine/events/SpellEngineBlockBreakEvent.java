package me.afterchange.spellengine.events;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

public class SpellEngineBlockBreakEvent extends BlockBreakEvent implements ISpellEngineCompatEvent {

	public SpellEngineBlockBreakEvent(Block theBlock, Player player) {
		super(theBlock, player);
	}

}
