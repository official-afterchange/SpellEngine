package me.afterchange.spellengine.spells.targeted;

import java.util.List;
import java.util.Arrays;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.targeted.cleanse.util.Cleanser;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.ValidTargetChecker;

public class CleanseSpell extends TargetedSpell implements TargetedEntitySpell {

	private List<Cleanser> cleansers;

	public CleanseSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	public void initialize() {
		super.initialize();

		List<String> list = getConfigStringList("remove", Arrays.asList("fire", "hunger", "poison", "wither"));
		if (list == null) {
			SpellEngine.error("CleanseSpell '" + internalName + "' has no cleansers defined in 'remove'.");
			return;
		}

		cleansers = SpellEngine.getCleanserManager().createCleansers();
		outer:
		for (String string : list) {
			for (Cleanser cleanser : cleansers)
				if (cleanser.add(string))
					continue outer;

			SpellEngine.error("CleanseSpell '" + internalName + "' has an invalid cleanser '" + string + "' defined in 'remove'.");
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data, getValidTargetChecker());
		if (info.noTarget()) return noTarget(info);
		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		cleansers.forEach(cleanser -> cleanser.cleanse(data.target()));
		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public ValidTargetChecker getValidTargetChecker() {
		return entity -> {
			for (Cleanser cleanser : cleansers)
				if (cleanser.isAnyActive(entity))
					return true;
			return false;
		};
	}

}
