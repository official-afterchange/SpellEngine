package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class SwitchSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Integer> switchBack;

	public SwitchSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		switchBack = getConfigDataInt("switch-back", 0);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return noTarget(data);

		Location targetLoc = data.target().getLocation();
		Location casterLoc = data.caster().getLocation();
		data.caster().teleport(targetLoc);
		data.target().teleport(casterLoc);
		playSpellEffects(data);

		int switchBack = this.switchBack.get(data);
		if (switchBack <= 0) return new CastResult(PostCastAction.HANDLE_NORMALLY, data);

		MagicScheduler.runLater(() -> {
			if (!data.caster().isValid() || !data.target().isValid()) return;
			// Swap them again: each goes to where the other stands now.
			Location targetLoc1 = data.target().getLocation();
			Location casterLoc1 = data.caster().getLocation();
			data.target().teleport(casterLoc1);
			data.caster().teleport(targetLoc1);
		}, switchBack);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
