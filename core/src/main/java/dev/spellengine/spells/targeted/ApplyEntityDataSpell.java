package dev.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.spells.TargetedEntitySpell;

public class ApplyEntityDataSpell extends TargetedSpell implements TargetedEntitySpell {

	private final EntityData entityData;

	public ApplyEntityDataSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		entityData = new EntityData(getConfigSection("entity"), true);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		entityData.apply(data.target(), data);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
