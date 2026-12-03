package dev.spellengine.spells;

import org.bukkit.command.CommandSender;

import dev.spellengine.Spell;
import dev.spellengine.util.CastItem;
import dev.spellengine.util.MagicConfig;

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
