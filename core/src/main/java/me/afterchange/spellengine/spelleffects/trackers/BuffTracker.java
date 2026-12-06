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

	private final MountedEffectEntities mounted;

	public BuffTracker(Entity entity, SpellEffectActiveChecker checker, SpellEffect effect, SpellData data) {
		super(entity, checker, effect, data);

		dragEntity = effect.isDraggingEntity().get(data);
		boolean mountEntity = isEntityEffect && effect.isMountingEntity().get(data);
		mounted = mountEntity ? new MountedEffectEntities(effect, data) : null;
	}

	@Override
	public void run() {
		if (!checker.isActive(entity) || effect == null) {
			stop();
			return;
		}

		if (!entity.isValid()) {
			// A dead or logged out player loses its passengers: spawn new ones once it is back.
			if (mounted != null) mounted.remove();

			if (!(entity instanceof Player)) stop();
			return;
		}

		if (entity instanceof LivingEntity livingEntity && effect.getModifiers() != null) {
			ModifierResult result = effect.getModifiers().apply(livingEntity, data);
			data = result.data();

			if (!result.check()) {
				if (mounted != null) mounted.inactive(entity, data);
				return;
			}
		}

		playEffects(entity, data);
	}

	private void playEffects(Entity entity, SpellData data) {
		if (!isEntityEffect) {
			effect.playEffect(entity, data);
			return;
		}

		if (mounted != null) {
			mounted.update(entity, data);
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

	@Override
	public void stop() {
		// Before the tracker forgets its entity: the disappear animation needs it.
		if (mounted != null) mounted.end(entity);
		super.stop();
	}

}
