package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that push, spin, explode or break blocks: forcebomb, forcetoss, rotate, tnt, bomb and zap.
 * <p>
 * SummonSpell is not covered: it checks the landing spot with Block.isPassable, which MockBukkit does not implement.
 */
class TargetedForceSpellsTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private PlayerMock caster;
	private World world;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			    helper-spell: true
			test-forcebomb:
			    spell-class: ".targeted.ForcebombSpell"
			    radius: 4
			    can-target: [nonplayers]
			test-forcetoss:
			    spell-class: ".targeted.ForcetossSpell"
			test-rotate:
			    spell-class: ".targeted.RotateSpell"
			    rotation-yaw: 90
			test-tnt:
			    spell-class: ".targeted.SpawnTntSpell"
			    fuse: 30
			test-bomb:
			    spell-class: ".targeted.BombSpell"
			    block: stone
			    fuse: 20
			    interval: 5
			    spell: test-food
			test-zap:
			    spell-class: ".targeted.ZapSpell"
			    allowed-block-types: [dirt]
			    check-plugins: false
			    drop-normal: false
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 3; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		spot = new Location(world, 0.5, Y, 0.5);
		caster.teleport(spot);
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	private Zombie zombie(double dx) {
		return (Zombie) world.spawnEntity(spot.clone().add(dx, 0, 0), EntityType.ZOMBIE);
	}

	@Test
	void forcebombPushesMobsAwayFromItsCenter() {
		Zombie east = zombie(2);
		Zombie west = zombie(-2);
		Zombie far = zombie(6);

		castAt("test-forcebomb", spot);

		assertTrue(east.getVelocity().getX() > 0, "east: " + east.getVelocity());
		assertTrue(west.getVelocity().getX() < 0, "west: " + west.getVelocity());
		assertEquals(0, far.getVelocity().length(), 0.001, "outside the radius");
	}

	@Test
	void forcetossThrowsTheTargetUp() {
		Zombie zombie = zombie(2);

		castAt("test-forcetoss", zombie);

		assertTrue(zombie.getVelocity().getY() > 0);
	}

	@Test
	void rotateTurnsTheTarget() {
		Zombie zombie = zombie(2);
		zombie.setRotation(0, 0);

		castAt("test-rotate", zombie);

		assertEquals(90, zombie.getLocation().getYaw(), 0.01);
	}

	@Test
	void spawnTntSpawnsPrimedTnt() {
		castAt("test-tnt", spot);

		List<TNTPrimed> tnt = new ArrayList<>(world.getEntitiesByClass(TNTPrimed.class));
		assertEquals(1, tnt.size());
		assertEquals(30, tnt.getFirst().getFuseTicks());
	}

	@Test
	void bombPlacesABlockThatGoesOffAfterItsFuse() {
		Block block = world.getBlockAt(2, Y, 0);
		caster.setFoodLevel(0);

		castAt("test-bomb", block.getLocation());
		assertEquals(Material.STONE, block.getType());

		server.getScheduler().performTicks(25);
		assertEquals(Material.AIR, block.getType());
		assertEquals(2, caster.getFoodLevel(), "its spell was cast");
	}

	@Test
	void zapBreaksOnlyTheAllowedBlocks() {
		Block dirt = world.getBlockAt(1, Y - 1, 0);
		dirt.setType(Material.DIRT);
		Block stone = world.getBlockAt(2, Y - 1, 0);

		castAt("test-zap", dirt.getLocation());
		castAt("test-zap", stone.getLocation());

		assertEquals(Material.AIR, dirt.getType());
		assertEquals(Material.STONE, stone.getType());
	}

}
