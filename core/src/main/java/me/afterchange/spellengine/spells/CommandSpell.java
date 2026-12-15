package me.afterchange.spellengine.spells;

import org.bukkit.command.CommandSender;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.util.config.MagicConfig;

public abstract class CommandSpell extends Spell {

	public CommandSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public boolean canBind(CastItem item) {
		return false;
	}

	@Override
	public boolean canCastWithItem() {
		return false;
	}
	
	@Override
	public boolean canCastByCommand() {
		return true;
	}
	
	@Override
	public abstract boolean castFromConsole(CommandSender sender, String[] args);

}
