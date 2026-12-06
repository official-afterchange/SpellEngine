package me.afterchange.spellengine.spelleffects.trackers;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Display;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.DelayableEntity;
import me.afterchange.spellengine.spelleffects.SpellEffect;

/**
 * The entities of an effect played with {@code mount-entity: true}: they ride the buffed entity, so that the client
 * moves them with it, with no delay, and display entities among them are animated with the {@code mount} options.
 */
public class MountedEffectEntities {

	private final SpellEffect effect;
	private final MountAnimation.Settings settings;
	private final int interval;

	private final Slot[] slots;

	private long ticks;

	public MountedEffectEntities(SpellEffect effect, SpellData data) {
		this.effect = effect;

		settings = effect.getMountAnimation().resolve(data);
		interval = Math.max(1, effect.getEffectInterval().get(data));

		slots = new Slot[settings.count()];
		for (int i = 0; i < slots.length; i++) slots[i] = new Slot();
	}

	/**
	 * Mounts the entities that are missing, then moves the display entities to their next position. Called on each
	 * interval of the effect.
	 */
	public void update(Entity vehicle, SpellData data) {
		float yaw = vehicle instanceof LivingEntity living ? living.getBodyYaw() : vehicle.getYaw();
		float height = (float) vehicle.getHeight();

		for (int i = 0; i < slots.length; i++) {
			Slot slot = slots[i];

			mount(slot, vehicle, data);
			animate(slot, i, yaw, height);
		}

		ticks += interval;
	}

	private void mount(Slot slot, Entity vehicle, SpellData data) {
		if (slot.entity != null) {
			Entity passenger = slot.entity.getEntity();
			// Not spawned yet, because of the effect's delay.
			if (passenger == null) return;
			if (passenger.isValid() && vehicle.equals(passenger.getVehicle())) return;

			// Dismounted: death, change of world, another plugin...
			slot.entity.remove();
		}

		slot.base = null;
		slot.last = null;

		slot.entity = effect.playEntityEffect(vehicle.getLocation(), data);
		if (slot.entity == null) return;

		slot.entity.accept(passenger -> {
			// The transformation is relative to the entity's rotation: keep it facing the same way for every spawn.
			passenger.setRotation(0, 0);

			if (!vehicle.isValid() || !vehicle.addPassenger(passenger)) {
				passenger.remove();
				return;
			}

			if (settings.hideFromOwner() && vehicle instanceof Player player)
				player.hideEntity(SpellEngine.getInstance(), passenger);

			if (passenger instanceof Display display) slot.base = display.getTransformation();
		});
	}

	private void animate(Slot slot, int index, float yaw, float height) {
		if (slot.entity == null || slot.base == null) return;
		if (!(slot.entity.getEntity() instanceof Display display)) return;

		Transformation transformation = settings.compute(slot.base, index, ticks, yaw, height);
		if (transformation.equals(slot.last)) return;

		// The first position is set at once, the next ones are interpolated by the client until the next update.
		display.setInterpolationDelay(0);
		display.setInterpolationDuration(slot.last == null ? 0 : interval);
		display.setTransformation(transformation);

		slot.last = transformation;
	}

	/**
	 * Removes every mounted entity. They are spawned again on the next {@link #update(Entity, SpellData)}.
	 */
	public void remove() {
		for (Slot slot : slots) {
			if (slot.entity != null) slot.entity.remove();

			slot.entity = null;
			slot.base = null;
			slot.last = null;
		}
	}

	private static class Slot {

		private DelayableEntity<Entity> entity;

		/** The transformation the display entity was spawned with. */
		private Transformation base;

		/** The last transformation sent, {@code null} before the first one. */
		private Transformation last;

	}

}
