package me.afterchange.spellengine.spelleffects.trackers;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.bukkit.util.Vector;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.ConfigReaderUtil;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * The {@code mount} options of an effect played with {@code mount-entity: true}: how many entities ride the buffed
 * entity, and how display entities among them are placed and animated around the point where passengers sit.
 * <p>
 * Display entities are moved through their transformation, with interpolation, so the client animates them smoothly
 * between two updates of the effect.
 */
public class MountAnimation {

	public enum Anchor {

		/** The point where passengers sit, above the head. */
		HEAD,
		/** Half the height of the buffed entity below {@link #HEAD}. */
		CENTER,
		/** The height of the buffed entity below {@link #HEAD}, close to its feet. */
		FEET

	}

	public enum OscillationType {

		/** Moves the entity back and forth along the axis, by up to {@code amplitude} blocks. */
		POSITION,
		/** Rotates the entity back and forth around the axis, by up to {@code amplitude} degrees. */
		ROTATION,
		/** Grows and shrinks the entity, by up to {@code amplitude} times its size. */
		SCALE

	}

	private static final Vector UP = new Vector(0, 1, 0);

	private final ConfigData<Integer> count;

	private final ConfigData<Boolean> hideFromOwner;
	private final ConfigData<Boolean> followYaw;

	private final ConfigData<Anchor> anchor;

	private final ConfigData<Vector> offset;
	private final ConfigData<Vector> pivot;

	private final ConfigData<Vector> orbitAxis;
	private final ConfigData<Float> orbitSpeed;
	private final ConfigData<Float> orbitStartAngle;
	private final ConfigData<Float> orbitAngleStep;
	private final ConfigData<Boolean> orbitRotateEntity;
	private final ConfigData<Boolean> orbitRandomAxis;
	private final ConfigData<Float> orbitSpeedVariation;

	private final ConfigData<Vector> spinAxis;
	private final ConfigData<Float> spinSpeed;
	private final ConfigData<Boolean> spinRandomAxis;
	private final ConfigData<Float> spinSpeedVariation;

	private final List<OscillationConfig> oscillations = new ArrayList<>();

	public MountAnimation(ConfigurationSection config) {
		count = ConfigDataUtil.getInteger(config, "count", 1);

		hideFromOwner = ConfigDataUtil.getBoolean(config, "hide-from-owner", false);
		followYaw = ConfigDataUtil.getBoolean(config, "follow-yaw", false);

		anchor = ConfigDataUtil.getEnum(config, "anchor", Anchor.class, Anchor.HEAD);

		offset = ConfigDataUtil.getVector(config, "offset", new Vector());
		pivot = ConfigDataUtil.getVector(config, "pivot", new Vector());

		orbitAxis = ConfigDataUtil.getVector(config, "orbit.axis", UP);
		orbitSpeed = ConfigDataUtil.getFloat(config, "orbit.speed", 0);
		orbitStartAngle = ConfigDataUtil.getFloat(config, "orbit.start-angle", 0);
		orbitAngleStep = ConfigDataUtil.getFloat(config, "orbit.angle-step");
		orbitRotateEntity = ConfigDataUtil.getBoolean(config, "orbit.rotate-entity", true);
		orbitRandomAxis = ConfigDataUtil.getBoolean(config, "orbit.random-axis", false);
		orbitSpeedVariation = ConfigDataUtil.getFloat(config, "orbit.speed-variation", 0);

		spinAxis = ConfigDataUtil.getVector(config, "spin.axis", UP);
		spinSpeed = ConfigDataUtil.getFloat(config, "spin.speed", 0);
		spinRandomAxis = ConfigDataUtil.getBoolean(config, "spin.random-axis", false);
		spinSpeedVariation = ConfigDataUtil.getFloat(config, "spin.speed-variation", 0);

		for (Object object : config.getList("oscillations", new ArrayList<>())) {
			if (!(object instanceof Map<?, ?> map)) continue;
			oscillations.add(new OscillationConfig(ConfigReaderUtil.mapToSection(map)));
		}
	}

