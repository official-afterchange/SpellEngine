package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;

public interface TargetedEntitySpell {

	CastResult castAtEntity(SpellData data);

}
