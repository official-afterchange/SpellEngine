package me.afterchange.spellengine.spells.targeted;

import org.bukkit.event.HandlerList;
import me.afterchange.spellengine.util.SharedResource;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.bukkit.entity.EntityType;
import org.bukkit.damage.DamageType;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.entity.CreeperPowerEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import com.destroystokyo.paper.event.entity.EntityZapEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.runtime.MagicEvents;

public class LightningSpell extends TargetedSpell implements TargetedLocationSpell {

	//	private Map<UUID, ChargeOption> striking;
	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<LightningListener> LIGHTNING_LISTENER = new SharedResource<>(listener -> HandlerList.unregisterAll(listener));

	private final ConfigData<Double> additionalDamage;

	private final ConfigData<Boolean> zapPigs;
	private final ConfigData<Boolean> noDamage;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> chargeCreepers;
	private final ConfigData<Boolean> transformEntities;
	private final ConfigData<Boolean> requireEntityTarget;
	private final ConfigData<Boolean> powerAffectsAdditionalDamage;

	public LightningSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		additionalDamage = getConfigDataDouble("additional-damage", 0F);

		zapPigs = getConfigDataBoolean("zap-pigs", true);
		noDamage = getConfigDataBoolean("no-damage", false);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		chargeCreepers = getConfigDataBoolean("charge-creepers", true);
		transformEntities = getConfigDataBoolean("transform-entities", true);
		requireEntityTarget = getConfigDataBoolean("require-entity-target", false);
		powerAffectsAdditionalDamage = getConfigDataBoolean("power-affects-additional-damage", true);

		LIGHTNING_LISTENER.acquire(() -> {
			LightningListener listener = new LightningListener();
			MagicEvents.register(listener);
			return listener;
		});
	}

	@Override
	protected void turnOff() {
		LIGHTNING_LISTENER.release();
	}

	@Override
	public CastResult cast(SpellData data) {
		if (requireEntityTarget.get(data)) {
			TargetInfo<LivingEntity> info = getTargetedEntity(data);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();

			if (noDamage.get(data)) {
				data.target().getWorld().strikeLightningEffect(data.target().getLocation());
				playSpellEffects(data);
				return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
			}

			double additionalDamage = this.additionalDamage.get(data);
			if (powerAffectsAdditionalDamage.get(data)) additionalDamage *= data.power();

			if (checkPlugins.get(data) && checkFakeDamageEvent(data.caster(), data.target()))
				return noTarget(data);

			LightningStrike strike = data.target().getWorld().strikeLightning(data.target().getLocation());
			ChargeOption option = new ChargeOption(this, data.caster(), additionalDamage, chargeCreepers.get(data), zapPigs.get(data), transformEntities.get(data));
			LIGHTNING_LISTENER.get().striking.put(strike.getUniqueId(), option);

			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		TargetInfo<Location> info = getTargetedBlockLocation(data);
		if (info.noTarget()) return noTarget(info);

		return castAtLocation(info.spellData());
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Location target = data.location();

		if (noDamage.get(data)) target.getWorld().strikeLightningEffect(target);
		else {
			double additionalDamage = this.additionalDamage.get(data);
			if (powerAffectsAdditionalDamage.get(data)) additionalDamage *= data.power();

			LightningStrike strike = target.getWorld().strikeLightning(target);
			ChargeOption option = new ChargeOption(this, data.caster(), additionalDamage, chargeCreepers.get(data), zapPigs.get(data), transformEntities.get(data));
			LIGHTNING_LISTENER.get().striking.put(strike.getUniqueId(), option);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private record ChargeOption(LightningSpell spell, LivingEntity caster, double additionalDamage, boolean chargeCreeper, boolean changePig, boolean transformEntities) {
	}

	private static class LightningListener implements Listener {

		private final Map<UUID, ChargeOption> striking = new HashMap<>();

		@EventHandler
		public void onLightningDamage(EntityDamageByEntityEvent event) {
			if (!(event.getDamager() instanceof LightningStrike strike)) return;

			DamageSource source = event.getDamageSource();
			if (source.getDamageType() != DamageType.LIGHTNING_BOLT) return;

			ChargeOption option = striking.get(strike.getUniqueId());
			if (option == null) return;

			double damage = event.getDamage();
			if (option.additionalDamage > 0) damage += option.additionalDamage;

			if (event.getEntity() instanceof LivingEntity target) {
				SpellApplyDamageEvent spellEvent = new SpellApplyDamageEvent(option.spell(), option.caster(), target, damage, source.getDamageType(), "");
				spellEvent.callEvent();
				damage = spellEvent.getFinalDamage();
			}

			event.setDamage(damage);
		}

		@EventHandler
		public void onCreeperCharge(CreeperPowerEvent event) {
			LightningStrike strike = event.getLightning();
			if (strike == null) return;

			ChargeOption option = striking.get(strike.getUniqueId());
			if (option == null || option.transformEntities && option.chargeCreeper) return;

			event.setCancelled(true);
		}

		@EventHandler
		public void onZap(EntityZapEvent event) {
			ChargeOption option = striking.get(event.getBolt().getUniqueId());

			if (option == null) return;
			if (option.transformEntities && (event.getEntity().getType() != EntityType.PIG || option.changePig)) return;

			event.setCancelled(true);
		}

		@EventHandler
		public void onRemove(EntityRemoveFromWorldEvent event) {
			striking.remove(event.getEntity().getUniqueId());
		}

	}

}
