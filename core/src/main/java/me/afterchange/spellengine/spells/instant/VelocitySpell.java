package me.afterchange.spellengine.spells.instant;

import me.afterchange.spellengine.util.SharedResource;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collection;

import com.google.common.collect.Multimap;
import com.google.common.collect.ArrayListMultimap;

import org.bukkit.util.Vector;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;
import me.afterchange.spellengine.util.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spells.TargetedEntityFromLocationSpell;

public class VelocitySpell extends InstantSpell implements TargetedEntitySpell, TargetedEntityFromLocationSpell {

	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<VelocityMonitor> VELOCITY_MONITOR = new SharedResource<>(VelocityMonitor::stop);

	private final ConfigData<Double> speed;

	private final ConfigData<Vector> velocity;

	private final ConfigData<Boolean> cancelDamage;
	private final ConfigData<Boolean> powerAffectsSpeed;
	private final ConfigData<Boolean> addVelocityInstead;

	public VelocitySpell(MagicConfig config, String spellName) {
		super(config, spellName);

		speed = getConfigDataDouble("speed", 40);

		velocity = getConfigDataVector("velocity", null);

		cancelDamage = getConfigDataBoolean("cancel-damage", true);
		powerAffectsSpeed = getConfigDataBoolean("power-affects-speed", true);
		addVelocityInstead = getConfigDataBoolean("add-velocity-instead", false);
	}

	@Override
	protected void initialize() {
		super.initialize();

		VELOCITY_MONITOR.acquire(VelocityMonitor::new);
	}

	@Override
	public CastResult cast(SpellData data) {
		return castAtEntity(data.target(data.caster()));
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		return applyVelocity(data, data.target().getLocation().getDirection().normalize());
	}

	@Override
	public CastResult castAtEntityFromLocation(SpellData data) {
		return applyVelocity(data, data.location().getDirection().normalize());
	}

	private CastResult applyVelocity(SpellData data, Vector direction) {
		Vector velocity = this.velocity.get(data);

		if (velocity == null) {
			double speed = this.speed.get(data) / 10;
			if (powerAffectsSpeed.get(data)) speed *= data.power();

			velocity = direction.multiply(speed);
		}

		if (addVelocityInstead.get(data)) velocity = data.target().getVelocity().add(velocity);

		data.target().setVelocity(velocity);

		VELOCITY_MONITOR.get().add(new VelocityData(this, data, cancelDamage.get(data)));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	protected void turnOff() {
		VELOCITY_MONITOR.release();
	}

	public boolean isJumping(LivingEntity livingEntity) {
		Collection<VelocityData> data = VELOCITY_MONITOR.get().jumping.get(livingEntity);
		if (data.isEmpty()) return false;

		for (VelocityData velocityData : data)
			if (velocityData.velocitySpell == this)
				return true;

		return false;
	}

	public static Multimap<LivingEntity, VelocityData> getJumping() {
		return VELOCITY_MONITOR.get().jumping;
	}

	private static class VelocityMonitor implements Runnable, Listener {

		private final Multimap<LivingEntity, VelocityData> jumping = ArrayListMultimap.create();
		private final List<VelocityData> queue = new ArrayList<>();

		private boolean running = false;
		private int taskId = -1;

		public void add(VelocityData data) {
			queue.add(data);
			start();
		}

		public void start() {
			if (taskId != -1) return;

			SpellEngine.registerEvents(this);
			taskId = SpellEngine.scheduleRepeatingTask(this, 0, 1);
		}

		public void stop() {
			if (taskId == -1) return;

			EntityDamageEvent.getHandlerList().unregister(this);
			SpellEngine.cancelTask(taskId);
			taskId = -1;

			jumping.clear();
			queue.clear();
		}

		@Override
		public void run() {
			running = true;

			Iterator<Map.Entry<LivingEntity, Collection<VelocityData>>> it = jumping.asMap().entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<LivingEntity, Collection<VelocityData>> entry = it.next();

				LivingEntity target = entry.getKey();
				if (!target.isValid()) {
					it.remove();
					continue;
				}

				if (!target.isOnGround()) continue;

				Collection<VelocityData> velocityData = entry.getValue();
				for (VelocityData data : velocityData)
					data.velocitySpell.playSpellEffects(EffectPosition.SPECIAL, target.getLocation(), data.spellData);

				it.remove();
			}

			running = false;

			for (VelocityData data : queue) jumping.put(data.spellData.target(), data);
			queue.clear();

			if (jumping.isEmpty()) stop();
		}

		@EventHandler(priority = EventPriority.LOWEST)
		public void onFall(EntityDamageEvent event) {
			if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
			if (!(event.getEntity() instanceof LivingEntity target) || !target.isOnGround()) return;

			Collection<VelocityData> jumpingData = jumping.get(target);
			Iterator<VelocityData> it = jumpingData.iterator();

			while (it.hasNext()) {
				VelocityData data = it.next();
				if (data.cancelDamage) {
					event.setCancelled(true);
					if (running) return;
				}

				if (running) continue;

				data.velocitySpell.playSpellEffects(EffectPosition.SPECIAL, target.getLocation(), data.spellData);
				it.remove();
			}
		}

	}

	public record VelocityData(VelocitySpell velocitySpell, SpellData spellData, boolean cancelDamage) {
	}

}
