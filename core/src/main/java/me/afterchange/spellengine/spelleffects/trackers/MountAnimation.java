package me.afterchange.spellengine.spelleffects.trackers;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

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

	private final ConfigData<Vector> spinAxis;
	private final ConfigData<Float> spinSpeed;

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

		spinAxis = ConfigDataUtil.getVector(config, "spin.axis", UP);
		spinSpeed = ConfigDataUtil.getFloat(config, "spin.speed", 0);

		for (Object object : config.getList("oscillations", new ArrayList<>())) {
			if (!(object instanceof Map<?, ?> map)) continue;
			oscillations.add(new OscillationConfig(ConfigReaderUtil.mapToSection(map)));
		}
	}

	/**
	 * Evaluates the options once, when the effect starts.
	 */
	public Settings resolve(SpellData data) {
		int count = Math.max(1, this.count.get(data));

		Float angleStep = orbitAngleStep.get(data);
		if (angleStep == null) angleStep = 360f / count;

		List<Oscillation> oscillations = new ArrayList<>();
		for (OscillationConfig config : this.oscillations) oscillations.add(config.resolve(data));

		return new Settings(
			count,
			hideFromOwner.get(data),
			followYaw.get(data),
			anchor.get(data),
			toVector(offset.get(data), new Vector3f()),
			toVector(pivot.get(data), new Vector3f()),
			toAxis(orbitAxis.get(data)),
			orbitSpeed.get(data),
			orbitStartAngle.get(data),
			angleStep,
			orbitRotateEntity.get(data),
			toAxis(spinAxis.get(data)),
			spinSpeed.get(data),
			List.copyOf(oscillations)
		);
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
	 * The options of one effect, evaluated.
	 * @param orbitSpeed degrees per second
	 * @param orbitAngleStep degrees between two mounted entities on the orbit
	 * @param spinSpeed degrees per second
	 */
	public record Settings(int count, boolean hideFromOwner, boolean followYaw, Anchor anchor,
	                       Vector3f offset, Vector3f pivot,
	                       Vector3f orbitAxis, float orbitSpeed, float orbitStartAngle, float orbitAngleStep,
	                       boolean orbitRotateEntity,
	                       Vector3f spinAxis, float spinSpeed,
	                       List<Oscillation> oscillations) {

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

			Quaternionf orbit = new Quaternionf().rotateAxis(
				(float) Math.toRadians(orbitStartAngle + orbitAngleStep * index + orbitSpeed * seconds), orbitAxis);

			Vector3f position = new Vector3f(offset).sub(pivot).rotate(orbit).add(pivot);

			Quaternionf rotation = orbitRotateEntity ? new Quaternionf(orbit) : new Quaternionf();
			rotation.rotateAxis((float) Math.toRadians(spinSpeed * seconds), spinAxis);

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
