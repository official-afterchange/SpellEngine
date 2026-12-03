package dev.spellengine.spells.targeted;

import org.bukkit.entity.Mob;
import org.bukkit.entity.LivingEntity;

import dev.spellengine.PostCastAction;
import dev.spellengine.Subspell;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;
import dev.spellengine.events.SpellTargetEvent;

public class CreatureTargetSpell extends InstantSpell {

	private final String targetSpellName;
	private Subspell targetSpell;

	public CreatureTargetSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		targetSpellName = getConfigString("spell", "");
	}

	@Override
	public void initialize() {
		super.initialize();

		targetSpell = initSubspell(targetSpellName,
				"CreatureTargetSpell '" + internalName + "' has an invalid spell defined!");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Mob mob)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		LivingEntity target = mob.getTarget();
		if (target == null || !target.isValid()) return noTarget(data);

		SpellTargetEvent targetEvent = new SpellTargetEvent(this, data, target);
		if (!targetEvent.callEvent()) return noTarget(targetEvent);
		data = targetEvent.getSpellData();

		if (targetSpell != null) targetSpell.subcast(data);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
