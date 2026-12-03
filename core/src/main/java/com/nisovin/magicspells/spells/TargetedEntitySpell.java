package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.util.SpellData;
import com.nisovin.magicspells.util.CastResult;

public interface TargetedEntitySpell {

	CastResult castAtEntity(SpellData data);

}
