package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;

/**
 * Brings the entity the caster looks at to the caster's mark. The options are those of {@code .instant.RecallSpell}
 * ({@code mark-spell}, {@code max-range}, {@code allow-cross-world}, messages...).
 */
public class RecallSpell extends me.afterchange.spellengine.spells.instant.RecallSpell {

	public RecallSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

}
