package dev.spellengine.spells.targeted;

import org.bukkit.entity.Pose;
import org.bukkit.entity.LivingEntity;

import dev.spellengine.PostCastAction;
import dev.spellengine.MagicSpells;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.TargetInfo;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;

public class PoseSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Pose> pose;

	private final ConfigData<Boolean> fixed;

	public PoseSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		pose = getConfigDataEnum("pose", Pose.class, null);
		fixed = getConfigDataBoolean("fixed", false);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		Pose pose = this.pose.get(data);
		if (pose == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		try {
			data.target().setPose(pose, fixed.get(data));
		} catch (IllegalArgumentException e) {
			MagicSpells.error("PoseSpell '" + internalName + "' failed to set pose: " + e.getMessage());
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
