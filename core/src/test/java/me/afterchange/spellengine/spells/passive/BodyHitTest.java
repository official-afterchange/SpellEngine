package me.afterchange.spellengine.spells.passive;

import org.bukkit.util.Vector;
import org.bukkit.util.BoundingBox;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.spells.passive.util.BodyHit;
import me.afterchange.spellengine.spells.passive.util.BodyHit.Part;
import me.afterchange.spellengine.spells.passive.util.BodyHit.Direction;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Geometry of {@link BodyHit}: a standing player's box (0.6 x 1.8) centered on x = z = 0.
 * Yaw 0 faces south (+z): the entity's left is +x (east), its right -x (west).
 */
class BodyHitTest {

	private static final BoundingBox BOX = new BoundingBox(-0.3, 0, -0.3, 0.3, 1.8, 0.3);

	private static Part partFrom(Vector origin, Vector direction, float yaw) {
		return BodyHit.part(BOX, BodyHit.impactPoint(BOX, origin, direction), yaw);
	}

	@Test
	void frontHitAtChestHeightIsTheTorso() {
		Vector origin = new Vector(0, 1.1, 3);
		assertEquals(Part.TORSO, partFrom(origin, new Vector(0, 0, -1), 0));
		assertEquals(Direction.FRONT, BodyHit.direction(origin, 0));
	}

	@Test
	void topQuarterIsTheHead() {
		assertEquals(Part.HEAD, partFrom(new Vector(0, 1.6, 3), new Vector(0, 0, -1), 0));
		assertEquals(Part.TORSO, partFrom(new Vector(0, 1.3, 3), new Vector(0, 0, -1), 0));
	}

	@Test
	void legsAreSplitByTheEntitysOwnSides() {
		// Facing south, +x is the entity's left.
		assertEquals(Part.LEFT_LEG, partFrom(new Vector(0.15, 0.3, 3), new Vector(0, 0, -1), 0));
		assertEquals(Part.RIGHT_LEG, partFrom(new Vector(-0.15, 0.3, 3), new Vector(0, 0, -1), 0));
		// Facing north, the same points swap sides.
		assertEquals(Part.RIGHT_LEG, partFrom(new Vector(0.15, 0.3, -3), new Vector(0, 0, 1), 180));
	}

	@Test
	void outerHalvesOfTheMiddleAreTheArms() {
		assertEquals(Part.LEFT_ARM, partFrom(new Vector(0.25, 1.0, 3), new Vector(0, 0, -1), 0));
		assertEquals(Part.RIGHT_ARM, partFrom(new Vector(-0.25, 1.0, 3), new Vector(0, 0, -1), 0));
		assertEquals(Part.TORSO, partFrom(new Vector(0.1, 1.0, 3), new Vector(0, 0, -1), 0));
	}

	@Test
	void sideHitIsOnTheArmOfThatSide() {
		Vector fromEast = new Vector(3, 1.0, 0);
		assertEquals(Part.LEFT_ARM, partFrom(fromEast, new Vector(-1, 0, 0), 0));
		assertEquals(Direction.LEFT, BodyHit.direction(fromEast, 0));

		Vector fromWest = new Vector(-3, 1.0, 0);
		assertEquals(Part.RIGHT_ARM, partFrom(fromWest, new Vector(1, 0, 0), 0));
		assertEquals(Direction.RIGHT, BodyHit.direction(fromWest, 0));
	}

	@Test
	void directionFollowsTheYaw() {
		Vector fromWest = new Vector(-3, 1, 0);
		assertEquals(Direction.FRONT, BodyHit.direction(fromWest, 90));   // facing west
		assertEquals(Direction.BACK, BodyHit.direction(fromWest, -90));   // facing east
		assertEquals(Direction.BACK, BodyHit.direction(new Vector(0, 1, -3), 0));
		assertEquals(Direction.FRONT, BodyHit.direction(new Vector(0, 5, 0), 0), "straight above counts as front");
	}

	@Test
	void sectorsAreNinetyDegreesWide() {
		assertEquals(Direction.FRONT, BodyHit.direction(new Vector(0.9, 0, 1), 0));
		assertEquals(Direction.LEFT, BodyHit.direction(new Vector(1.1, 0, 1), 0));
		assertEquals(Direction.LEFT, BodyHit.direction(new Vector(1.1, 0, -1), 0));
		assertEquals(Direction.BACK, BodyHit.direction(new Vector(0.9, 0, -1), 0));
	}

	@Test
	void missedRayUsesTheClosestPoint() {
		Vector point = BodyHit.impactPoint(BOX, new Vector(0, 1.0, 3), new Vector(0, 0, 1));
		assertEquals(new Vector(0, 1.0, 0.3), point);
	}

	@Test
	void originInsideTheBoxIsTheImpact() {
		Vector inside = new Vector(0.1, 0.5, 0);
		assertEquals(inside, BodyHit.impactPoint(BOX, inside, new Vector(0, 0, 1)));
	}

	@Test
	void partKeysAreConfigNames() {
		assertEquals("left-arm", Part.LEFT_ARM.key());
		assertEquals("head", Part.HEAD.key());
		assertEquals("back", Direction.BACK.key());
	}

}