	/**
	 * Evaluates the options once, when the effect starts. Random axes and speeds are drawn here, once per entity.
	 */
	public Settings resolve(SpellData data) {
		int count = Math.max(1, this.count.get(data));

		Float angleStep = orbitAngleStep.get(data);
		if (angleStep == null) angleStep = 360f / count;

		Vector3f offset = toVector(this.offset.get(data), new Vector3f());
		Vector3f pivot = toVector(this.pivot.get(data), new Vector3f());
		Vector3f arm = new Vector3f(offset).sub(pivot);

		Vector3f orbitAxis = toAxis(this.orbitAxis.get(data));
		float orbitSpeed = this.orbitSpeed.get(data);
		float orbitStartAngle = this.orbitStartAngle.get(data);
		boolean orbitRandomAxis = this.orbitRandomAxis.get(data);
		float orbitSpeedVariation = Math.abs(this.orbitSpeedVariation.get(data));

		Vector3f spinAxis = toAxis(this.spinAxis.get(data));
		float spinSpeed = this.spinSpeed.get(data);
		boolean spinRandomAxis = this.spinRandomAxis.get(data);
		float spinSpeedVariation = Math.abs(this.spinSpeedVariation.get(data));

		ThreadLocalRandom random = ThreadLocalRandom.current();

		List<Motion> motions = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Vector3f entityOrbitAxis = orbitAxis;
			Vector3f entityArm = arm;
			float entityStartAngle = orbitStartAngle + angleStep * i;

			if (orbitRandomAxis) {
				// The distance to the pivot is kept, on a circle around the new axis.
				entityOrbitAxis = randomAxis(random);
				entityArm = perpendicular(entityOrbitAxis).mul(arm.length());
				entityStartAngle = random.nextFloat(360);
			}

			motions.add(new Motion(
				entityOrbitAxis,
				entityArm,
				vary(orbitSpeed, orbitSpeedVariation, random),
				entityStartAngle,
				spinRandomAxis ? randomAxis(random) : spinAxis,
				vary(spinSpeed, spinSpeedVariation, random)
			));
		}

		List<Oscillation> oscillations = new ArrayList<>();
		for (OscillationConfig config : this.oscillations) oscillations.add(config.resolve(data));

