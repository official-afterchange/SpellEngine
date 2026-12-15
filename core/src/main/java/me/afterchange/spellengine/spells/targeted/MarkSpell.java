package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

/**
 * Marks the entity the caster looks at: the mark follows it. As a sub-spell, it marks the entity it is cast at, or the
 * location. Its marks are those of an {@code .instant.MarkSpell} (the same storage, file and options), so
 * {@code RecallSpell}, {@code CastAtMarkSpell}, {@code RemoveMarksSpell} and the {@code hasmark} condition use them too.
 */
public class MarkSpell extends me.afterchange.spellengine.spells.instant.MarkSpell implements TargetedEntitySpell {

	public MarkSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return markEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		return markEntity(data);
	}

}
