package me.afterchange.spellengine.spells.instant;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;
import me.afterchange.spellengine.util.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.util.config.ConfigData;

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
