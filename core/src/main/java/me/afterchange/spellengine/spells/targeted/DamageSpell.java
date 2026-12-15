package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Player;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;

import io.papermc.paper.registry.RegistryKey;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.spells.TargetedEntityFromLocationSpell;

public class DamageSpell extends TargetedSpell implements TargetedEntitySpell, TargetedEntityFromLocationSpell {

	private final ConfigData<String> spellDamageType;
	private final ConfigData<DamageType> damageType;
	private final ConfigData<Boolean> creditCaster;
	private final ConfigData<Double> damage;

	public DamageSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		spellDamageType = getConfigDataString("spell-damage-type", "");
		creditCaster = getConfigDataBoolean("credit-caster", true);
		damage = getConfigDataDouble("damage", 4);

		damageType = getConfigDataRegistryEntry("damage-type", RegistryKey.DAMAGE_TYPE, null)
			.orDefault(data -> switch (data.caster()) {
				case Player ignored -> DamageType.PLAYER_ATTACK;
				case LivingEntity ignored -> DamageType.MOB_ATTACK;
				case null -> DamageType.GENERIC;
			});
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		DamageType damageType = this.damageType.get(data);
		double damage = this.damage.get(data);

		SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, data.caster(), data.target(), damage, damageType, spellDamageType.get(data));
		event.callEvent();
		damage = event.getFinalDamage();

		DamageSource.Builder builder = DamageSource.builder(damageType);
		if (data.hasCaster() && creditCaster.get(data))
			builder.withCausingEntity(data.caster()).withDirectEntity(data.caster());

		data.target().damage(damage, builder.build());

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntityFromLocation(SpellData data) {
		DamageType damageType = this.damageType.get(data);
		double damage = this.damage.get(data);

		SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, data.caster(), data.target(), damage, damageType, spellDamageType.get(data));
		event.callEvent();
		damage = event.getFinalDamage();

		DamageSource.Builder builder = DamageSource.builder(damageType).withDamageLocation(data.location());
		if (data.hasCaster() && creditCaster.get(data))
			builder.withCausingEntity(data.caster()).withDirectEntity(data.caster());

		data.target().damage(damage, builder.build());

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
