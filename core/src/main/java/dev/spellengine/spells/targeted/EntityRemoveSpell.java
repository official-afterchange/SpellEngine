package dev.spellengine.spells.targeted;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.spells.TargetedEntitySpell;

public class EntityRemoveSpell extends TargetedSpell implements TargetedEntitySpell {

	public EntityRemoveSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (data.target() instanceof Player) return noTarget(data);

		data.target().remove();

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
