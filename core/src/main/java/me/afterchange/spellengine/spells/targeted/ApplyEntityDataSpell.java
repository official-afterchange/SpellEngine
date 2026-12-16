package me.afterchange.spellengine.spells.targeted;

import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.EntityData;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.runtime.MagicLog;

public class ApplyEntityDataSpell extends TargetedSpell implements TargetedEntitySpell {

	private final EntityData entityData;

	public ApplyEntityDataSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		ConfigurationSection entity = getConfigSection("entity");
		if (entity == null) {
			MagicLog.error("ApplyEntityDataSpell '" + internalName + "' has no 'entity' section: it changes nothing.");
			entity = new MemoryConfiguration();
		}
		entityData = new EntityData(entity, true);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		entityData.apply(data.target(), data);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
