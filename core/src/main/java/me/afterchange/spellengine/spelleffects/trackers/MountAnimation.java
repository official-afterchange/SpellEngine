package me.afterchange.spellengine.spelleffects.trackers;

import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.random.RandomGenerator;
import java.util.concurrent.ThreadLocalRandom;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.Component;

import org.bukkit.Color;
import org.bukkit.Bukkit;
import org.bukkit.util.Vector;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.text.ColorUtil;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigReaderUtil;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * The {@code mount} options of an effect played with {@code mount-entity: true}: how many entities ride the buffed
 * entity, who sees them, and how display entities among them are placed and animated around the point where
 * passengers sit.
 * <p>
 * Display entities are moved through their transformation, with interpolation, so the client animates them smoothly
 * between two updates of the effect.
 */
public class MountAnimation {

	public enum Anchor {

		/** The point where passengers sit, above the head. */
		HEAD,
		/** The eyes of the buffed entity. */
		EYES,
		/** Half the height of the buffed entity below {@link #HEAD}. */
		CENTER,
		/** The height of the buffed entity below {@link #HEAD}, close to its feet. */
		FEET

	}

	public enum Layout {

		/** Spread around the orbit, {@code orbit.angle-step} apart. */
		CIRCLE,
		/** Spread evenly on a sphere around the pivot. */
		SPHERE

	}

	public enum Follow {

		/** The axes are the world's. */
		NONE,
		/** The animation turns with the body. */
		BODY,
		/** The animation turns with the head. */
		HEAD

	}

	public enum Visibility {

		EVERYONE,
		/** Only the buffed player. */
		OWNER,
		/** Everyone but the buffed player. */
		OTHERS

	}

	public enum AppearanceOrder {

		/** The first entity takes the first appearance, the second the second one, and so on. */
		CYCLE,
		RANDOM

	}

	public enum WhenInactive {

		/** The entities stop moving until the modifiers pass again. */
		FREEZE,
		/** The entities disappear, and appear again when the modifiers pass. */
		HIDE,
		/** The entities keep moving as if the modifiers passed. */
		CONTINUE

	}

	public enum OscillationType {

		/** Moves the entity back and forth along the axis, by up to {@code amplitude} blocks. */
		POSITION,
		/** Rotates the entity back and forth around the axis, by up to {@code amplitude} degrees. */
		ROTATION,
		/** Grows and shrinks the entity, by up to {@code amplitude} times its size. */
		SCALE,
		/** Moves the entity away from and closer to the pivot, by up to {@code amplitude} blocks. */
		RADIUS,
		/** Changes the light level of the display, by up to {@code amplitude} levels. */
		BRIGHTNESS,
		/** Changes the opacity of a text display's text, by up to {@code amplitude}, out of 255. */
		OPACITY

	}

	private static final Vector UP = new Vector(0, 1, 0);
	private static final Vector ONE = new Vector(1, 1, 1);

