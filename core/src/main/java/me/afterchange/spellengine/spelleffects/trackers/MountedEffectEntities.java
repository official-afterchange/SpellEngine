package me.afterchange.spellengine.spelleffects.trackers;

import me.afterchange.spellengine.util.entity.DisplayAnimation;

import java.util.Set;
import java.util.List;
import java.util.Random;
import java.util.HashSet;
import java.util.Objects;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Color;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.entity.DelayableEntity;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Frame;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Motion;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Vehicle;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Settings;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.OscillationType;

import me.afterchange.spellengine.runtime.MagicScheduler;

/**
 * The entities of an effect played with {@code mount-entity: true}: they ride the buffed entity, so that the client
 * moves them with it, with no delay, and display entities among them are animated with the {@code mount} options.
 */
public class MountedEffectEntities {

	/** Entities playing their disappear animation, removed at once if SpellEngine unloads meanwhile. */
	private static final Set<Entity> fading = new HashSet<>();

	private final SpellEffect effect;
	private final int interval;

	/** Seed of the random values, so that each entity keeps its own when the options are evaluated again. */
	private final long seed = ThreadLocalRandom.current().nextLong();

	private Settings settings;
	private final List<Slot> slots = new ArrayList<>();

	private Vehicle lastVehicle;

	/** Ticks since the effect started. */
	private long ticks;
	private long lastRefresh;

	/** Whether the entities are shown, and since when: they appear one after the other from that moment. */
	private boolean shown;
	private long shownSince;

	public MountedEffectEntities(SpellEffect effect, SpellData data) {
		this.effect = effect;
		interval = Math.max(1, effect.getEffectInterval().get(data));

		settings = resolve(data);
		resize(null);
	}

	/**
	 * @return ticks the entities stay when the effect is not played on the buff position
	 */
	public int duration() {
		return settings.duration();
	}

	public int interval() {
		return interval;
	}

	private Settings resolve(SpellData data) {
		return effect.getMountAnimation().resolve(data, new Random(seed));
	}

	/**
	 * Matches the slots to the number of entities: new ones are spawned on the next update, extra ones disappear.
	 */
	private void resize(Entity vehicle) {
		int count = settings.count();
		while (slots.size() < count) slots.add(new Slot());

		while (slots.size() > count) {
			int index = slots.size() - 1;
			disappear(slots.remove(index), index, 0, vehicle);
		}
	}

	/**
	 * Mounts the entities that are missing, then moves the display entities to their next position. Called on each
	 * interval of the effect, while its modifiers pass.
	 */
	public void update(Entity vehicle, SpellData data) {
		int refreshInterval = settings.refreshInterval();
		if (refreshInterval > 0 && ticks - lastRefresh >= refreshInterval) {
			lastRefresh = ticks;
			settings = resolve(data);
			resize(vehicle);
		}

		if (!shown) {
			shown = true;
			shownSince = ticks;
		}

		Vehicle state = vehicleState(vehicle);
		lastVehicle = state;

		float speedFactor = settings.speedFactor(ticks, state);
		float seconds = interval / 20f;

		for (int i = 0; i < slots.size(); i++) {
			Slot slot = slots.get(i);
			Motion motion = settings.motions().get(i);

			if (ticks - shownSince >= (long) settings.appearDelayStep() * i) mount(slot, i, vehicle, data);
			animate(slot, i, state);

			slot.orbitAngle += motion.orbitSpeed() * speedFactor * seconds;
			slot.spinAngle += motion.spinSpeed() * speedFactor * seconds;
		}

		ticks += interval;
	}

	/**
	 * Called on each interval of the effect while its modifiers fail, as {@code when-inactive} says.
	 */
	public void inactive(Entity vehicle, SpellData data) {
		switch (settings.whenInactive()) {
			case FREEZE -> {}
			case CONTINUE -> update(vehicle, data);
			case HIDE -> {
				if (shown) end(vehicle);
			}
		}
	}

