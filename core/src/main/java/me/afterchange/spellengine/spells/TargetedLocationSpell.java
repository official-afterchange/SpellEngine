package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;

public interface TargetedLocationSpell {

	CastResult castAtLocation(SpellData data);

}
