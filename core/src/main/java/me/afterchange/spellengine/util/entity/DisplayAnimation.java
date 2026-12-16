package me.afterchange.spellengine.util.entity;

import java.util.*;
import java.util.function.BiFunction;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Display;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.ConfigurationSection;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Animations of a display entity, played by the server after it spawns:
 * <ul>
 *     <li>{@code spin}: turns on itself, around its pivot, without end;</li>
 *     <li>{@code animate-to}: goes to another transformation (a scale, a rotation...) over a duration;</li>
 *     <li>{@code frames}: the item or block of an item or block display goes through numbered frames ({@code %frame%}).</li>
 * </ul>
 * The pivot ({@code pivot}, by default the center of the block of a block display and the origin otherwise) stays in
 * place while the display turns or is scaled.
 */
public final class DisplayAnimation {

	public static final String FRAME_PLACEHOLDER = "%frame%";

	// Turning more than this between two updates would make the client turn the other way.
	private static final float MAX_STEP_DEGREES = 170;

	private static final Map<UUID, Animator> RUNNING = new ConcurrentHashMap<>();

	private final ConfigData<Vector3f> pivot;

	// spin
	private final boolean spin;
	private final ConfigData<Float> spinSpeed;
	private final ConfigData<Float> spinSpeedVariation;
	private final ConfigData<Vector3f> spinAxis;
	private final ConfigData<Boolean> spinRandomAxis;
	private final ConfigData<Integer> spinInterval;

	// animate-to
	private final boolean animate;
	private final ConfigData<Vector3f> toTranslation;
	private final ConfigData<Vector3f> toScale;
	private final ConfigData<Quaternionf> toLeftRotation;
	private final ConfigData<Quaternionf> toRightRotation;
	private final ConfigData<Integer> animateDuration;
	private final ConfigData<Integer> animateDelay;

	// frames
	private final List<ItemStack> itemFrames = new ArrayList<>();
	private final List<BlockData> blockFrames = new ArrayList<>();
	private final ConfigData<Integer> frameInterval;
	private final ConfigData<Integer> frameDelay;
	private final ConfigData<Boolean> frameLoop;

	private DisplayAnimation(ConfigurationSection config,
							 BiFunction<ConfigurationSection, String, ConfigData<Vector3f>> vectors,
							 BiFunction<ConfigurationSection, String, ConfigData<Quaternionf>> rotations) {
		pivot = vectors.apply(config, "pivot");

		spin = config.isConfigurationSection("spin");
		spinSpeed = ConfigDataUtil.getFloat(config, "spin.speed", 180);
		spinSpeedVariation = ConfigDataUtil.getFloat(config, "spin.speed-variation", 0);
		spinAxis = vectors.apply(config, "spin.axis");
		spinRandomAxis = ConfigDataUtil.getBoolean(config, "spin.random-axis", false);
		spinInterval = ConfigDataUtil.getInteger(config, "spin.interval", 2);

		animate = config.isConfigurationSection("animate-to");
		toTranslation = vectors.apply(config, "animate-to.translation");
		toScale = config.isInt("animate-to.scale") || config.isDouble("animate-to.scale") ? uniform(config, "animate-to.scale")
			: vectors.apply(config, "animate-to.scale");
		toLeftRotation = rotations.apply(config, "animate-to.left-rotation");
		toRightRotation = rotations.apply(config, "animate-to.right-rotation");
		animateDuration = ConfigDataUtil.getInteger(config, "animate-to.duration", 10);
		animateDelay = ConfigDataUtil.getInteger(config, "animate-to.delay", 0);

		frameInterval = ConfigDataUtil.getInteger(config, "frames.interval", 1);
		frameDelay = ConfigDataUtil.getInteger(config, "frames.delay", 0);
		frameLoop = ConfigDataUtil.getBoolean(config, "frames.loop", false);
		if (config.isConfigurationSection("frames")) loadFrames(config);
	}

