package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.MobUtil;

public class PainSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<String> spellDamageType;

	private final ConfigData<Double> damage;

	private final ConfigData<Boolean> ignoreArmor;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> powerAffectsDamage;
	private final ConfigData<Boolean> avoidDamageModification;
	private final ConfigData<Boolean> tryAvoidingAntiCheatPlugins;

	public PainSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		spellDamageType = getConfigDataString("spell-damage-type", "");

		damage = getConfigDataDouble("damage", 4);

		ignoreArmor = getConfigDataBoolean("ignore-armor", false);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		powerAffectsDamage = getConfigDataBoolean("power-affects-damage", true);
		avoidDamageModification = getConfigDataBoolean("avoid-damage-modification", true);
		tryAvoidingAntiCheatPlugins = getConfigDataBoolean("try-avoiding-anticheat-plugins", false);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.target().isValid()) return noTarget(data);

		double damage = this.damage.get(data);
		if (powerAffectsDamage.get(data)) damage *= data.power();

		String spellDamageType = this.spellDamageType.get(data);

		boolean checkPlugins = this.checkPlugins.get(data);
		boolean avoidDamageModification = this.avoidDamageModification.get(data);

		boolean ignoreArmor = this.ignoreArmor.get(data);

		if (ignoreArmor && checkPlugins && data.hasCaster()) {
			EntityDamageEvent damageEvent = createFakeDamageEvent(data.caster(), data.target(), DamageCause.ENTITY_ATTACK, damage);
			if (!damageEvent.callEvent()) return noTarget(data);

			if (!avoidDamageModification) damage = damageEvent.getDamage();
		}

		SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, data.caster(), data.target(), damage, spellDamageType);
		event.callEvent();
		damage = event.getFinalDamage();

		if (ignoreArmor) {
			double maxHealth = MobUtil.getMaxHealth(data.target());

			double health = Math.min(data.target().getHealth(), maxHealth);
			health = Math.max(Math.min(health - damage, maxHealth), 0);

			if (health == 0 && data.caster() instanceof Player player) data.target().setKiller(player);
			data.target().setHealth(health);
			data.target().setLastDamage(damage);
			MobUtil.playHurtEffect(data.target(), data.caster());
		}
		else {
			if (tryAvoidingAntiCheatPlugins.get(data)) data.target().damage(damage);
			else data.target().damage(damage, data.caster());
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
