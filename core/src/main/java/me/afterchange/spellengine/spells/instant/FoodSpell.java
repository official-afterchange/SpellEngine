package me.afterchange.spellengine.spells.instant;

import org.bukkit.entity.HumanEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;
import me.afterchange.spellengine.util.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;

public class FoodSpell extends InstantSpell {

	private final ConfigData<Integer> food;

	private final ConfigData<Float> saturation;
	private final ConfigData<Float> maxSaturation;

	public FoodSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		food = getConfigDataInt("food", 4);
		saturation = getConfigDataFloat("saturation", 2.5F);
		maxSaturation = getConfigDataFloat("max-saturation", 0F);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof HumanEntity caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int food = Math.max(Math.min(caster.getFoodLevel() + this.food.get(data), 20), 0);
		caster.setFoodLevel(food);

		float maxSaturation = this.maxSaturation.get(data);
		float saturation = Math.max(Math.min(this.saturation.get(data), maxSaturation), 0);
		caster.setSaturation(saturation);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
