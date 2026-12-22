package me.afterchange.spellengine.spells.targeted;

import java.util.ArrayList;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.runtime.MagicLog;

public class TagEntitySpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<String> operation;
	private final ConfigData<String> tag;

	public TagEntitySpell(MagicConfig config, String spellName) {
		super(config, spellName);

		tag = getConfigDataString("tag", null);
		operation = getConfigDataString("operation", "add");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		String operation = this.operation.get(data).toLowerCase();
		if (operation.equals("clear")) {
			// A copy: the set is the entity's own, which removing a tag changes.
			new ArrayList<>(data.target().getScoreboardTags()).forEach(data.target()::removeScoreboardTag);

			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		String tag = this.tag.get(data);
		if (tag == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		switch (operation) {
			case "add", "insert" -> data.target().addScoreboardTag(tag);
			case "remove", "take" -> data.target().removeScoreboardTag(tag);
			default -> {
				MagicLog.error("TagEntitySpell '" + internalName + "' has an invalid operation defined!");
				return new CastResult(PostCastAction.ALREADY_HANDLED, data);
			}
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
