package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.util.SpellData;
import com.nisovin.magicspells.util.CastResult;

public interface TargetedEntityFromLocationSpell {

	CastResult castAtEntityFromLocation(SpellData data);

}
