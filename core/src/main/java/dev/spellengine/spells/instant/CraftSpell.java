package dev.spellengine.spells.instant;

import org.bukkit.entity.Player;
import org.bukkit.inventory.MenuType;

import dev.spellengine.PostCastAction;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;

public class CraftSpell extends InstantSpell {

	public CraftSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		MenuType.CRAFTING.create(caster).open();
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