	/**
	 * The animations of an entity's configuration, or {@code null} if it has none.
	 */
	@Nullable
	static DisplayAnimation load(@NotNull ConfigurationSection config,
								 @NotNull BiFunction<ConfigurationSection, String, ConfigData<Vector3f>> vectors,
								 @NotNull BiFunction<ConfigurationSection, String, ConfigData<Quaternionf>> rotations) {
		if (!config.isConfigurationSection("spin") && !config.isConfigurationSection("animate-to") && !config.isConfigurationSection("frames"))
			return null;
		return new DisplayAnimation(config, vectors, rotations);
	}

	private static ConfigData<Vector3f> uniform(ConfigurationSection config, String path) {
		ConfigData<Float> value = ConfigDataUtil.getFloat(config, path);
		return data -> {
			Float v = value.get(data);
			return v == null ? null : new Vector3f(v, v, v);
		};
	}

	private void loadFrames(ConfigurationSection config) {
		int count = config.getInt("frames.count", 0);
		int start = config.getInt("frames.start", 0);
		int digits = config.getInt("frames.digits", 0);
		if (count <= 0) {
			MagicLog.error("'frames.count' of an entity must be at least 1.");
			return;
		}

		String item = config.getString("item");
		String block = config.getString("block");
		boolean itemFramed = item != null && item.contains(FRAME_PLACEHOLDER);
		boolean blockFramed = block != null && block.contains(FRAME_PLACEHOLDER);
		if (!itemFramed && !blockFramed) {
			MagicLog.error("An entity has 'frames' but its 'item' or 'block' has no '" + FRAME_PLACEHOLDER + "' to number.");
			return;
		}

		for (int i = 0; i < count; i++) {
			String number = digits > 0 ? String.format("%0" + digits + "d", start + i) : String.valueOf(start + i);
			if (itemFramed) {
				String value = item.replace(FRAME_PLACEHOLDER, number);
				ItemStack stack = ConfigDataUtil.parseItem(value);
				if (stack == null) MagicLog.error("Invalid item '" + value + "' in the frames of an entity.");
				itemFrames.add(stack);
			}
			if (blockFramed) {
				String value = block.replace(FRAME_PLACEHOLDER, number);
				BlockData blockData = null;
				try {
					blockData = Bukkit.createBlockData(value.trim().toLowerCase(Locale.ROOT));
				} catch (IllegalArgumentException e) {
					MagicLog.error("Invalid block '" + value + "' in the frames of an entity.");
				}
				blockFrames.add(blockData);
			}
		}
	}

	/**
	 * Stops the animations of an entity, such as when another effect takes over its transformation.
	 */
	public static void stop(@NotNull Entity entity) {
		Animator animator = RUNNING.remove(entity.getUniqueId());
		if (animator != null && animator.task != null) animator.task.cancel();
	}

	/**
	 * Stops the spin and animate-to of an entity whose transformation another effect drives (such as a mount),
	 * and keeps its frames.
	 */
	public static void stopMotion(@NotNull Entity entity) {
		Animator animator = RUNNING.get(entity.getUniqueId());
		if (animator != null) animator.motion = false;
	}

	/**
	 * Starts the animations on a display entity that was just spawned with its base transformation.
	 */
	void start(@NotNull Display display, @NotNull SpellData data) {
		stop(display);

		Animator animator = prepare(display, data);
		if (animator == null) return;

		RUNNING.put(display.getUniqueId(), animator);
		animator.task = display.getScheduler().runAtFixedRate(SpellEngine.getInstance(), animator, () -> RUNNING.remove(display.getUniqueId(), animator), 1, 1);
		if (animator.task == null) RUNNING.remove(display.getUniqueId(), animator);
	}

