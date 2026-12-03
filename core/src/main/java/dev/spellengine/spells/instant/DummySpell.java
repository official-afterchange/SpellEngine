package dev.spellengine.spells.instant;

import org.bukkit.command.CommandSender;

import dev.spellengine.PostCastAction;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;

public class DummySpell extends InstantSpell {

	public DummySpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		return true;
	}

}
