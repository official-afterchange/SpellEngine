package dev.spellengine.spells;

import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;

public interface TargetedEntityFromLocationSpell {

	CastResult castAtEntityFromLocation(SpellData data);

}