	private static Vehicle vehicleState(Entity vehicle) {
		float height = (float) vehicle.getHeight();

		if (!(vehicle instanceof LivingEntity living))
			return new Vehicle(vehicle.getYaw(), vehicle.getYaw(), vehicle.getPitch(), height, height, false, false);

		boolean sprinting = living instanceof Player player && player.isSprinting();
		return new Vehicle(living.getBodyYaw(), living.getYaw(), living.getPitch(), height,
			(float) living.getEyeHeight(), sprinting, living.isSneaking());
	}

	private void mount(Slot slot, int index, Entity vehicle, SpellData data) {
		if (slot.entity != null) {
			Entity passenger = slot.entity.getEntity();
			// Not spawned yet, because of the effect's delay.
			if (passenger == null) return;
			if (passenger.isValid() && vehicle.equals(passenger.getVehicle())) return;

			// Dismounted: death, change of world, another plugin...
			slot.entity.remove();
		}

		slot.reset();

		slot.entity = effect.playEntityEffect(vehicle.getLocation(), data);
		if (slot.entity == null) return;

		Motion motion = settings.motions().get(index);
		slot.entity.accept(passenger -> {
			// The transformation is relative to the entity's rotation: keep it facing the same way for every spawn.
			passenger.setRotation(0, 0);

			if (!vehicle.isValid() || !vehicle.addPassenger(passenger)) {
				passenger.remove();
				return;
			}

			switch (settings.visibleTo()) {
				case OWNER -> {
					passenger.setVisibleByDefault(false);
					if (vehicle instanceof Player player) player.showEntity(SpellEngine.getInstance(), passenger);
				}
				case OTHERS -> {
					if (vehicle instanceof Player player) player.hideEntity(SpellEngine.getInstance(), passenger);
				}
				case EVERYONE -> {}
			}

			if (motion.item() != null && passenger instanceof ItemDisplay itemDisplay)
				itemDisplay.setItemStack(motion.item().clone());
			if (motion.block() != null && passenger instanceof BlockDisplay blockDisplay)
				blockDisplay.setBlock(motion.block());

			if (!(passenger instanceof Display display)) return;

			// The mount moves the display itself: its own spin or animate-to would fight it (frames go on).
			DisplayAnimation.stopMotion(display);
			slot.base = display.getTransformation();
			slot.baseBrightness = display.getBrightness();
			if (display instanceof TextDisplay text) slot.baseOpacity = text.getTextOpacity() & 0xFF;

			if (!settings.glowColors().isEmpty()) display.setGlowing(true);

			slot.spawnTicks = ticks;
		});
	}

	private void animate(Slot slot, int index, Vehicle vehicle) {
		if (slot.entity == null || slot.base == null) return;
		if (!(slot.entity.getEntity() instanceof Display display)) return;

		Frame frame = new Frame(ticks, slot.orbitAngle, slot.spinAngle, settings.appearSize(ticks - slot.spawnTicks));
		Transformation transformation = settings.compute(slot.base, index, frame, vehicle);

		if (!transformation.equals(slot.last)) {
			// The first position is set at once, the next ones are interpolated by the client until the next update.
			display.setInterpolationDelay(0);
			display.setInterpolationDuration(slot.last == null ? 0 : interval);
			display.setTransformation(transformation);

			slot.last = transformation;
		}

		// Set on each update, so that a text with variables follows them when the options are evaluated again.
		Motion motion = settings.motions().get(index);
		if (motion.text() != null && display instanceof TextDisplay text && !motion.text().equals(text.text()))
			text.text(motion.text());

		animateLight(slot, display, index);
	}