		return new Settings(
			hideFromOwner.get(data),
			followYaw.get(data),
			anchor.get(data),
			pivot,
			orbitRotateEntity.get(data),
			List.copyOf(motions),
			List.copyOf(oscillations)
		);
	}

	private static float vary(float value, float variation, ThreadLocalRandom random) {
		if (variation == 0) return value;
		return value + random.nextFloat(-variation, variation);
	}

	/**
	 * A direction picked uniformly on the sphere.
	 */
	private static Vector3f randomAxis(ThreadLocalRandom random) {
		float y = random.nextFloat(-1, 1);
		double angle = random.nextDouble(2 * Math.PI);
		float radius = (float) Math.sqrt(1 - y * y);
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

		private OscillationConfig(ConfigurationSection config) {
			type = ConfigDataUtil.getEnum(config, "type", OscillationType.class, OscillationType.POSITION);
			axis = ConfigDataUtil.getVector(config, "axis", UP);
			amplitude = ConfigDataUtil.getFloat(config, "amplitude", 0);
			period = ConfigDataUtil.getFloat(config, "period", 40);
			phase = ConfigDataUtil.getFloat(config, "phase", 0);
			phaseStep = ConfigDataUtil.getFloat(config, "phase-step", 0);
		}

		private Oscillation resolve(SpellData data) {
			float period = this.period.get(data);
			if (period <= 0) period = 40;

			return new Oscillation(type.get(data), toAxis(axis.get(data)), amplitude.get(data), period,
				phase.get(data), phaseStep.get(data));
		}

	}

	/**
	 * A sine wave.
	 * @param period ticks for a full wave
	 * @param phase start of the wave, in degrees
	 * @param phaseStep added to the phase for each mounted entity after the first, in degrees
	 */
	public record Oscillation(OscillationType type, Vector3f axis, float amplitude, float period, float phase,
	                          float phaseStep) {

		private float value(int index, long ticks) {
			double angle = 2 * Math.PI * ticks / period + Math.toRadians(phase + phaseStep * index);
			return (float) (amplitude * Math.sin(angle));
		}

	}

	/**
	 * The motion of one mounted entity.
	 * @param orbitAxis axis it orbits around the pivot
	 * @param arm its position relative to the pivot, before the orbit turns it
	 * @param orbitSpeed degrees per second
	 * @param orbitStartAngle degrees
	 * @param spinAxis axis it spins around
	 * @param spinSpeed degrees per second
	 */
	public record Motion(Vector3f orbitAxis, Vector3f arm, float orbitSpeed, float orbitStartAngle,
	                     Vector3f spinAxis, float spinSpeed) {

	}

	/**
	 * The options of one effect, evaluated.
	 * @param motions the motion of each mounted entity, one per entity
	 */
	public record Settings(boolean hideFromOwner, boolean followYaw, Anchor anchor, Vector3f pivot,
	                       boolean orbitRotateEntity, List<Motion> motions, List<Oscillation> oscillations) {

		public int count() {
			return motions.size();
		}

		/**
		 * The transformation of a mounted display entity at a moment of the effect.
		 * <p>
		 * The entity's own transformation from its entity data is kept and applied first, so that a translation
		 * used to center a block display still centers it once it rotates and scales.
		 * @param base the transformation the display entity was spawned with
		 * @param index the position of the entity among the mounted entities, from {@code 0}
		 * @param ticks ticks since the effect started
		 * @param yaw yaw of the buffed entity's body, used with {@code follow-yaw}
		 * @param height height of the buffed entity, used by the anchor
		 */
		public Transformation compute(Transformation base, int index, long ticks, float yaw, float height) {
			float seconds = ticks / 20f;
			Motion motion = motions.get(index);

			Quaternionf orbit = new Quaternionf().rotateAxis(
				(float) Math.toRadians(motion.orbitStartAngle() + motion.orbitSpeed() * seconds), motion.orbitAxis());

			Vector3f position = new Vector3f(motion.arm()).rotate(orbit).add(pivot);

			Quaternionf rotation = orbitRotateEntity ? new Quaternionf(orbit) : new Quaternionf();
			rotation.rotateAxis((float) Math.toRadians(motion.spinSpeed() * seconds), motion.spinAxis());

			float scale = 1;
			for (Oscillation oscillation : oscillations) {
				float value = oscillation.value(index, ticks);

				switch (oscillation.type()) {
					case POSITION -> position.add(new Vector3f(oscillation.axis()).mul(value));
					case ROTATION -> rotation.rotateAxis((float) Math.toRadians(value), oscillation.axis());
					case SCALE -> scale += value;
				}
			}

			switch (anchor) {
				case CENTER -> position.y -= height / 2;
				case FEET -> position.y -= height;
				case HEAD -> {}
			}

			if (followYaw) {
				// Minecraft's yaw turns clockwise seen from above, JOML's rotations counterclockwise.
				Quaternionf body = new Quaternionf().rotateY((float) Math.toRadians(-yaw));
				position.rotate(body);
				rotation.premul(body);
			}

			Vector3f translation = new Vector3f(base.getTranslation()).mul(scale).rotate(rotation).add(position);
			Quaternionf leftRotation = new Quaternionf(rotation).mul(base.getLeftRotation());
			Vector3f scaleVector = new Vector3f(base.getScale()).mul(scale);

			return new Transformation(translation, leftRotation, scaleVector, new Quaternionf(base.getRightRotation()));
		}

	}

}
