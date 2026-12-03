package dev.spellengine.spells.targeted;

import org.bukkit.entity.Player;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;

public class SprintSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<TargetBooleanState> targetState;

	public SprintSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		targetState = getConfigDataTargetBooleanState("target-state", TargetBooleanState.TOGGLE);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);

		TargetBooleanState targetState = this.targetState.get(data);
		target.setSprinting(targetState.getBooleanState(target.isSprinting()));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