	/**
	 * Shows the first frame and returns what plays the rest, one tick at a time, or {@code null} if nothing is left.
	 */
	@Nullable
	Animator prepare(@NotNull Display display, @NotNull SpellData data) {
		Transformation base = display.getTransformation();
		Vector3f pivot = this.pivot.get(data);
		if (pivot == null) pivot = display instanceof BlockDisplay ? new Vector3f(0.5f, 0.5f, 0.5f) : new Vector3f();

		// spin
		float speed = 0;
		Vector3f axis = null;
		int step = 1;
		if (spin) {
			float variation = spinSpeedVariation.get(data);
			speed = spinSpeed.get(data) + (variation > 0 ? (float) ThreadLocalRandom.current().nextDouble(-variation, variation) : 0);
			axis = spinRandomAxis.get(data) ? randomAxis() : spinAxis.get(data);
			if (axis == null || axis.lengthSquared() == 0) axis = new Vector3f(0, 1, 0);
			axis.normalize();

			step = Math.max(spinInterval.get(data), 1);
			while (step > 1 && Math.abs(speed) * step / 20 > MAX_STEP_DEGREES) step--;
		}

		// animate-to
		Transformation target = null;
		int delay = 0, duration = 0;
		boolean keepPivot = true;
		if (animate) {
			Vector3f t = toTranslation.get(data);
			Vector3f s = toScale.get(data);
			Quaternionf l = toLeftRotation.get(data);
			Quaternionf r = toRightRotation.get(data);
			keepPivot = t == null;
			target = new Transformation(
				t != null ? t : new Vector3f(base.getTranslation()),
				l != null ? l : new Quaternionf(base.getLeftRotation()),
				s != null ? s : new Vector3f(base.getScale()),
				r != null ? r : new Quaternionf(base.getRightRotation())
			);
			// At least one tick after the spawn, so that the client starts from the base transformation.
			delay = Math.max(animateDelay.get(data), 1);
			duration = Math.max(animateDuration.get(data), 1);
		}

		// frames
		int frameInterval = Math.max(this.frameInterval.get(data), 1);
		int frameDelay = Math.max(this.frameDelay.get(data), 0);
		boolean loop = frameLoop.get(data);
		int frameCount = Math.max(itemFrames.size(), blockFrames.size());
		if (frameCount > 0 && frameDelay == 0) showFrame(display, 0);

		if (!spin && !animate && (frameCount == 0 || frameCount == 1 && frameDelay == 0)) return null;

		return new Animator(display, base, pivot, speed, axis, step, target, keepPivot, delay, duration,
			frameCount, frameInterval, frameDelay, loop);
	}

	private void showFrame(Display display, int index) {
		if (display instanceof ItemDisplay itemDisplay && index < itemFrames.size()) {
			ItemStack item = itemFrames.get(index);
			if (item != null) itemDisplay.setItemStack(item);
		}
		if (display instanceof BlockDisplay blockDisplay && index < blockFrames.size()) {
			BlockData block = blockFrames.get(index);
			if (block != null) blockDisplay.setBlock(block);
		}
	}

	private static Vector3f randomAxis() {
		ThreadLocalRandom random = ThreadLocalRandom.current();
		Vector3f axis;
		do {
			axis = new Vector3f((float) random.nextDouble(-1, 1), (float) random.nextDouble(-1, 1), (float) random.nextDouble(-1, 1));
		} while (axis.lengthSquared() > 1 || axis.lengthSquared() < 1e-4);
		return axis;
	}

