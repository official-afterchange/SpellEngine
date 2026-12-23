package me.afterchange.spellengine.spells.targeted;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Player;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;

import io.papermc.paper.registry.RegistryKey;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.PlayerUtil;

@SuppressWarnings("UnstableApiUsage")
public class DrainlifeSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<DrainType> takeType;
	private final ConfigData<DrainType> giveType;
	private final ConfigData<String> spellDamageType;
	private final ConfigData<DamageType> drainDamageType;

	private final ConfigData<Double> takeAmt;
	private final ConfigData<Double> giveAmt;

	private final ConfigData<Integer> animationSpeed;

	private final ConfigData<Boolean> instant;
	private final ConfigData<Boolean> showSpellEffect;
	private final ConfigData<Boolean> powerAffectsAmount;

	private Subspell spellOnAnimation;
	private final String spellOnAnimationName;

	public DrainlifeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		takeType = getConfigDataEnum("take-type", DrainType.class, DrainType.HEALTH_POINTS);
		giveType = getConfigDataEnum("give-type", DrainType.class, DrainType.HEALTH_POINTS);
		spellDamageType = getConfigDataString("spell-damage-type", "");

		takeAmt = getConfigDataDouble("take-amt", 2);
		giveAmt = getConfigDataDouble("give-amt", 2);

		animationSpeed = getConfigDataInt("animation-speed", 2);

		instant = getConfigDataBoolean("instant", true);
		showSpellEffect = getConfigDataBoolean("show-spell-effect", true);
		powerAffectsAmount = getConfigDataBoolean("power-affects-amount", true);

		spellOnAnimationName = getConfigString("spell-on-animation", "");

		drainDamageType = getConfigDataRegistryEntry("drain-damage-type", RegistryKey.DAMAGE_TYPE, null)
			.orDefault(data -> data.caster() instanceof Player ? DamageType.PLAYER_ATTACK : DamageType.MOB_ATTACK);
	}

	@Override
	public void initialize() {
		super.initialize();

		spellOnAnimation = initSubspell(spellOnAnimationName,
				"DrainlifeSpell '" + internalName + "' has an invalid spell-on-animation defined!",
				true);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);
		data = info.spellData();

		return drain(data) ? new CastResult(PostCastAction.HANDLE_NORMALLY, data) : noTarget(data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		return drain(data) ? new CastResult(PostCastAction.HANDLE_NORMALLY, data) : noTarget(data);
	}

	private boolean drain(SpellData data) {
		LivingEntity caster = data.caster();
		LivingEntity target = data.target();

		double take = takeAmt.get(data);
		double give = giveAmt.get(data);
		if (powerAffectsAmount.get(data)) {
			take *= data.power();
			give *= data.power();
		}

		// Nothing is given for what could not be taken. "take-amt: 0" asks for nothing, so it still gives.
		boolean taken = take <= 0;
		switch (takeType.get(data)) {
			case HEALTH_POINTS -> {
				DamageType type = drainDamageType.get(data);

				SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, caster, target, take, type, spellDamageType.get(data));
				event.callEvent();
				take = event.getFinalDamage();

				DamageSource source = DamageSource.builder(type)
					.withDirectEntity(caster)
					.build();

				double health = target.getHealth() + target.getAbsorptionAmount();
				target.damage(take, source);
				taken |= target.getHealth() + target.getAbsorptionAmount() != health;
			}
			case MANA -> {
				if (!(target instanceof Player playerTarget)) break;

				taken |= services.getManaHandler().removeMana(playerTarget, (int) Math.round(take), ManaChangeReason.OTHER);
			}
			case HUNGER -> {
				if (!(target instanceof Player playerTarget)) break;

				int food = playerTarget.getFoodLevel() - (int) take;
				taken |= playerTarget.getFoodLevel() > 0;
				playerTarget.setFoodLevel(Math.clamp(food, 0, 20));
			}
			case EXPERIENCE -> {
				if (!(target instanceof Player playerTarget)) break;

				taken |= playerTarget.calculateTotalExperiencePoints() > 0;
				PlayerUtil.addExperience(playerTarget, (int) Math.round(-take));
			}
		}
		if (!taken) give = 0;

		DrainType giveType = this.giveType.get(data);
		boolean instant = this.instant.get(data);

		if (instant) {
			giveToCaster(caster, giveType, give);
			playSpellEffects(caster, target, data);
		} else playSpellEffects(EffectPosition.TARGET, target, data);

		if (showSpellEffect.get(data))
			new DrainAnimation(caster, target.getLocation(), giveType, give, instant, data);

		return true;
	}

	private void giveToCaster(LivingEntity caster, DrainType giveType, double give) {
		if (give == 0) return;

		switch (giveType) {
			case HEALTH_POINTS -> caster.heal(give);
			case MANA -> {
				if (caster instanceof Player player)
					services.getManaHandler().addMana(player, (int) give, ManaChangeReason.OTHER);
			}
			case HUNGER -> {
				if (caster instanceof Player player) {
					int food = player.getFoodLevel() + (int) give;
					player.setFoodLevel(Math.clamp(food, 0, 20));
				}
			}
			case EXPERIENCE -> {
				if (caster instanceof Player player)
					PlayerUtil.addExperience(player, (int) give);
			}
		}
	}

	private class DrainAnimation extends SpellAnimation {

		private final LivingEntity caster;
		private final boolean instant;
		private final DrainType giveType;
		private final SpellData data;
		private final Vector current;
		private final double giveAmt;
		private final World world;
		private final int range;

		private DrainAnimation(LivingEntity caster, Location start, DrainType giveType, double giveAmt, boolean instant, SpellData data) {
			super(animationSpeed.get(data), true);

			this.data = data;
			this.caster = caster;
			this.instant = instant;
			this.giveAmt = giveAmt;
			this.giveType = giveType;

			current = start.toVector();
			world = caster.getWorld();
			range = getRange(data);
		}

		@Override
		protected void onTick(int tick) {
			Vector v = current.clone().subtract(caster.getLocation().toVector()).normalize();
			current.subtract(v);

			Location playAt = current.toLocation(world).setDirection(v);
			playSpellEffects(EffectPosition.SPECIAL, playAt, data);
			if (current.distanceSquared(caster.getLocation().toVector()) < 4 || tick > range * 1.5) {
				stop(true);
				playSpellEffects(EffectPosition.DELAYED, caster, data);
				if (spellOnAnimation != null) spellOnAnimation.subcast(data.noTarget());
				if (!instant) giveToCaster(caster, giveType, giveAmt);
			}
		}

	}

	private enum DrainType{

		EXPERIENCE,
		HEALTH_POINTS,
		HUNGER,
		MANA

	}

}
