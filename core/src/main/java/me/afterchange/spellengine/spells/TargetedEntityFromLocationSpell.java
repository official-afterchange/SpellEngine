package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;

public interface TargetedEntityFromLocationSpell {

	CastResult castAtEntityFromLocation(SpellData data);

}
