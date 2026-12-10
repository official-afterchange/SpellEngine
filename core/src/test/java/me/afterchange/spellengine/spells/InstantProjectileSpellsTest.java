package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Instant spells that launch something: the caster, a projectile, a falling block, an item, a beam.
 * <p>
 * Not covered: ProjectileSpell (MockBukkit does not implement Entity.setVisibleByDefault), CraftSpell and
 * AnvilInputSpell (MockBukkit refuses the null title Paper allows, and has no anvil view), and the hits of ParticleProjectileSpell.
 */
class InstantProjectileSpellsTest extends SpellEngineTestBase {

	private static final int Y = 100;

	private PlayerMock caster;
	private World world;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-heal:
			    spell-class: ".targeted.HealSpell"
			    heal-amount: 4
			    helper-spell: true
			test-leap:
			    spell-class: ".instant.LeapSpell"
			    forward-velocity: 20
			    upward-velocity: 10
			test-throw-block:
			    spell-class: ".instant.ThrowBlockSpell"
			    block-type: sand
			    check-plugins: false
			test-item-projectile:
			    spell-class: ".instant.ItemProjectileSpell"
			    item: diamond
			test-beam:
			    spell-class: ".instant.BeamSpell"
			    max-distance: 10
			    spell: test-heal
			test-particle-projectile:
			    spell-class: ".instant.ParticleProjectileSpell"
			    max-distance: 10
			    spell: test-heal
			test-command-storage:
			    spell-class: ".instant.CommandStorageSpell"
			test-flight-path:
			    spell-class: ".instant.FlightPathSpell"
			test-block-beam:
			    spell-class: ".instant.BlockBeamSpell"
			    max-distance: 5
			test-phase:
			    spell-class: ".instant.PhaseSpell"
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -8; x <= 12; x++)
			for (int z = -4; z <= 4; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 5; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		// Looking along +X.
		spot = new Location(world, 0.5, Y, 0.5, -90, 0);
		caster.teleport(spot);
	}

	private SpellCastState cast(String name) {
		return spell(name, Spell.class).hardCast(new SpellData(caster)).state;
	}

	private Zombie zombieAhead(double distance) {
		Zombie zombie = (Zombie) world.spawnEntity(spot.clone().add(distance, 0, 0), EntityType.ZOMBIE);
		zombie.setHealth(10);
		return zombie;
	}

	@Test
	void leapLaunchesTheCasterForwardAndUp() {
		assertEquals(SpellCastState.NORMAL, cast("test-leap"));

		assertEquals(2, caster.getVelocity().getX(), 0.01);
		assertEquals(1, caster.getVelocity().getY(), 0.01);
	}

	@Test
	void throwBlockThrowsAFallingBlock() {
		assertEquals(SpellCastState.NORMAL, cast("test-throw-block"));

		List<FallingBlock> blocks = new ArrayList<>(world.getEntitiesByClass(FallingBlock.class));
		assertEquals(1, blocks.size());
		assertEquals(Material.SAND, blocks.getFirst().getBlockData().getMaterial());
	}

	@Test
	void itemProjectileThrowsTheItem() {
		assertEquals(SpellCastState.NORMAL, cast("test-item-projectile"));

		List<Item> items = new ArrayList<>(world.getEntitiesByClass(Item.class));
		assertEquals(1, items.size());
		assertEquals(Material.DIAMOND, items.getFirst().getItemStack().getType());
	}

	@Test
	void beamCastsItsSpellOnTheEntitiesItHits() {
		Zombie zombie = zombieAhead(5);

		assertEquals(SpellCastState.NORMAL, cast("test-beam"));

		assertEquals(14, zombie.getHealth(), 0.001);
	}

	@Test
	void particleProjectileRunsUntilItsMaxDistance() {
		// Hits are not checked: the tracker does not find entities on MockBukkit.
		assertEquals(SpellCastState.NORMAL, cast("test-particle-projectile"));
		assertDoesNotThrow(() -> server.getScheduler().performTicks(40));
	}

	@Test
	void flightPathBlockBeamAndPhaseDoNotFail() {
		for (String name : List.of("test-flight-path", "test-block-beam", "test-phase")) {
			assertDoesNotThrow(() -> cast(name), name);
			assertDoesNotThrow(() -> server.getScheduler().performTicks(5), name);
		}
	}

	@Test
	void commandStorageWithoutAStorageDoesNothing() {
		assertDoesNotThrow(() -> cast("test-command-storage"));
	}

}
