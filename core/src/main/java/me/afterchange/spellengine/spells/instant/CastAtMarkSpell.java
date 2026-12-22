package me.afterchange.spellengine.spells.instant;

import org.bukkit.Location;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.runtime.MagicLog;

public class CastAtMarkSpell extends InstantSpell {

	private final String markSpellName;
	private final String spellToCastName;

	private String strNoMark;

	private MarkSpell markSpell;
	private Subspell spellToCast;

	private boolean initialized = false;

	public CastAtMarkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		strNoMark = getConfigString("str-no-mark", "You do not have a mark specified");
		markSpellName = getConfigString("mark-spell", "");
		spellToCastName = getConfigString("spell", "");
	}
	
	@Override
	public void initialize() {
		super.initialize();

		if (initialized) return;

		Spell spell = services.getSpellRegistry().getByInternalName(markSpellName);
		if (!(spell instanceof MarkSpell mark)) {
			MagicLog.error("CastAtMarkSpell '" + internalName + "' has an invalid mark-spell defined!");
			return;
		}
		
		markSpell = mark;

		spellToCast = initSubspell(spellToCastName, "CastAtMarkSpell '" + internalName + "' has an invalid spell defined!");

		// Without a spell to cast, the spell stays uninitialized and does nothing.
		initialized = spellToCast != null;
	}

	@Override
	public void turnOff() {
		markSpell = null;
		spellToCast = null;
		initialized = false;
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!initialized) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Location effectiveMark = markSpell.getEffectiveMark(data.caster());
		if (effectiveMark == null) {
			sendMessage(strNoMark, data.caster(), data);
			// Nothing was cast: no cooldown and no cost, like RecallSpell.
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}
		data = data.location(effectiveMark);

		spellToCast.subcast(data);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public String getStrNoMark() {
		return strNoMark;
	}

	public void setStrNoMark(String strNoMark) {
		this.strNoMark = strNoMark;
	}

	public MarkSpell getMarkSpell() {
		return markSpell;
	}

	public void setMarkSpell(MarkSpell markSpell) {
		this.markSpell = markSpell;
	}

	public Subspell getSpellToCast() {
		return spellToCast;
	}

	public void setSpellToCast(Subspell spellToCast) {
		this.spellToCast = spellToCast;
	}

}