	/**
	 * The transformation at a time: the base moved toward the target, turned by the spin, with the pivot kept in place.
	 */
	static Transformation compute(Transformation base, Vector3f pivot, @Nullable Transformation target, boolean keepPivot,
								  float progress, @Nullable Vector3f axis, float angleDegrees) {
		Vector3f translation = new Vector3f(base.getTranslation());
		Quaternionf left = new Quaternionf(base.getLeftRotation());
		Vector3f scale = new Vector3f(base.getScale());
		Quaternionf right = new Quaternionf(base.getRightRotation());

		if (target != null && progress > 0) {
			translation.lerp(target.getTranslation(), progress);
			left.slerp(target.getLeftRotation(), progress);
			scale.lerp(target.getScale(), progress);
			right.slerp(target.getRightRotation(), progress);
		}

		Quaternionf finalLeft = axis == null || angleDegrees == 0 ? left
			: new Quaternionf().rotationAxis((float) Math.toRadians(angleDegrees), axis.x, axis.y, axis.z).mul(left);

		// Where the pivot is: fixed, or carried by the target's translation.
		Vector3f anchor = keepPivot ? apply(base.getTranslation(), base.getLeftRotation(), base.getScale(), base.getRightRotation(), pivot)
			: apply(translation, left, scale, right, pivot);
		Vector3f moved = apply(new Vector3f(), finalLeft, scale, right, pivot);
		return new Transformation(anchor.sub(moved), finalLeft, scale, right);
	}

	private static Vector3f apply(Vector3f translation, Quaternionf left, Vector3f scale, Quaternionf right, Vector3f point) {
		Vector3f v = new Vector3f(point);
		right.transform(v);
		v.mul(scale);
		left.transform(v);
		return v.add(translation);
	}

	final class Animator implements java.util.function.Consumer<ScheduledTask> {

		private final Display display;
		private final Transformation base;
		private final Vector3f pivot;
		private final float speed;
		private final Vector3f axis;
		private final int step;
		private final Transformation target;
		private final boolean keepPivot;
		private final int delay, duration;
		private final int frameCount, frameInterval, frameDelay;
		private final boolean loop;

		private int ticks;
		private boolean motion = true;
		private ScheduledTask task;

		private Animator(Display display, Transformation base, Vector3f pivot, float speed, Vector3f axis, int step,
						 Transformation target, boolean keepPivot, int delay, int duration,
						 int frameCount, int frameInterval, int frameDelay, boolean loop) {
			this.display = display;
			this.base = base;
			this.pivot = pivot;
			this.speed = speed;
			this.axis = axis;
			this.step = step;
			this.target = target;
			this.keepPivot = keepPivot;
			this.delay = delay;
			this.duration = duration;
			this.frameCount = frameCount;
			this.frameInterval = frameInterval;
			this.frameDelay = frameDelay;
			this.loop = loop;
		}

		@Override
		public void accept(ScheduledTask task) {
			if (!tick()) return;
			task.cancel();
			RUNNING.remove(display.getUniqueId(), this);
		}

		/**
		 * Plays one tick.
		 * @return whether the animations are over
		 */
		boolean tick() {
			ticks++;
			boolean done = true;

			// frames
			if (frameCount > 0) {
				int elapsed = ticks - frameDelay;
				if (elapsed >= 0 && elapsed % frameInterval == 0) {
					int index = elapsed / frameInterval;
					if (loop) index %= frameCount;
					if (index < frameCount) showFrame(display, index);
				}
				if (loop || elapsed < (frameCount - 1) * frameInterval) done = false;
			}

			// spin, with animate-to: one update per step, that the client interpolates
			if (!motion) {
				// driven by another effect
			} else if (axis != null) {
				done = false;
				if ((ticks - 1) % step == 0) {
					int at = ticks - 1 + step;
					float progress = target == null ? 0 : Math.clamp((at - delay) / (float) duration, 0, 1);
					set(compute(base, pivot, target, keepPivot, progress, axis, speed * at / 20f), step);
				}
			} else if (target != null) {
				// animate-to alone: a single update, interpolated by the client over the duration
				if (ticks == delay) set(compute(base, pivot, target, keepPivot, 1, null, 0), duration);
				if (ticks < delay) done = false;
			}

			return done;
		}

		private void set(Transformation transformation, int interpolation) {
			display.setInterpolationDelay(0);
			display.setInterpolationDuration(interpolation);
			display.setTransformation(transformation);
		}

	}

}
