package dev.spellengine.spells;

import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;

public interface TargetedEntitySpell {

	CastResult castAtEntity(SpellData data);

}