	/** Angle between two points of a spiral spreading points evenly on a sphere. */
	private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));

	private final ConfigData<Integer> count;

	private final ConfigData<Visibility> visibleTo;

	private final ConfigData<Anchor> anchor;
	private final ConfigData<Layout> layout;

	private final ConfigData<Follow> follow;
	private final ConfigData<Boolean> followPitch;

	private final ConfigData<Vector> offset;
	private final ConfigData<Float> offsetVariation;
	private final ConfigData<Vector> pivot;
	private final ConfigData<Float> scaleVariation;

	private final ConfigData<Integer> appearDuration;
	private final ConfigData<Integer> disappearDuration;
	private final ConfigData<Integer> appearDelayStep;
	private final ConfigData<Integer> disappearDelayStep;

	private final ConfigData<WhenInactive> whenInactive;
	private final ConfigData<Integer> duration;
	private final ConfigData<Integer> refreshInterval;

	private final ConfigData<Integer> rampUp;
	private final ConfigData<Float> sprintSpeedMultiplier;
	private final ConfigData<Float> sneakSpeedMultiplier;

	private final ConfigData<Vector> orbitAxis;
	private final ConfigData<Float> orbitSpeed;
	private final ConfigData<Float> orbitStartAngle;
	private final ConfigData<Float> orbitAngleStep;
	private final ConfigData<Boolean> orbitRotateEntity;
	private final ConfigData<Boolean> orbitRandomAxis;
	private final ConfigData<Float> orbitSpeedVariation;
	private final ConfigData<Vector> orbitStretch;
	private final ConfigData<Float> orbitExpandSpeed;
	private final ConfigData<Float> orbitMaxRadius;

	private final ConfigData<Vector> spinAxis;
	private final ConfigData<Float> spinSpeed;
	private final ConfigData<Boolean> spinRandomAxis;
	private final ConfigData<Float> spinSpeedVariation;

	private final List<OscillationConfig> oscillations = new ArrayList<>();

	private final List<ItemStack> items = new ArrayList<>();
	private final List<BlockData> blocks = new ArrayList<>();
	private final List<ConfigData<Component>> texts = new ArrayList<>();
	private final ConfigData<AppearanceOrder> appearanceOrder;

	private final List<Color> glowColors = new ArrayList<>();
	private final ConfigData<Integer> glowColorPeriod;
	private final ConfigData<Integer> glowColorStep;

	public MountAnimation(ConfigurationSection config) {
		count = ConfigDataUtil.getInteger(config, "count", 1);

		visibleTo = ConfigDataUtil.getEnum(config, "visible-to", Visibility.class, Visibility.EVERYONE);

		anchor = ConfigDataUtil.getEnum(config, "anchor", Anchor.class, Anchor.HEAD);
		layout = ConfigDataUtil.getEnum(config, "layout", Layout.class, Layout.CIRCLE);

		follow = ConfigDataUtil.getEnum(config, "follow", Follow.class, Follow.NONE);
		followPitch = ConfigDataUtil.getBoolean(config, "follow-pitch", false);

		offset = ConfigDataUtil.getVector(config, "offset", new Vector());
		offsetVariation = ConfigDataUtil.getFloat(config, "offset-variation", 0);
		pivot = ConfigDataUtil.getVector(config, "pivot", new Vector());
		scaleVariation = ConfigDataUtil.getFloat(config, "scale-variation", 0);

		appearDuration = ConfigDataUtil.getInteger(config, "appear-duration", 0);
		disappearDuration = ConfigDataUtil.getInteger(config, "disappear-duration", 0);
		appearDelayStep = ConfigDataUtil.getInteger(config, "appear-delay-step", 0);
		disappearDelayStep = ConfigDataUtil.getInteger(config, "disappear-delay-step", 0);

		whenInactive = ConfigDataUtil.getEnum(config, "when-inactive", WhenInactive.class, WhenInactive.FREEZE);
		duration = ConfigDataUtil.getInteger(config, "duration", 100);
		refreshInterval = ConfigDataUtil.getInteger(config, "refresh-interval", 0);

		rampUp = ConfigDataUtil.getInteger(config, "ramp-up", 0);
		sprintSpeedMultiplier = ConfigDataUtil.getFloat(config, "sprint-speed-multiplier", 1);
		sneakSpeedMultiplier = ConfigDataUtil.getFloat(config, "sneak-speed-multiplier", 1);

		orbitAxis = ConfigDataUtil.getVector(config, "orbit.axis", UP);
		orbitSpeed = ConfigDataUtil.getFloat(config, "orbit.speed", 0);
		orbitStartAngle = ConfigDataUtil.getFloat(config, "orbit.start-angle", 0);
		orbitAngleStep = ConfigDataUtil.getFloat(config, "orbit.angle-step");
		orbitRotateEntity = ConfigDataUtil.getBoolean(config, "orbit.rotate-entity", true);
		orbitRandomAxis = ConfigDataUtil.getBoolean(config, "orbit.random-axis", false);
		orbitSpeedVariation = ConfigDataUtil.getFloat(config, "orbit.speed-variation", 0);
		orbitStretch = ConfigDataUtil.getVector(config, "orbit.stretch", ONE);
		orbitExpandSpeed = ConfigDataUtil.getFloat(config, "orbit.expand-speed", 0);
		orbitMaxRadius = ConfigDataUtil.getFloat(config, "orbit.max-radius", 0);

		spinAxis = ConfigDataUtil.getVector(config, "spin.axis", UP);
		spinSpeed = ConfigDataUtil.getFloat(config, "spin.speed", 0);
		spinRandomAxis = ConfigDataUtil.getBoolean(config, "spin.random-axis", false);
		spinSpeedVariation = ConfigDataUtil.getFloat(config, "spin.speed-variation", 0);

		for (Object object : config.getList("oscillations", new ArrayList<>())) {
			if (!(object instanceof Map<?, ?> map)) continue;
			oscillations.add(new OscillationConfig(ConfigReaderUtil.mapToSection(map)));
		}

		for (String value : config.getStringList("items")) {
			ItemStack item = ConfigDataUtil.parseItem(value);
			if (item == null) SpellEngine.error("Invalid item '" + value + "' in the mount options of an effect.");
			else items.add(item);
		}

		for (String value : config.getStringList("blocks")) {
			try {
				blocks.add(Bukkit.createBlockData(value.trim().toLowerCase(Locale.ROOT)));
			} catch (IllegalArgumentException e) {
				SpellEngine.error("Invalid block '" + value + "' in the mount options of an effect.");
			}
		}

		for (String value : config.getStringList("texts")) texts.add(ConfigDataUtil.getComponent(value));

		appearanceOrder = ConfigDataUtil.getEnum(config, "appearance-order", AppearanceOrder.class, AppearanceOrder.CYCLE);

		for (String value : config.getStringList("glow-colors")) {
			Color color = ColorUtil.getColorFromARGHexString(value, false);
			if (color == null) SpellEngine.error("Invalid glow color '" + value + "' in the mount options of an effect.");
			else glowColors.add(color);
		}

		glowColorPeriod = ConfigDataUtil.getInteger(config, "glow-color-period", 40);
		glowColorStep = ConfigDataUtil.getInteger(config, "glow-color-step", 0);
	}

	/**
	 * Evaluates the options, with new random values.
	 */
	public Settings resolve(SpellData data) {
		return resolve(data, ThreadLocalRandom.current());
	}

	/**
	 * Evaluates the options. Random values are drawn here, once per entity, from {@code random}: evaluating the
	 * options again with a generator seeded the same way gives each entity the same random values.
	 */
	public Settings resolve(SpellData data, RandomGenerator random) {
		int count = Math.max(1, this.count.get(data));

		Float angleStep = orbitAngleStep.get(data);
		if (angleStep == null) angleStep = 360f / count;

		Vector3f offset = toVector(this.offset.get(data), new Vector3f());
		Vector3f pivot = toVector(this.pivot.get(data), new Vector3f());
		Vector3f arm = new Vector3f(offset).sub(pivot);
		float radius = arm.length();

		float offsetVariation = Math.abs(this.offsetVariation.get(data));
		float scaleVariation = Math.abs(this.scaleVariation.get(data));
		Layout layout = this.layout.get(data);

		Vector3f orbitAxis = toAxis(this.orbitAxis.get(data));
		float orbitSpeed = this.orbitSpeed.get(data);
		float orbitStartAngle = this.orbitStartAngle.get(data);
		boolean orbitRandomAxis = this.orbitRandomAxis.get(data);
		float orbitSpeedVariation = Math.abs(this.orbitSpeedVariation.get(data));

		Vector3f spinAxis = toAxis(this.spinAxis.get(data));
		float spinSpeed = this.spinSpeed.get(data);
		boolean spinRandomAxis = this.spinRandomAxis.get(data);
		float spinSpeedVariation = Math.abs(this.spinSpeedVariation.get(data));

		List<Oscillation> oscillations = new ArrayList<>();
		List<OscillationPhase> phases = new ArrayList<>();
		for (OscillationConfig config : this.oscillations) {
			oscillations.add(config.resolve(data));
			phases.add(config.resolvePhase(data));
		}

		AppearanceOrder order = appearanceOrder.get(data);

		List<Motion> motions = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Vector3f entityOrbitAxis = orbitAxis;
			Vector3f entityArm = new Vector3f(arm);
			float entityStartAngle = orbitStartAngle + angleStep * i;

			if (orbitRandomAxis) {
				// The distance to the pivot is kept, on a circle around the new axis.
				entityOrbitAxis = randomAxis(random);
				entityArm = perpendicular(entityOrbitAxis).mul(radius);
				entityStartAngle = random.nextFloat(360);
			} else if (layout == Layout.SPHERE) {
				entityArm = spherePoint(i, count).mul(radius);
				entityStartAngle = orbitStartAngle;
			}

			if (offsetVariation > 0)
				entityArm.add(randomAxis(random).mul(offsetVariation * (float) Math.cbrt(random.nextDouble())));

			List<Float> entityPhases = new ArrayList<>();
			for (OscillationPhase phase : phases) entityPhases.add(phase.of(i, random));

			motions.add(new Motion(
				entityOrbitAxis,
				entityArm,
				vary(orbitSpeed, orbitSpeedVariation, random),
				entityStartAngle,
				spinRandomAxis ? randomAxis(random) : spinAxis,
				vary(spinSpeed, spinSpeedVariation, random),
				Math.max(0, vary(1, scaleVariation, random)),
				List.copyOf(entityPhases),
				pick(items, i, order, random),
				pick(blocks, i, order, random),
				resolveText(pick(texts, i, order, random), data)
			));
		}

		int glowColorPeriod = this.glowColorPeriod.get(data);
		if (glowColorPeriod <= 0) glowColorPeriod = 40;

		return new Settings(
			visibleTo.get(data),
			anchor.get(data),
			follow.get(data),
			followPitch.get(data),
			pivot,
			orbitRotateEntity.get(data),
			toVector(orbitStretch.get(data), new Vector3f(1, 1, 1)),
			orbitExpandSpeed.get(data),
			Math.max(0, orbitMaxRadius.get(data)),
			Math.max(0, appearDuration.get(data)),
			Math.max(0, disappearDuration.get(data)),
			Math.max(0, appearDelayStep.get(data)),
			Math.max(0, disappearDelayStep.get(data)),
			whenInactive.get(data),
			Math.max(1, duration.get(data)),
			Math.max(0, refreshInterval.get(data)),
			Math.max(0, rampUp.get(data)),
			sprintSpeedMultiplier.get(data),
			sneakSpeedMultiplier.get(data),
			List.copyOf(glowColors),
			glowColorPeriod,
			glowColorStep.get(data),
			List.copyOf(motions),
			List.copyOf(oscillations)
		);
	}

	@Nullable
	private static Component resolveText(@Nullable ConfigData<Component> text, SpellData data) {
		return text == null ? null : text.get(data);
	}

	@Nullable
	private static <T> T pick(List<T> values, int index, AppearanceOrder order, RandomGenerator random) {
		if (values.isEmpty()) return null;
		if (order == AppearanceOrder.RANDOM) return values.get(random.nextInt(values.size()));
		return values.get(index % values.size());
	}

	private static float vary(float value, float variation, RandomGenerator random) {
		if (variation == 0) return value;
		return value + random.nextFloat(-variation, variation);
	}

	/**
	 * A direction picked uniformly on the sphere.
	 */
	private static Vector3f randomAxis(RandomGenerator random) {
		float y = random.nextFloat(-1, 1);
		double angle = random.nextDouble(2 * Math.PI);
		float radius = (float) Math.sqrt(1 - y * y);
		return new Vector3f((float) Math.cos(angle) * radius, y, (float) Math.sin(angle) * radius);
	}

	/**
	 * The direction of the {@code index}-th of {@code count} points spread evenly on a sphere (Fibonacci sphere).
	 */
	private static Vector3f spherePoint(int index, int count) {
		if (count == 1) return new Vector3f(1, 0, 0);

		float y = 1 - 2 * (index + 0.5f) / count;
		float radius = (float) Math.sqrt(1 - y * y);
		double angle = GOLDEN_ANGLE * index;
		return new Vector3f((float) Math.cos(angle) * radius, y, (float) Math.sin(angle) * radius);
	}

	/**
	 * A unit vector perpendicular to the given unit axis.
	 */
	private static Vector3f perpendicular(Vector3f axis) {
		Vector3f other = Math.abs(axis.y) < 0.9f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0);
		return axis.cross(other, new Vector3f()).normalize();
	}

	private static Vector3f toVector(Vector vector, Vector3f def) {
		return vector == null ? def : vector.toVector3f();
	}

	private static Vector3f toAxis(Vector vector) {
		if (vector == null || vector.lengthSquared() == 0) return new Vector3f(0, 1, 0);
		return vector.toVector3f().normalize();
	}

	private static class OscillationConfig {

		private final ConfigData<OscillationType> type;
		private final ConfigData<Vector> axis;
		private final ConfigData<Float> amplitude;
		private final ConfigData<Float> period;
		private final ConfigData<Float> phase;
		private final ConfigData<Float> phaseStep;
		private final ConfigData<Float> phaseVariation;

		private OscillationConfig(ConfigurationSection config) {
			type = ConfigDataUtil.getEnum(config, "type", OscillationType.class, OscillationType.POSITION);
			axis = ConfigDataUtil.getVector(config, "axis", UP);
			amplitude = ConfigDataUtil.getFloat(config, "amplitude", 0);
			period = ConfigDataUtil.getFloat(config, "period", 40);
			phase = ConfigDataUtil.getFloat(config, "phase", 0);
			phaseStep = ConfigDataUtil.getFloat(config, "phase-step", 0);
			phaseVariation = ConfigDataUtil.getFloat(config, "phase-variation", 0);
		}

		private Oscillation resolve(SpellData data) {
			float period = this.period.get(data);
			if (period <= 0) period = 40;

			return new Oscillation(type.get(data), toAxis(axis.get(data)), amplitude.get(data), period);
		}

		private OscillationPhase resolvePhase(SpellData data) {
			return new OscillationPhase(phase.get(data), phaseStep.get(data), Math.abs(phaseVariation.get(data)));
		}

	}

	private record OscillationPhase(float phase, float step, float variation) {

		private float of(int index, RandomGenerator random) {
			return vary(phase + step * index, variation, random);
		}

	}

	/**
	 * A sine wave.
	 * @param period ticks for a full wave
	 */
	public record Oscillation(OscillationType type, Vector3f axis, float amplitude, float period) {

		/**
		 * @param phase start of the wave, in degrees
		 */
		public float value(long ticks, float phase) {
			double angle = 2 * Math.PI * ticks / period + Math.toRadians(phase);
			return (float) (amplitude * Math.sin(angle));
		}

	}

	/**
	 * What one mounted entity does, with its random values drawn.
	 * @param orbitAxis axis it orbits around the pivot
	 * @param arm its position relative to the pivot, before the orbit turns it
	 * @param orbitSpeed degrees per second
	 * @param orbitStartAngle degrees
	 * @param spinAxis axis it spins around
	 * @param spinSpeed degrees per second
	 * @param scale size factor, from {@code scale-variation}
	 * @param phases start of each oscillation, in degrees, in the order of the oscillations
	 * @param item item it shows if it is an item display, {@code null} to keep the entity data's
	 * @param block block it shows if it is a block display, {@code null} to keep the entity data's
	 * @param text text it shows if it is a text display, {@code null} to keep the entity data's
	 */
	public record Motion(Vector3f orbitAxis, Vector3f arm, float orbitSpeed, float orbitStartAngle,
	                     Vector3f spinAxis, float spinSpeed, float scale, List<Float> phases,
	                     @Nullable ItemStack item, @Nullable BlockData block, @Nullable Component text) {

		public Motion(Vector3f orbitAxis, Vector3f arm, float orbitSpeed, float orbitStartAngle, Vector3f spinAxis,
		              float spinSpeed) {
			this(orbitAxis, arm, orbitSpeed, orbitStartAngle, spinAxis, spinSpeed, 1, List.of(), null, null, null);
		}

	}

	/**
	 * The state of the buffed entity at an update.
	 * @param bodyYaw yaw of its body
	 * @param headYaw yaw of its head
	 * @param pitch pitch of its head, positive when looking down
	 * @param height its height
	 * @param eyeHeight height of its eyes above its feet
	 */
	public record Vehicle(float bodyYaw, float headYaw, float pitch, float height, float eyeHeight, boolean sprinting,
	                      boolean sneaking) {

		public static Vehicle still(float height, float eyeHeight) {
			return new Vehicle(0, 0, 0, height, eyeHeight, false, false);
		}

	}

	/**
	 * The progress of one mounted entity at an update.
	 * @param ticks ticks since the effect started
	 * @param orbitAngle degrees it travelled on its orbit since the effect started
	 * @param spinAngle degrees it turned on itself since the effect started
	 * @param size from {@code 0} (hidden) to {@code 1}, for the appear and disappear animations
	 */
	public record Frame(long ticks, float orbitAngle, float spinAngle, float size) {

	}

	/**
	 * The options of one effect, evaluated.
	 * @param appearDelayStep ticks between the appearance of two entities
	 * @param disappearDelayStep ticks between the disappearance of two entities
	 * @param duration ticks the entities stay when the effect is not played on the buff position
	 * @param refreshInterval ticks between two evaluations of the options, {@code 0} to evaluate them once
	 * @param motions what each mounted entity does, one per entity
	 */
	public record Settings(Visibility visibleTo, Anchor anchor, Follow follow, boolean followPitch, Vector3f pivot,
	                       boolean orbitRotateEntity, Vector3f orbitStretch, float orbitExpandSpeed,
	                       float orbitMaxRadius, int appearDuration, int disappearDuration, int appearDelayStep,
	                       int disappearDelayStep, WhenInactive whenInactive, int duration, int refreshInterval, int rampUp,
	                       float sprintSpeedMultiplier, float sneakSpeedMultiplier,
	                       List<Color> glowColors, int glowColorPeriod, int glowColorStep,
	                       List<Motion> motions, List<Oscillation> oscillations) {

		public int count() {
			return motions.size();
		}

		/**
		 * The factor applied to the orbit and spin speeds: the ramp up at the start, and the sprint and sneak
		 * multipliers.
		 */
		public float speedFactor(long ticks, Vehicle vehicle) {
			float factor = rampUp > 0 ? Math.min(1, (float) ticks / rampUp) : 1;
			if (vehicle.sprinting()) factor *= sprintSpeedMultiplier;
			if (vehicle.sneaking()) factor *= sneakSpeedMultiplier;
			return factor;
		}

		/**
		 * The size of an entity, {@code ticks} after it was spawned, during its appear animation.
		 */
		public float appearSize(long ticks) {
			if (appearDuration <= 0) return 1;
			return Math.clamp((float) ticks / appearDuration, 0, 1);
		}

		/**
		 * The transformation of a mounted display entity at an update.
		 * <p>
		 * The entity's own transformation from its entity data is kept and applied first, so that a translation
		 * used to center a block display still centers it once it rotates and scales.
		 * @param base the transformation the display entity was spawned with
		 * @param index the position of the entity among the mounted entities, from {@code 0}
		 */
		public Transformation compute(Transformation base, int index, Frame frame, Vehicle vehicle) {
			Motion motion = motions.get(index);
			float seconds = frame.ticks() / 20f;

			float[] values = new float[oscillations.size()];
			for (int i = 0; i < values.length; i++) {
				float phase = i < motion.phases().size() ? motion.phases().get(i) : 0;
				values[i] = oscillations.get(i).value(frame.ticks(), phase);
			}

			// Distance to the pivot.
			Vector3f arm = new Vector3f(motion.arm());
			float radius = arm.length();
			if (radius > 0) {
				float newRadius = radius + orbitExpandSpeed * seconds;
				if (orbitMaxRadius > 0) newRadius = Math.min(newRadius, orbitMaxRadius);

				for (int i = 0; i < values.length; i++)
					if (oscillations.get(i).type() == OscillationType.RADIUS) newRadius += values[i];

				arm.mul(Math.max(0, newRadius) / radius);
			}

			Quaternionf orbit = new Quaternionf().rotateAxis(
				(float) Math.toRadians(motion.orbitStartAngle() + frame.orbitAngle()), motion.orbitAxis());

			Vector3f position = arm.rotate(orbit).mul(orbitStretch).add(pivot);

			Quaternionf rotation = orbitRotateEntity ? new Quaternionf(orbit) : new Quaternionf();
			rotation.rotateAxis((float) Math.toRadians(frame.spinAngle()), motion.spinAxis());

			float scale = motion.scale() * frame.size();
			float scaleWave = 1;
			for (int i = 0; i < values.length; i++) {
				Oscillation oscillation = oscillations.get(i);
				float value = values[i];

				switch (oscillation.type()) {
					case POSITION -> position.add(new Vector3f(oscillation.axis()).mul(value));
					case ROTATION -> rotation.rotateAxis((float) Math.toRadians(value), oscillation.axis());
					case SCALE -> scaleWave += value;
					default -> {}
				}
			}
			scale *= Math.max(0, scaleWave);

			float eyes = -(vehicle.height() - vehicle.eyeHeight());
			switch (anchor) {
				case EYES -> position.y += eyes;
				case CENTER -> position.y -= vehicle.height() / 2;
				case FEET -> position.y -= vehicle.height();
				case HEAD -> {}
			}

			if (follow != Follow.NONE) {
				if (followPitch) {
					// Tilts around the eyes, like the head does. Looking down is a positive pitch, which turns +Z
					// towards -Y: a counterclockwise rotation around +X.
					Quaternionf tilt = new Quaternionf().rotateX((float) Math.toRadians(vehicle.pitch()));
					Vector3f eyePoint = new Vector3f(0, eyes, 0);
					position.sub(eyePoint).rotate(tilt).add(eyePoint);
					rotation.premul(tilt);
				}

				// Minecraft's yaw turns clockwise seen from above, JOML's rotations counterclockwise.
				float yaw = follow == Follow.HEAD ? vehicle.headYaw() : vehicle.bodyYaw();
				Quaternionf turn = new Quaternionf().rotateY((float) Math.toRadians(-yaw));
				position.rotate(turn);
				rotation.premul(turn);
			}

			Vector3f translation = new Vector3f(base.getTranslation()).mul(scale).rotate(rotation).add(position);
			Quaternionf leftRotation = new Quaternionf(rotation).mul(base.getLeftRotation());
			Vector3f scaleVector = new Vector3f(base.getScale()).mul(scale);

			return new Transformation(translation, leftRotation, scaleVector, new Quaternionf(base.getRightRotation()));
		}

		/**
		 * The sum of the oscillations of a type, for an entity at an update.
		 */
		public float oscillation(OscillationType type, int index, long ticks) {
			Motion motion = motions.get(index);

			float sum = 0;
			for (int i = 0; i < oscillations.size(); i++) {
				Oscillation oscillation = oscillations.get(i);
				if (oscillation.type() != type) continue;

				float phase = i < motion.phases().size() ? motion.phases().get(i) : 0;
				sum += oscillation.value(ticks, phase);
			}

			return sum;
		}

		public boolean hasOscillation(OscillationType type) {
			for (Oscillation oscillation : oscillations)
				if (oscillation.type() == type) return true;

			return false;
		}

		/**
		 * The glow color of an entity at an update, blended between the two closest {@code glow-colors}.
		 * @return {@code null} without {@code glow-colors}
		 */
		@Nullable
		public Color glowColor(int index, long ticks) {
			if (glowColors.isEmpty()) return null;
			if (glowColors.size() == 1) return glowColors.getFirst();

			// Position in the list, going back to the first color after the last one.
			double position = (double) (ticks + (long) glowColorStep * index) / glowColorPeriod;
			position = position - Math.floor(position / glowColors.size()) * glowColors.size();

			int from = (int) position;
			int to = (from + 1) % glowColors.size();
			double t = position - from;

			Color a = glowColors.get(from);
			Color b = glowColors.get(to);
			return Color.fromARGB(
				blend(a.getAlpha(), b.getAlpha(), t),
				blend(a.getRed(), b.getRed(), t),
				blend(a.getGreen(), b.getGreen(), t),
				blend(a.getBlue(), b.getBlue(), t)
			);
		}

		private static int blend(int from, int to, double t) {
			return (int) Math.round(from + (to - from) * t);
		}

	}

}