	/**
	 * Brightness, opacity and glow color: the client does not interpolate them, they change at each update.
	 */
	private void animateLight(Slot slot, Display display, int index) {
		if (settings.hasOscillation(OscillationType.BRIGHTNESS)) {
			int block = slot.baseBrightness == null ? 15 : slot.baseBrightness.getBlockLight();
			int sky = slot.baseBrightness == null ? 15 : slot.baseBrightness.getSkyLight();
			int change = Math.round(settings.oscillation(OscillationType.BRIGHTNESS, index, ticks));

			Display.Brightness brightness = new Display.Brightness(Math.clamp(block + change, 0, 15),
				Math.clamp(sky + change, 0, 15));
			if (!brightness.equals(display.getBrightness())) display.setBrightness(brightness);
		}

		if (display instanceof TextDisplay text && settings.hasOscillation(OscillationType.OPACITY)) {
			int change = Math.round(settings.oscillation(OscillationType.OPACITY, index, ticks));
			byte opacity = (byte) Math.clamp(slot.baseOpacity + change, 0, 255);
			if (text.getTextOpacity() != opacity) text.setTextOpacity(opacity);
		}

		Color color = settings.glowColor(index, ticks);
		if (color != null && !Objects.equals(color, display.getGlowColorOverride())) display.setGlowColorOverride(color);
	}

	/**
	 * Hides every entity: the display entities shrink away one after the other with the disappear animation, if
	 * any, and the others are removed at once. They are spawned again, with the appear animation, on the next
	 * {@link #update(Entity, SpellData)}.
	 * @param vehicle the buffed entity, {@code null} if it is gone
	 */
	public void end(Entity vehicle) {
		for (int i = 0; i < slots.size(); i++) {
			disappear(slots.get(i), i, (long) settings.disappearDelayStep() * i, vehicle);
		}

		shown = false;
	}

	private void disappear(Slot slot, int index, long delay, Entity vehicle) {
		if (slot.entity == null) return;

		int duration = settings.disappearDuration();
		boolean animate = duration > 0 && lastVehicle != null && vehicle != null && vehicle.isValid()
			&& !SpellEngine.isUnloading();

		if (!animate || slot.base == null || !(slot.entity.getEntity() instanceof Display display)) {
			slot.entity.remove();
			slot.entity = null;
			slot.reset();
			return;
		}

		Transformation shrunk = settings.compute(slot.base, index,
			new Frame(ticks, slot.orbitAngle, slot.spinAngle, 0), lastVehicle);

		Runnable shrink = () -> {
			display.setInterpolationDelay(0);
			display.setInterpolationDuration(duration);
			display.setTransformation(shrunk);
		};

		fading.add(display);
		if (delay <= 0) shrink.run();
		else MagicScheduler.runLater(shrink, delay);

		MagicScheduler.runLater(() -> {
			fading.remove(display);
			display.remove();
		}, delay + duration);

		slot.entity = null;
		slot.reset();
	}

	/**
	 * Removes every mounted entity at once. They are spawned again on the next {@link #update(Entity, SpellData)}.
	 */
	public void remove() {
		for (Slot slot : slots) {
			if (slot.entity != null) slot.entity.remove();
			slot.entity = null;
			slot.reset();
		}

		shown = false;
	}

	/**
	 * Removes the entities still playing their disappear animation. Called when SpellEngine unloads.
	 */
	public static void removeFading() {
		fading.forEach(Entity::remove);
		fading.clear();
	}

	private static class Slot {

		private DelayableEntity<Entity> entity;

		/** The transformation the display entity was spawned with. */
		private Transformation base;

		/** The last transformation sent, {@code null} before the first one. */
		private Transformation last;

		private Display.Brightness baseBrightness;
		private int baseOpacity = 255;

		/** When the entity was spawned, in ticks since the effect started. */
		private long spawnTicks;

		/** Degrees travelled on the orbit and turned on itself: kept when the entity is spawned again. */
		private float orbitAngle;
		private float spinAngle;

		private void reset() {
			base = null;
			last = null;
			baseBrightness = null;
			baseOpacity = 255;
		}

	}

}
