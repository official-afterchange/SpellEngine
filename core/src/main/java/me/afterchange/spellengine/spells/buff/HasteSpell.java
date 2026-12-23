package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.EffectPosition;

public class HasteSpell extends BuffSpell {

	private final Map<UUID, HasteData> players;

	private final ConfigData<Integer> strength;
	private final ConfigData<Integer> boostDuration;
	private final ConfigData<Integer> accelerationDelay;
	private final ConfigData<Integer> accelerationAmount;
	private final ConfigData<Integer> accelerationIncrease;
	private final ConfigData<Integer> accelerationInterval;

	private final ConfigData<Boolean> icon;
	private final ConfigData<Boolean> hidden;
	private final ConfigData<Boolean> ambient;
	private final ConfigData<Boolean> powerAffectsStrength;

	public HasteSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		strength = getConfigDataInt("effect-strength", 3);
		boostDuration = getConfigDataInt("boost-duration", 300);
		accelerationDelay = getConfigDataInt("acceleration-delay", 0);
		accelerationAmount = getConfigDataInt("acceleration-amount", 0);
		accelerationIncrease = getConfigDataInt("acceleration-increase", 0);
		accelerationInterval = getConfigDataInt("acceleration-interval", 0);

		icon = getConfigDataBoolean("icon", true);
		hidden = getConfigDataBoolean("hidden", false);
		ambient = getConfigDataBoolean("ambient", false);
		powerAffectsStrength = getConfigDataBoolean("power-affects-strength", true);

		players = new HashMap<>();
	}

	@Override
	public boolean castBuff(SpellData data) {
		if (!(data.target() instanceof Player target)) return false;
		players.put(target.getUniqueId(), new HasteData(data));
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		turnOffBuff(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return players.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		HasteData data = players.remove(entity.getUniqueId());
		if (data == null) return;

		data.stopBoost(entity);
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return players.keySet();
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPlayerToggleSprint(PlayerToggleSprintEvent event) {
		Player player = event.getPlayer();
		if (!isActive(player)) return;

		if (isExpired(player)) {
			turnOff(player);
			return;
		}

		HasteData data = players.get(player.getUniqueId());

		if (event.isSprinting()) {
			event.setCancelled(true);
			addUseAndChargeCost(player);
			playSpellEffects(EffectPosition.CASTER, player, data.data);

			data.startBoost(player);

			if (data.acceleration) {
				data.task = MagicScheduler.runRepeating(() -> {
					if (data.count >= data.accelerationAmount) {
						MagicScheduler.cancel(data.task);
						return;
					}
					data.count++;
					data.boost(player);
				}, data.accelerationDelay, data.accelerationInterval);
			}
		} else {
			data.stopBoost(player);
			playSpellEffects(EffectPosition.DISABLED, player, data.data);
		}
	}

	@EventHandler
	public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
		Player player = event.getPlayer();
		if (!isActive(player)) return;

		HasteData data = players.get(player.getUniqueId());
		if (data != null) data.stopBoost(player);
	}

	private class HasteData {

		private final int accelerationIncrease;
		private final int accelerationInterval;
		private final int accelerationAmount;
		private final int accelerationDelay;
		private final int boostDuration;
		private final int strength;

		private final boolean acceleration;
		private final boolean ambient;
		private final boolean hidden;
		private final boolean icon;

		private final SpellData data;

		private int count;
		private int task;

		// The speed the entity had from elsewhere (potion, beacon...) when the boost started, to give back after it.
		private PotionEffect previous;
		private int startTick;
		private int amplifier;
		private boolean boosting;

		private HasteData(SpellData data) {
			this.data = data;

			int strength = HasteSpell.this.strength.get(data);
			if (powerAffectsStrength.get(data)) strength = Math.round(strength * data.power());
			this.strength = strength;

			accelerationIncrease = HasteSpell.this.accelerationIncrease.get(data);
			accelerationInterval = HasteSpell.this.accelerationInterval.get(data);
			accelerationAmount = HasteSpell.this.accelerationAmount.get(data);
			accelerationDelay = HasteSpell.this.accelerationDelay.get(data);
			boostDuration = HasteSpell.this.boostDuration.get(data);

			ambient = HasteSpell.this.ambient.get(data);
			hidden = HasteSpell.this.hidden.get(data);
			icon = HasteSpell.this.icon.get(data);

			acceleration = accelerationDelay >= 0 && accelerationAmount > 0 && accelerationIncrease > 0 && accelerationInterval > 0;
		}

		private void startBoost(LivingEntity entity) {
			stopBoost(entity);

			previous = entity.getPotionEffect(PotionEffectType.SPEED);
			startTick = Bukkit.getCurrentTick();
			amplifier = -1;
			boosting = true;
			boost(entity);
		}

		private void boost(LivingEntity entity) {
			int amplifier = strength + count * accelerationIncrease;

			// A stronger speed from elsewhere stays: Minecraft would keep the boost for after it.
			PotionEffect current = entity.getPotionEffect(PotionEffectType.SPEED);
			if (current != null && !isBoost(current) && current.getAmplifier() > amplifier) return;

			this.amplifier = amplifier;
			entity.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, boostDuration, amplifier, ambient, !hidden, icon));
		}

		/**
		 * Takes back the speed of the boost only, and gives back the one the entity had with the time it has left.
		 */
		private void stopBoost(LivingEntity entity) {
			MagicScheduler.cancel(task);
			count = 0;
			if (!boosting) return;

			PotionEffect current = entity.getPotionEffect(PotionEffectType.SPEED);
			boolean replaced = current != null && !isBoost(current);
			boosting = false;
			if (replaced) return;

			PotionEffect restored = previous;
			if (restored != null && !restored.isInfinite()) {
				int left = restored.getDuration() - (Bukkit.getCurrentTick() - startTick);
				restored = left > 0 ? restored.withDuration(left) : null;
			}
			// A weaker speed received during the boost: Minecraft kept it under the boost.
			PotionEffect hidden = current == null ? null : current.getHiddenPotionEffect();

			if (current != null) entity.removePotionEffect(PotionEffectType.SPEED);
			if (hidden != null) entity.addPotionEffect(hidden);
			if (restored != null) entity.addPotionEffect(restored);
		}

		private boolean isBoost(PotionEffect effect) {
			if (!boosting || effect.getAmplifier() != amplifier) return false;
			return boostDuration == PotionEffect.INFINITE_DURATION || !effect.isInfinite() && effect.getDuration() <= boostDuration;
		}

	}

}
