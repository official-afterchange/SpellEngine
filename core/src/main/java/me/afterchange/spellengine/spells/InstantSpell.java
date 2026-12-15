package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.MagicConfig;

public abstract class InstantSpell extends Spell {
	
	private boolean castWithItem;
	private boolean castByCommand;
	
	public InstantSpell(MagicConfig config, String spellName) {
		super(config, spellName);
		
		castWithItem = getConfigBoolean("can-cast-with-item", true);
		castByCommand = getConfigBoolean("can-cast-by-command", true);
	}
	
	@Override
	public boolean canCastWithItem() {
		return castWithItem;
	}
	
	@Override
	public boolean canCastByCommand() {
		return castByCommand;
	}
	
}
