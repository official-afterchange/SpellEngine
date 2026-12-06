package me.afterchange.spellengine.spelleffects;

import java.util.List;
import java.util.Random;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.junit.jupiter.api.Test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Frame;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Motion;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Anchor;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Follow;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Vehicle;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Settings;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.Visibility;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.WhenInactive;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation.OscillationType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Positions computed for display entities mounted with {@code mount-entity}.
 */
class MountAnimationTest extends SpellEngineTestBase {

	private static final float EPSILON = 1e-4f;

	private static final Vehicle STILL = Vehicle.still(1.8f, 1.62f);

	private static final Transformation IDENTITY = new Transformation(new Vector3f(), new Quaternionf(),
		new Vector3f(1, 1, 1), new Quaternionf());

	private static Settings settings(String yaml) {
		YamlConfiguration config = new YamlConfiguration();
		try {
			config.loadFromString(yaml);
		} catch (InvalidConfigurationException e) {
			throw new IllegalArgumentException(e);
		}
		return new MountAnimation(config).resolve(SpellData.NULL);
	}

	private static Frame frame(long ticks) {
		return new Frame(ticks, 0, 0, 1);
	}

	private static Vector3f position(Settings settings, int index, Frame frame, Vehicle vehicle) {
		return settings.compute(IDENTITY, index, frame, vehicle).getTranslation();
	}

	private static Vector3f position(Settings settings, int index, long ticks) {
		return position(settings, index, frame(ticks), STILL);
	}

	private static void assertVector(float x, float y, float z, Vector3f actual) {
		assertEquals(x, actual.x, EPSILON, "x of " + actual);
		assertEquals(y, actual.y, EPSILON, "y of " + actual);
		assertEquals(z, actual.z, EPSILON, "z of " + actual);
	}

	@Test
	void staticOffsetIsTheTranslation() {
		assertVector(0, 0.5f, 0, position(settings("offset: \"0,0.5,0\""), 0, 100));
	}

	@Test
	void orbitTurnsTheOffsetAroundThePivot() {
		// Counterclockwise around +Y: after a quarter turn, +X goes to -Z.
		Settings settings = settings("offset: \"2,0,0\"\npivot: \"1,0,0\"");
		assertVector(2, 0, 0, position(settings, 0, new Frame(0, 0, 0, 1), STILL));
		assertVector(1, 0, -1, position(settings, 0, new Frame(0, 90, 0, 1), STILL));
	}

	@Test
	void entitiesAreSpreadWithTheAngleStep() {
		Settings settings = settings("count: 2\noffset: \"1,0,0\"");
		assertVector(1, 0, 0, position(settings, 0, 0));
		assertVector(-1, 0, 0, position(settings, 1, 0));
	}

	@Test
	void sphereLayoutKeepsTheRadiusAndSpreadsHeights() {
		Settings settings = settings("count: 10\nlayout: sphere\noffset: \"2,0,0\"");

		float minY = Float.MAX_VALUE;
		float maxY = -Float.MAX_VALUE;
		for (int i = 0; i < 10; i++) {
			Vector3f position = position(settings, i, 0);
			assertEquals(2, position.length(), EPSILON);
			minY = Math.min(minY, position.y);
			maxY = Math.max(maxY, position.y);
		}

		assertTrue(minY < -1.5f && maxY > 1.5f, "points cover the sphere from bottom to top");
	}

	@Test
	void positionOscillationFollowsASineWave() {
		Settings settings = settings("""
			oscillations:
			  - type: position
			    amplitude: 0.5
			    period: 40
			""");
		assertVector(0, 0, 0, position(settings, 0, 0));
		assertVector(0, 0.5f, 0, position(settings, 0, 10));
		assertVector(0, -0.5f, 0, position(settings, 0, 30));
	}

	@Test
	void phaseStepShiftsEachEntity() {
		Settings settings = settings("""
			count: 2
			orbit:
			  angle-step: 0
			oscillations:
			  - amplitude: 1
			    period: 40
			    phase-step: 90
			""");
		assertEquals(0, position(settings, 0, 0).y, EPSILON);
		assertEquals(1, position(settings, 1, 0).y, EPSILON);
	}

	@Test
	void scaleOscillationScalesTheEntity() {
		Settings settings = settings("""
			oscillations:
			  - type: scale
			    amplitude: 0.5
			    phase: 90
			""");
		assertVector(1.5f, 1.5f, 1.5f, settings.compute(IDENTITY, 0, frame(0), STILL).getScale());
	}

