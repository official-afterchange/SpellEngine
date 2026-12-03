package dev.spellengine.spells.instant;

import org.bukkit.entity.Player;

import dev.spellengine.PostCastAction;
import dev.spellengine.Spell;
import dev.spellengine.SpellEngine;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;
import dev.spellengine.util.config.ConfigData;

public class VariableCastSpell extends InstantSpell {

	private final ConfigData<String> variableName;
	private String strDoesntContainSpell;

	public VariableCastSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		variableName = getConfigDataString("variable-name", null);
		strDoesntContainSpell = getConfigString("str-doesnt-contain-spell", "You do not have a valid spell in memory");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		String variableName = this.variableName.get(data);
		if (variableName == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		String value = SpellEngine.getVariableManager().getStringValue(variableName, caster);
		Spell toCast = SpellEngine.getSpellByInternalName(value);
		if (toCast == null) {
			sendMessage(strDoesntContainSpell, caster, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		toCast.hardCast(data);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public String getStrDoesntContainSpell() {
		return strDoesntContainSpell;
	}

	public void setStrDoesntContainSpell(String strDoesntContainSpell) {
		this.strDoesntContainSpell = strDoesntContainSpell;
	}

}
