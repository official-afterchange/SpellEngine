package dev.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;

public class CustomNameVisibilitySpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<TargetBooleanState> targetBooleanState;

	public CustomNameVisibilitySpell(MagicConfig config, String spellName) {
		super(config, spellName);

		targetBooleanState = getConfigDataTargetBooleanState("target-state", TargetBooleanState.TOGGLE);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		LivingEntity target = data.target();

		TargetBooleanState targetBooleanState = this.targetBooleanState.get(data);
		target.setCustomNameVisible(targetBooleanState.getBooleanState(target.isCustomNameVisible()));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
