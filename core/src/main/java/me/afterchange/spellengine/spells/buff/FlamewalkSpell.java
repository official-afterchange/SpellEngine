package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.spelleffects.EffectPosition;

public class FlamewalkSpell extends BuffSpell {

	private final Map<UUID, FlamewalkData> entities;

	private final ConfigData<Double> radius;

	private final int tickInterval;
	private final ConfigData<Integer> fireTicks;

	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> constantRadius;
	private final ConfigData<Boolean> constantFireTicks;
	private final ConfigData<Boolean> powerAffectsFireTicks;

	private Burner burner;

	public FlamewalkSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		fireTicks = getConfigDataInt("fire-ticks", 80);
		tickInterval = getConfigInt("tick-interval", 100);

		radius = getConfigDataDouble("radius", 8);

		checkPlugins = getConfigDataBoolean("check-plugins", true);
		constantRadius = getConfigDataBoolean("constant-radius", true);
		constantFireTicks = getConfigDataBoolean("constant-fire-ticks", true);
		powerAffectsFireTicks = getConfigDataBoolean("power-affects-fire-ticks", true);

		entities = new HashMap<>();
	}

	@Override
	public boolean castBuff(SpellData data) {
		if (burner == null) burner = new Burner();

		boolean constantRadius = this.constantRadius.get(data);
		boolean constantFireTicks = this.constantFireTicks.get(data);

		int fireTicks = 0;
		if (constantFireTicks) {
			fireTicks = this.fireTicks.get(data);
			if (powerAffectsFireTicks.get(data)) fireTicks = Math.round(fireTicks * data.power());
		}

		entities.put(data.target().getUniqueId(), new FlamewalkData(
			data,
			checkPlugins.get(data),
			constantRadius ? radius.get(data) : 0,
			constantRadius,
			fireTicks,
			constantFireTicks
		));

		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return entities.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		entities.remove(entity.getUniqueId());
		if (!entities.isEmpty()) return;

		if (burner == null) return;
		burner.stop();
		burner = null;
	}

	@Override
	protected void turnOff() {
		super.turnOff();

		if (burner == null) return;
		burner.stop();
		burner = null;
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return entities.keySet();
	}

	private record FlamewalkData(SpellData spellData, boolean checkPlugins, double radius, boolean constantRadius, int fireTicks, boolean constantFireTicks) {
	}

	private class Burner implements Runnable {

		private final int taskId;

		private Burner() {
			taskId = MagicScheduler.runRepeating(this, tickInterval, tickInterval);
		}

		public void stop() {
			MagicScheduler.cancel(taskId);
		}

		@Override
		public void run() {
			// A copy: ending the buff (expired, out of uses or cost) removes the entity from the map.
			for (UUID id : new ArrayList<>(entities.keySet())) {
				Entity e = Bukkit.getEntity(id);
				if (!(e instanceof LivingEntity caster)) continue;

				if (isExpired(caster)) {
					turnOff(caster);
					continue;
				}

				FlamewalkData data = entities.get(caster.getUniqueId());
				playSpellEffects(EffectPosition.DELAYED, caster, data.spellData);

				double radius = data.constantRadius ? data.radius : FlamewalkSpell.this.radius.get(data.spellData);
				radius = Math.min(radius, services.getSettings().getGlobalRadius());

				for (Entity entity : caster.getNearbyEntities(radius, radius, radius)) {
					if (!(entity instanceof LivingEntity target) || !validTargetList.canTarget(caster, target)) continue;

					if (data.checkPlugins && checkFakeDamageEvent(caster, target))
						continue;

					SpellTargetEvent targetEvent = new SpellTargetEvent(FlamewalkSpell.this, data.spellData, target);
					if (!targetEvent.callEvent()) continue;

					SpellData subData = targetEvent.getSpellData();
					target = subData.target();

					int fireTicks;
					if (!data.constantFireTicks) {
						fireTicks = FlamewalkSpell.this.fireTicks.get(subData);
						if (powerAffectsFireTicks.get(subData)) fireTicks = Math.round(fireTicks * subData.power());
					} else fireTicks = data.fireTicks;

					target.setFireTicks(fireTicks);
					addUseAndChargeCost(caster);
					// The buff may have ended with that use: no more burning.
					if (!isActive(caster)) break;

					playSpellEffects(EffectPosition.TARGET, target, subData);
					playSpellEffectsTrail(subData.caster().getLocation(), target.getLocation(), subData);
				}

			}

		}

	}

}
