package me.afterchange.spellengine.spells.targeted;

import java.util.List;

import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.damage.DamageType;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.PotionUtil;

public class PotionEffectSpell extends TargetedSpell implements TargetedEntitySpell {

	private final List<ConfigData<PotionEffect>> potionEffects;

	private final ConfigData<PotionEffectType> type;

	private final ConfigData<Integer> duration;
	private final ConfigData<Integer> strength;

	private final ConfigData<Boolean> icon;
	private final ConfigData<Boolean> hidden;
	private final ConfigData<Boolean> ambient;
	private final ConfigData<Boolean> override;
	private final ConfigData<Boolean> targeted;
	private final boolean spellPowerAffectsDuration;
	private final boolean spellPowerAffectsStrength;

	public PotionEffectSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		type = ConfigDataUtil.getPotionEffectType(config.getMainConfig(), internalKey + "type", PotionEffectType.SPEED);

		duration = getConfigDataInt("duration", 0);
		strength = getConfigDataInt("strength", 0);

		icon = getConfigDataBoolean("icon", true);
		hidden = getConfigDataBoolean("hidden", false);
		ambient = getConfigDataBoolean("ambient", false);
		targeted = getConfigDataBoolean("targeted", false);
		override = getConfigDataBoolean("override", false);
		spellPowerAffectsDuration = getConfigBoolean(renamedOption("power-affects-duration", "spell-power-affects-duration"), true);
		spellPowerAffectsStrength = getConfigBoolean(renamedOption("power-affects-strength", "spell-power-affects-strength"), true);

		potionEffects = PotionUtil.getPotionEffects(getConfigList("potion-effects", null), internalName, spellPowerAffectsDuration, spellPowerAffectsStrength);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (targeted.get(data)) {
			TargetInfo<LivingEntity> info = getTargetedEntity(data);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();
		} else {
			SpellTargetEvent targetEvent = new SpellTargetEvent(this, data, data.caster());
			if (!targetEvent.callEvent()) return noTarget(targetEvent);
			data = targetEvent.getSpellData();
		}

		return castAtEntity(data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (potionEffects == null) {
			PotionEffectType type = this.type.get(data);

			int duration = this.duration.get(data);
			if (spellPowerAffectsDuration) duration = Math.round(duration * data.power());

			int strength = this.strength.get(data);
			if (spellPowerAffectsStrength) strength = Math.round(strength * data.power());

			boolean ambient = this.ambient.get(data);
			boolean particles = !this.hidden.get(data);
			boolean icon = this.icon.get(data);

			PotionEffect effect = new PotionEffect(type, duration, strength, ambient, particles, icon);

			callDamageEvent(data.caster(), data.target(), effect);

			if (override.get(data) && data.target().hasPotionEffect(type)) data.target().removePotionEffect(type);
			data.target().addPotionEffect(effect);

			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		for (ConfigData<PotionEffect> effectData : potionEffects) {
			PotionEffect effect = effectData.get(data);

			callDamageEvent(data.caster(), data.target(), effect);

			if (override.get(data) && data.target().hasPotionEffect(effect.getType())) data.target().removePotionEffect(effect.getType());
			data.target().addPotionEffect(effect);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private void callDamageEvent(LivingEntity caster, LivingEntity target, PotionEffect effect) {
		DamageType type = null;
		if (effect.getType() == PotionEffectType.POISON) type = DamageType.MAGIC;
		else if (effect.getType() == PotionEffectType.WITHER) type = DamageType.WITHER;

		if (type != null) new SpellApplyDamageEvent(this, caster, target, effect.getAmplifier(), type, "").callEvent();
	}

}
