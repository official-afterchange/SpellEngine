package me.afterchange.spellengine.spelleffects;

import java.util.List;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.junit.jupiter.api.Test;

import org.bukkit.util.Transformation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Anchor;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Motion;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Settings;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Oscillation;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.OscillationType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Positions computed for display entities mounted with {@code mount-entity}.
 */
class MountAnimationTest extends SpellEngineTestBase {

	private static final float EPSILON = 1e-4f;

	private static final Vector3f UP = new Vector3f(0, 1, 0);

	private static final Transformation IDENTITY = new Transformation(new Vector3f(), new Quaternionf(),
		new Vector3f(1, 1, 1), new Quaternionf());

	private static Settings settings(Vector3f offset, Vector3f pivot, float orbitSpeed, boolean followYaw,
	                                 Anchor anchor, List<Oscillation> oscillations) {
		Motion motion = new Motion(UP, new Vector3f(offset).sub(pivot), orbitSpeed, 0, UP, 0);
		return new Settings(false, followYaw, anchor, pivot, true, List.of(motion), oscillations);
	}

	private static void assertVector(float x, float y, float z, Vector3f actual) {
		assertEquals(x, actual.x, EPSILON, "x of " + actual);
		assertEquals(y, actual.y, EPSILON, "y of " + actual);
		assertEquals(z, actual.z, EPSILON, "z of " + actual);
	}

	@Test
	void staticOffsetIsTheTranslation() {
		Settings settings = settings(new Vector3f(0, 0.5f, 0), new Vector3f(), 0, false, Anchor.HEAD, List.of());
		assertVector(0, 0.5f, 0, settings.compute(IDENTITY, 0, 100, 0, 1.8f).getTranslation());
	}

	@Test
	void orbitTurnsTheOffsetAroundThePivot() {
		// 90 degrees per second: a quarter turn after 20 ticks, counterclockwise around +Y, so +X goes to -Z.
		Settings settings = settings(new Vector3f(2, 0, 0), new Vector3f(1, 0, 0), 90, false, Anchor.HEAD, List.of());
		assertVector(2, 0, 0, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getTranslation());
		assertVector(1, 0, -1, settings.compute(IDENTITY, 0, 20, 0, 1.8f).getTranslation());
	}

	@Test
	void entitiesAreSpreadWithTheAngleStep() {
		Settings settings = settings("count: 2\noffset: \"1,0,0\"");
		assertVector(1, 0, 0, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getTranslation());
		assertVector(-1, 0, 0, settings.compute(IDENTITY, 1, 0, 0, 1.8f).getTranslation());
	}

	@Test
	void positionOscillationFollowsASineWave() {
		Oscillation bob = new Oscillation(OscillationType.POSITION, UP, 0.5f, 40, 0, 0);
		Settings settings = settings(new Vector3f(), new Vector3f(), 0, false, Anchor.HEAD, List.of(bob));
		assertVector(0, 0, 0, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getTranslation());
		assertVector(0, 0.5f, 0, settings.compute(IDENTITY, 0, 10, 0, 1.8f).getTranslation());
		assertVector(0, -0.5f, 0, settings.compute(IDENTITY, 0, 30, 0, 1.8f).getTranslation());
	}

	@Test
	void scaleOscillationScalesTheEntity() {
		Oscillation pulse = new Oscillation(OscillationType.SCALE, UP, 0.5f, 40, 90, 0);
		Settings settings = settings(new Vector3f(), new Vector3f(), 0, false, Anchor.HEAD, List.of(pulse));
		assertVector(1.5f, 1.5f, 1.5f, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getScale());
	}

	@Test
	void feetAnchorMovesDownByTheHeight() {
		Settings settings = settings(new Vector3f(), new Vector3f(), 0, false, Anchor.FEET, List.of());
		assertVector(0, -1.8f, 0, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getTranslation());
	}

	@Test
	void followYawTurnsTheOffsetWithTheBody() {
		// Yaw 0 faces +Z (south) and yaw 90 faces -X (west): an offset in front of the player follows.
		Settings settings = settings(new Vector3f(0, 0, 1), new Vector3f(), 0, true, Anchor.HEAD, List.of());
		assertVector(0, 0, 1, settings.compute(IDENTITY, 0, 0, 0, 1.8f).getTranslation());
		assertVector(-1, 0, 0, settings.compute(IDENTITY, 0, 0, 90, 1.8f).getTranslation());
	}

	@Test
	void centeringTranslationRotatesWithTheEntity() {
		// A block display centered with a translation of -0.5 keeps its center on the pivot when it spins.
		Transformation centered = new Transformation(new Vector3f(-0.5f, -0.5f, -0.5f), new Quaternionf(),
			new Vector3f(1, 1, 1), new Quaternionf());
		Settings settings = new Settings(false, false, Anchor.HEAD, new Vector3f(), true,
			List.of(new Motion(UP, new Vector3f(), 0, 0, UP, 90)), List.of());

		Transformation transformation = settings.compute(centered, 0, 20, 0, 1.8f);
		Vector3f center = new Vector3f(0.5f, 0.5f, 0.5f)
			.rotate(transformation.getLeftRotation())
			.add(transformation.getTranslation());
		assertVector(0, 0, 0, center);
	}

	private static Settings settings(String yaml) {
		YamlConfiguration config = new YamlConfiguration();
		try {
			config.loadFromString(yaml);
		} catch (InvalidConfigurationException e) {
			throw new IllegalArgumentException(e);
		}
		return new MountAnimation(config).resolve(SpellData.NULL);
	}

	@Test
	void randomOrbitAxesKeepTheDistanceToThePivot() {
		Settings settings = settings("""
			count: 20
			offset: "1.5,0,0"
			orbit:
			  speed: 120
			  random-axis: true
			  speed-variation: 40
			spin:
			  speed: 200
			  random-axis: true
			""");

		assertEquals(20, settings.count());
		for (int i = 0; i < settings.count(); i++) {
			Motion motion = settings.motions().get(i);
			assertEquals(1, motion.orbitAxis().length(), EPSILON);
			assertEquals(1, motion.spinAxis().length(), EPSILON);
			assertEquals(0, motion.arm().dot(motion.orbitAxis()), EPSILON, "the arm turns in the orbit's plane");
			assertEquals(120, motion.orbitSpeed(), 40 + EPSILON);

			for (long ticks = 0; ticks < 100; ticks += 7)
				assertEquals(1.5f, settings.compute(IDENTITY, i, ticks, 0, 1.8f).getTranslation().length(), EPSILON);
		}
	}

	@Test
	void optionsAreReadFromTheConfig() {
		Settings settings = settings("""
			count: 4
			anchor: feet
			offset: "1,0,0"
			orbit:
			  speed: 45
			oscillations:
			  - type: rotation
			    amplitude: 10
			    period: 20
			""");

		assertEquals(4, settings.count());
		assertEquals(Anchor.FEET, settings.anchor());
		assertEquals(90, settings.motions().get(1).orbitStartAngle(), EPSILON);
		assertEquals(45, settings.motions().get(0).orbitSpeed(), EPSILON);
		assertEquals(1, settings.oscillations().size());
		assertEquals(OscillationType.ROTATION, settings.oscillations().getFirst().type());
	}

}
