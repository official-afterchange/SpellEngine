package dev.spellengine.spells.instant;

import org.bukkit.entity.Player;

import dev.spellengine.PostCastAction;
import dev.spellengine.SpellEngine;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;
import dev.spellengine.mana.ManaChangeReason;
import dev.spellengine.util.config.ConfigData;

public class ManaSpell extends InstantSpell {

	private final ConfigData<Integer> mana;

	private final ConfigData<Boolean> powerAffectsMana;

	public ManaSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		mana = getConfigDataInt("mana", 25);
		powerAffectsMana = getConfigDataBoolean("power-affects-mana", true);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int mana = this.mana.get(data);
		if (powerAffectsMana.get(data)) mana = Math.round(mana * data.power());

		boolean added = SpellEngine.getManaHandler().addMana(caster, mana, ManaChangeReason.OTHER);
		if (!added) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
