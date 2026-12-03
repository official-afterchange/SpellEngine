package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;

public interface TargetedEntityFromLocationSpell {

	CastResult castAtEntityFromLocation(SpellData data);

}