	@Test
	void radiusOscillationMovesAwayFromThePivot() {
		Settings settings = settings("""
			offset: "1,0,0"
			oscillations:
			  - type: radius
			    amplitude: 0.5
			    phase: 90
			""");
		assertVector(1.5f, 0, 0, position(settings, 0, 0));
	}

	@Test
	void orbitExpandsUpToTheMaxRadius() {
		Settings settings = settings("""
			offset: "1,0,0"
			orbit:
			  expand-speed: 1
			  max-radius: 2.5
			""");
		assertVector(2, 0, 0, position(settings, 0, 20));
		assertVector(2.5f, 0, 0, position(settings, 0, 200));
	}

	@Test
	void stretchMakesAnEllipse() {
		Settings settings = settings("offset: \"2,0,0\"\norbit:\n  stretch: \"1,1,0.5\"");
		assertVector(0, 0, -1, position(settings, 0, new Frame(0, 90, 0, 1), STILL));
	}

	@Test
	void anchorsMoveDownFromTheHead() {
		Vehicle vehicle = Vehicle.still(1.8f, 1.6f);
		assertVector(0, -1.8f, 0, position(settings("anchor: feet"), 0, frame(0), vehicle));
		assertVector(0, -0.9f, 0, position(settings("anchor: center"), 0, frame(0), vehicle));
		assertVector(0, -0.2f, 0, position(settings("anchor: eyes"), 0, frame(0), vehicle));
	}

	@Test
	void followTurnsWithTheBodyOrTheHead() {
		// Yaw 0 faces +Z (south) and yaw 90 faces -X (west): an offset in front of the player follows.
		Vehicle vehicle = new Vehicle(90, 180, 0, 1.8f, 1.62f, false, false);
		assertVector(0, 0, 1, position(settings("offset: \"0,0,1\""), 0, frame(0), vehicle));
		assertVector(-1, 0, 0, position(settings("offset: \"0,0,1\"\nfollow: body"), 0, frame(0), vehicle));
		assertVector(0, 0, -1, position(settings("offset: \"0,0,1\"\nfollow: head"), 0, frame(0), vehicle));
	}

	@Test
	void followPitchTiltsAroundTheEyes() {
		// Looking straight down: a point in front of the eyes goes below them.
		Vehicle vehicle = new Vehicle(0, 0, 90, 1.8f, 1.6f, false, false);
		Settings settings = settings("anchor: eyes\noffset: \"0,0,1\"\nfollow: head\nfollow-pitch: true");
		assertVector(0, -1.2f, 0, position(settings, 0, frame(0), vehicle));
	}

	@Test
	void centeringTranslationRotatesWithTheEntity() {
		// A block display centered with a translation of -0.5 keeps its center on the pivot when it spins.
		Transformation centered = new Transformation(new Vector3f(-0.5f, -0.5f, -0.5f), new Quaternionf(),
			new Vector3f(1, 1, 1), new Quaternionf());

		Transformation transformation = settings("").compute(centered, 0, new Frame(0, 0, 90, 1), STILL);
		Vector3f center = new Vector3f(0.5f, 0.5f, 0.5f)
			.rotate(transformation.getLeftRotation())
			.add(transformation.getTranslation());
		assertVector(0, 0, 0, center);
	}

	@Test
	void sizeScalesTheEntityForAppearAndDisappear() {
		Settings settings = settings("appear-duration: 10");
		assertEquals(0, settings.appearSize(0), EPSILON);
		assertEquals(0.5f, settings.appearSize(5), EPSILON);
		assertEquals(1, settings.appearSize(50), EPSILON);
		assertVector(0, 0, 0, settings.compute(IDENTITY, 0, new Frame(0, 0, 0, 0), STILL).getScale());
		assertEquals(1, settings("").appearSize(0), EPSILON);
	}

	@Test
	void speedFactorRampsUpAndFollowsSprintAndSneak() {
		Settings settings = settings("ramp-up: 40\nsprint-speed-multiplier: 2\nsneak-speed-multiplier: 0.5");
		assertEquals(0.5f, settings.speedFactor(20, STILL), EPSILON);
		assertEquals(1, settings.speedFactor(100, STILL), EPSILON);
		assertEquals(2, settings.speedFactor(100, new Vehicle(0, 0, 0, 1.8f, 1.62f, true, false)), EPSILON);
		assertEquals(0.5f, settings.speedFactor(100, new Vehicle(0, 0, 0, 1.5f, 1.27f, false, true)), EPSILON);
	}

