package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Slime;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.ValidTargetChecker;
import me.afterchange.spellengine.variables.VariableMod;

public class SlimeSizeSpell extends TargetedSpell implements TargetedEntitySpell {

	private static final ValidTargetChecker SLIME = entity -> entity instanceof Slime;

	private final VariableMod variableMod;

	private final ConfigData<Integer> minSize;
	private final ConfigData<Integer> maxSize;

	public SlimeSizeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		String size = getConfigString("size", "=5");
		variableMod = new VariableMod(size);

		minSize = getConfigDataInt("min-size", 0);
		maxSize = getConfigDataInt("max-size", 20);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data, SLIME);
		if (info.noTarget()) return noTarget(info);

		return setSize((Slime) info.target(), info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Slime target)) return noTarget(data);

		return setSize(target, data);
	}

	@Override
	public ValidTargetChecker getValidTargetChecker() {
		return SLIME;
	}

	private CastResult setSize(Slime target, SpellData data) {
		int minSize = this.minSize.get(data);
		int maxSize = this.maxSize.get(data);

		if (minSize < 0) minSize = 0;
		if (maxSize < minSize) maxSize = minSize;

		double rawOutputValue = variableMod.getValue(data, target.getSize());
		int finalSize = Math.min(Math.max((int) rawOutputValue, minSize), maxSize);
		target.setSize(finalSize);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
