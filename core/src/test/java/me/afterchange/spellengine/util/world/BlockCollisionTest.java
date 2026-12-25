package me.afterchange.spellengine.util.world;

import org.junit.jupiter.api.Test;

import org.bukkit.util.BoundingBox;

import static org.junit.jupiter.api.Assertions.*;

class BlockCollisionTest {

	private static final BoundingBox BLOCK = new BoundingBox(0, 64, 0, 1, 65, 1);

	private static boolean pointCollides(double x, double y, double z) {
		return BlockUtils.collides(BLOCK, new BoundingBox(x, y, z, x, y, z));
	}

	@Test
	void aPointInTheBlockCollides() {
		assertTrue(pointCollides(0.5, 64.5, 0.5));
	}

	@Test
	void aPointOnTheLimitBelongsToTheBlockThatStartsThere() {
		assertTrue(pointCollides(0.5, 64, 0.5));
		assertTrue(pointCollides(0, 64.5, 0));
	}

	@Test
	void aPointFlyingOnTopOfTheBlockDoesNotCollide() {
		assertFalse(pointCollides(0.5, 65, 0.5));
		assertFalse(pointCollides(1, 64.5, 0.5));
	}

	@Test
	void aBoxWithASizeOnlyCollidesWhenItGetsIn() {
		assertFalse(BlockUtils.collides(BLOCK, new BoundingBox(0, 65, 0, 1, 66, 1)));
		assertFalse(BlockUtils.collides(BLOCK, new BoundingBox(0, 63, 0, 1, 64, 1)));
		assertTrue(BlockUtils.collides(BLOCK, new BoundingBox(0, 64.9, 0, 1, 66, 1)));
	}

}