	@Test
	void randomValuesStayInTheirRanges() {
		Settings settings = settings("""
			count: 20
			offset: "1.5,0,0"
			scale-variation: 0.3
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
			assertEquals(1, motion.scale(), 0.3f + EPSILON);

			for (int angle = 0; angle < 360; angle += 37)
				assertEquals(1.5f, position(settings, i, new Frame(0, angle, 0, 1), STILL).length(), EPSILON);
		}
	}

	@Test
	void offsetVariationStaysWithinItsRadius() {
		Settings settings = settings("count: 30\noffset: \"0,0,0\"\noffset-variation: 0.4");
		for (int i = 0; i < settings.count(); i++)
			assertTrue(position(settings, i, 0).length() <= 0.4f + EPSILON);
	}

	@Test
	void glowColorsBlendFromOneToTheNext() {
		Settings settings = settings("""
			glow-colors: ["FFFF0000", "FF0000FF"]
			glow-color-period: 20
			""");
		assertEquals(Color.fromARGB(255, 255, 0, 0), settings.glowColor(0, 0));
		assertEquals(Color.fromARGB(255, 128, 0, 128), settings.glowColor(0, 10));
		assertEquals(Color.fromARGB(255, 0, 0, 255), settings.glowColor(0, 20));
		assertEquals(Color.fromARGB(255, 255, 0, 0), settings.glowColor(0, 40));
		assertNull(settings("").glowColor(0, 0));
	}

	@Test
	void lightOscillationsAreSummedPerType() {
		Settings settings = settings("""
			oscillations:
			  - type: brightness
			    amplitude: 5
			    phase: 90
			  - type: opacity
			    amplitude: 100
			    phase: 90
			""");
		assertTrue(settings.hasOscillation(OscillationType.BRIGHTNESS));
		assertEquals(5, settings.oscillation(OscillationType.BRIGHTNESS, 0, 0), EPSILON);
		assertEquals(100, settings.oscillation(OscillationType.OPACITY, 0, 0), EPSILON);
		assertFalse(settings.hasOscillation(OscillationType.RADIUS));
	}

	@Test
	void blocksAreGivenInTurn() {
		Settings settings = settings("count: 3\nblocks: [black_concrete, gray_concrete]");
		assertEquals(Material.BLACK_CONCRETE, settings.motions().get(0).block().getMaterial());
		assertEquals(Material.GRAY_CONCRETE, settings.motions().get(1).block().getMaterial());
		assertEquals(Material.BLACK_CONCRETE, settings.motions().get(2).block().getMaterial());
		assertNull(settings("").motions().getFirst().block());
	}

	@Test
	void sameSeedGivesTheSameRandomValues() throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString("""
			count: 5
			offset: "1,0,0"
			offset-variation: 0.5
			scale-variation: 0.5
			orbit:
			  random-axis: true
			  speed-variation: 30
			""");
		MountAnimation animation = new MountAnimation(config);

		Settings first = animation.resolve(SpellData.NULL, new Random(42));
		Settings again = animation.resolve(SpellData.NULL, new Random(42));
		for (int i = 0; i < 5; i++) {
			Motion a = first.motions().get(i);
			Motion b = again.motions().get(i);
			assertEquals(a.orbitAxis(), b.orbitAxis());
			assertEquals(a.arm(), b.arm());
			assertEquals(a.orbitSpeed(), b.orbitSpeed());
			assertEquals(a.scale(), b.scale());
		}
	}

	@Test
	void textsAreGivenInTurn() {
		Settings settings = settings("count: 2\ntexts: [\"<red>A\", \"B\"]");
		assertEquals(Component.text("A", NamedTextColor.RED), settings.motions().get(0).text());
		assertEquals(Component.text("B"), settings.motions().get(1).text());
	}

	@Test
	void timingOptionsAreRead() {
		Settings settings = settings("""
			when-inactive: hide
			appear-delay-step: 3
			disappear-delay-step: 2
			refresh-interval: 10
			""");
		assertEquals(WhenInactive.HIDE, settings.whenInactive());
		assertEquals(3, settings.appearDelayStep());
		assertEquals(2, settings.disappearDelayStep());
		assertEquals(10, settings.refreshInterval());
		assertEquals(WhenInactive.FREEZE, settings("").whenInactive());
	}

	@Test
	void optionsAreReadFromTheConfig() {
		Settings settings = settings("""
			count: 4
			anchor: feet
			visible-to: others
			follow: head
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
		assertEquals(Visibility.OTHERS, settings.visibleTo());
		assertEquals(Follow.HEAD, settings.follow());
		assertEquals(90, settings.motions().get(1).orbitStartAngle(), EPSILON);
		assertEquals(45, settings.motions().get(0).orbitSpeed(), EPSILON);
		assertEquals(OscillationType.ROTATION, settings.oscillations().getFirst().type());
		assertEquals(List.of(), settings.glowColors());
	}

}
