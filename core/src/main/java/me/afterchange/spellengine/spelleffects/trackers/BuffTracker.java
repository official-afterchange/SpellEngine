package me.afterchange.spellengine.spelleffects.trackers;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.ModifierResult;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.SpellEffect.SpellEffectActiveChecker;

public class BuffTracker extends EffectTracker implements Runnable {

	private final boolean dragEntity;
	private final boolean mountEntity;

	public BuffTracker(Entity entity, SpellEffectActiveChecker checker, SpellEffect effect, SpellData data) {
		super(entity, checker, effect, data);

		dragEntity = effect.isDraggingEntity().get(data);
		mountEntity = isEntityEffect && effect.isMountingEntity().get(data);
	}

	@Override
	public void run() {
		if (!checker.isActive(entity) || effect == null) {
			stop();
			return;
		}

		if (!entity.isValid()) {
			// A dead or logged out player loses its passengers: spawn a new one once it is back.
			if (mountEntity && effectEntity != null) {
				effectEntity.remove();
				effectEntity = null;
			}

			if (!(entity instanceof Player)) stop();
			return;
		}

		if (entity instanceof LivingEntity livingEntity && effect.getModifiers() != null) {
			ModifierResult result = effect.getModifiers().apply(livingEntity, data);
			data = result.data();

			if (!result.check()) return;
		}

		playEffects(entity, data);
	}

	private void playEffects(Entity entity, SpellData data) {
		if (!isEntityEffect) {
			effect.playEffect(entity, data);
			return;
		}

		if (mountEntity) {
			mountEffectEntity(entity, data);
			return;
		}

		if (!dragEntity) {
			effect.playEffect(entity, data);
			return;
		}

		if (effectEntity == null) {
			effectEntity = effect.playEntityEffect(entity.getLocation(), data);
			return;
		}

		effectEntity.teleport(effect.applyOffsets(entity.getLocation(), data));
	}

	/**
	 * Keeps the effect entity riding the buffed entity, so that the client moves it with no delay. If it was
	 * dismounted (death, change of world, another plugin...), it is replaced by a new one.
	 */
	private void mountEffectEntity(Entity entity, SpellData data) {
		if (effectEntity != null) {
			Entity passenger = effectEntity.getEntity();
			// Not spawned yet, because of the effect's delay.
			if (passenger == null) return;
			if (passenger.isValid() && entity.equals(passenger.getVehicle())) return;

			effectEntity.remove();
		}

		effectEntity = effect.playEntityEffect(entity.getLocation(), data);
		if (effectEntity == null) return;

		effectEntity.accept(passenger -> {
			if (!entity.isValid() || !entity.addPassenger(passenger)) passenger.remove();
		});
	}

}
