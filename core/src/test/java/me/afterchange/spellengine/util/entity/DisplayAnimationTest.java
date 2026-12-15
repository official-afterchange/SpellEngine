package me.afterchange.spellengine.util.entity;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.junit.jupiter.api.Test;

import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@code spin}, {@code animate-to} and {@code frames} of display entities.
 * <p>
 * The animations are played tick by tick here, not by the server's scheduler, and checked through the
 * transformation's translation and scale: the mock server splits a rotation between the left and right rotations.
 */
class DisplayAnimationTest extends SpellEngineTestBase {

	private static final String CUBE = """
		entity: block_display
		block: stone
		transformation:
		  scale: "0.2,0.2,0.2"
		  translation: "-0.1,-0.1,-0.1"
		""";

	private static final Vector3f CENTER = new Vector3f(0.5f);

	private Display display;

	private EntityData data(String yaml) throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);
		return new EntityData(config);
	}

	/**
	 * Spawns the cube without animations, and returns what plays the animations of {@code yaml} on it.
	 */
	private DisplayAnimation.Animator animate(String yaml) throws InvalidConfigurationException {
		display = (Display) data(CUBE).spawn(new Location(server.addSimpleWorld("display"), 0, 64, 0));

		String full = yaml.contains("block:") ? CUBE.replace("block: stone\n", "") + yaml : CUBE + yaml;
		DisplayAnimation animation = data(full).getAnimation();
		assertNotNull(animation);
		return animation.prepare(display, SpellData.NULL);
	}

	private static Vector3f place(Transformation t, Vector3f point) {
		Vector3f v = new Vector3f(point);
		t.getRightRotation().transform(v);
		v.mul(t.getScale());
		t.getLeftRotation().transform(v);
		return v.add(t.getTranslation());
	}

	private static void assertVector(Vector3f expected, Vector3f actual) {
		assertTrue(expected.distance(actual) < 1e-4f, "expected " + expected + " but was " + actual);
	}

	private static Transformation cube() {
		return new Transformation(new Vector3f(-0.1f), new Quaternionf(), new Vector3f(0.2f), new Quaternionf());
	}

	@Test
	void theSpinTurnsAroundThePivot() {
		Transformation turned = DisplayAnimation.compute(cube(), CENTER, null, true, 0, new Vector3f(0, 1, 0), 90);

		// The center of the block stays in place, the block turns by 90 degrees.
		assertVector(place(cube(), CENTER), place(turned, CENTER));
		assertTrue(new Quaternionf().rotationY((float) Math.toRadians(90)).equals(turned.getLeftRotation(), 1e-5f));
	}

	@Test
	void animateToScalesAroundThePivot() {
		Transformation base = new Transformation(new Vector3f(-0.13f), new Quaternionf(), new Vector3f(0.26f), new Quaternionf());
		Transformation target = new Transformation(new Vector3f(base.getTranslation()), new Quaternionf(), new Vector3f(0.02f), new Quaternionf());

		Transformation half = DisplayAnimation.compute(base, CENTER, target, true, 0.5f, null, 0);

		assertVector(new Vector3f(0.14f), half.getScale());
		assertVector(place(base, CENTER), place(half, CENTER));
	}

	@Test
	void anExplicitTargetTranslationIsKept() {
		Transformation base = new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1), new Quaternionf());
		Transformation target = new Transformation(new Vector3f(0, 2, 0), new Quaternionf(), new Vector3f(1), new Quaternionf());

		Transformation end = DisplayAnimation.compute(base, new Vector3f(), target, false, 1, null, 0);

		assertVector(new Vector3f(0, 2, 0), end.getTranslation());
	}

	@Test
	void aSpinningDisplayIsUpdatedEveryIntervalAndNeverEnds() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			spin:
			  speed: 200
			  axis: "0,1,0"
			  interval: 2
			""");

		assertFalse(animator.tick());
		// Sent toward its angle two ticks later (20 degrees), interpolated over those two ticks.
		Transformation expected = DisplayAnimation.compute(cube(), CENTER, null, true, 0, new Vector3f(0, 1, 0), 20);
		assertVector(expected.getTranslation(), display.getTransformation().getTranslation());
		assertVector(new Vector3f(0.2f), display.getTransformation().getScale());
		assertEquals(2, display.getInterpolationDuration());

		for (int i = 0; i < 100; i++) assertFalse(animator.tick());
	}

	@Test
	void theSpinStepIsShortenedWhenItWouldTurnTooFar() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			spin:
			  speed: 2000
			  axis: "0,1,0"
			  interval: 4
			""");

		animator.tick();
		// 2000 degrees per second: 400 in 4 ticks would turn the wrong way, 100 in one tick does not.
		assertEquals(1, display.getInterpolationDuration());
	}

	@Test
	void animateToReachesItsTargetOnceAndEnds() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			animate-to:
			  scale: 0.02
			  duration: 6
			""");

		assertTrue(animator.tick());
		assertVector(new Vector3f(0.02f), display.getTransformation().getScale());
		assertEquals(6, display.getInterpolationDuration());
		assertEquals(0, display.getInterpolationDelay());
		// The center of the block stays in place.
		assertVector(new Vector3f(-0.01f), display.getTransformation().getTranslation());
	}

	@Test
	void animateToWaitsForItsDelay() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			animate-to:
			  scale: 0.5
			  delay: 3
			""");

		assertFalse(animator.tick());
		assertFalse(animator.tick());
		assertVector(new Vector3f(0.2f), display.getTransformation().getScale());
		assertTrue(animator.tick());
		assertVector(new Vector3f(0.5f), display.getTransformation().getScale());
	}

	@Test
	void framesNumberTheBlockAndStopOnTheLast() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			block: "redstone_wire[power=%frame%]"
			frames:
			  count: 3
			  interval: 2
			  start: 5
			""");

		assertEquals("5", power());
		assertFalse(animator.tick());
		assertEquals("5", power());
		assertFalse(animator.tick());
		assertEquals("6", power());
		assertFalse(animator.tick());
		assertTrue(animator.tick());
		assertEquals("7", power());
	}

	@Test
	void framesCanLoop() throws InvalidConfigurationException {
		DisplayAnimation.Animator animator = animate("""
			block: "redstone_wire[power=%frame%]"
			frames:
			  count: 2
			  loop: true
			""");

		assertFalse(animator.tick());
		assertEquals("1", power());
		assertFalse(animator.tick());
		assertEquals("0", power());
		for (int i = 0; i < 50; i++) assertFalse(animator.tick());
	}

	@Test
	void aSingleFrameNeedsNoAnimation() throws InvalidConfigurationException {
		display = (Display) data(CUBE).spawn(new Location(server.addSimpleWorld("display"), 0, 64, 0));
		DisplayAnimation animation = data(CUBE.replace("block: stone", "block: \"redstone_wire[power=%frame%]\"") + """
			frames:
			  count: 1
			  digits: 2
			""").getAnimation();

		assertNotNull(animation);
		assertNull(animation.prepare(display, SpellData.NULL));
		// "power=00" is the block state 0.
		assertEquals("0", power());
	}

	@Test
	void displaysWithoutAnimationsHaveNone() throws InvalidConfigurationException {
		assertNull(data(CUBE).getAnimation());
	}

	private String power() {
		return ((BlockDisplay) display).getBlock().getAsString().replaceAll(".*power=(\\d+).*", "$1");
	}

}
