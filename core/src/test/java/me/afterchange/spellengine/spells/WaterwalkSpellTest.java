package me.afterchange.spellengine.spells;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.buff.WaterwalkSpell;

import static org.junit.jupiter.api.Assertions.*;

class WaterwalkSpellTest extends SpellEngineTestBase {

	/**
	 * Top layer of the pool: the surface.
	 */
	private static final int SURFACE_Y = 100;

	private World world;
	private PlayerMock player;
	private WaterwalkSpell spell;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-waterwalk:
			    spell-class: ".buff.WaterwalkSpell"
			    radius: 1
			test-waterwalk-no-dive:
			    spell-class: ".buff.WaterwalkSpell"
			    radius: 1
			    dive-on-sneak: false
			""");

		world = server.addSimpleWorld("water");
		for (int chunkX = -1; chunkX <= 0; chunkX++) {
			for (int chunkZ = -1; chunkZ <= 0; chunkZ++) world.loadChunk(chunkX, chunkZ);
		}

		// A pool 3 blocks deep, with air above.
		for (int x = -5; x <= 5; x++) {
			for (int z = -5; z <= 5; z++) {
				world.getBlockAt(x, SURFACE_Y - 3, z).setType(Material.STONE);
				for (int y = SURFACE_Y - 2; y <= SURFACE_Y; y++) world.getBlockAt(x, y, z).setType(Material.WATER);
				for (int y = SURFACE_Y + 1; y <= SURFACE_Y + 6; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		}

		player = addCaster();
		spell = spell("test-waterwalk", WaterwalkSpell.class);
	}

	private void moveTo(double y) {
		player.teleport(new Location(world, 0.5, y, 0.5));
	}

	private Block surface(int x, int z) {
		return world.getBlockAt(x, SURFACE_Y, z);
	}

	@Test
	void theSurfaceUnderThePlayerIsSolid() {
		moveTo(SURFACE_Y + 1);
		spell.hardCast(new SpellData(player));

		Set<Block> blocks = spell.getSurface(player);
		assertTrue(blocks.contains(surface(0, 0)));
		assertTrue(blocks.contains(surface(1, 0)));
		assertTrue(blocks.contains(surface(0, -1)));
		assertFalse(blocks.contains(surface(2, 0)), "outside the radius");
		assertTrue(blocks.stream().allMatch(block -> block.getY() == SURFACE_Y), "only the surface layer");
	}

	@Test
	void theSurfaceIsSolidBeforeAFallingPlayerReachesIt() {
		moveTo(SURFACE_Y + 4);
		spell.hardCast(new SpellData(player));

		assertTrue(spell.getSurface(player).contains(surface(0, 0)));
	}

	@Test
	void waterUnderABlockIsNotSurface() {
		world.getBlockAt(0, SURFACE_Y + 1, 0).setType(Material.STONE);

		moveTo(SURFACE_Y + 2);
		spell.hardCast(new SpellData(player));

		assertFalse(spell.getSurface(player).contains(surface(0, 0)));
	}

	@Test
	void kelpAtTheSurfaceIsSolidToo() {
		surface(1, 0).setType(Material.KELP);

		moveTo(SURFACE_Y + 1);
		spell.hardCast(new SpellData(player));

		assertTrue(spell.getSurface(player).contains(surface(1, 0)));
	}

	@Test
	void aSwimmerWithOnlyTheFeetInTheWaterIsLiftedOntoIt() {
		moveTo(SURFACE_Y + 0.95);
		spell.hardCast(new SpellData(player));

		assertEquals(SURFACE_Y + 1, player.getLocation().getY(), 1e-6);
		assertTrue(spell.getSurface(player).contains(surface(0, 0)));
	}

	@Test
	void aSwimmerWithTheLegsInTheWaterIsNotLiftedYet() {
		moveTo(SURFACE_Y + 0.8);
		spell.hardCast(new SpellData(player));

		assertEquals(SURFACE_Y + 0.8, player.getLocation().getY(), 1e-6);
	}

	@Test
	void aSwimmerJustUnderTheSurfaceIsNotLiftedYet() {
		moveTo(SURFACE_Y - 0.5);
		spell.hardCast(new SpellData(player));

		assertEquals(SURFACE_Y - 0.5, player.getLocation().getY(), 1e-6);
		assertTrue(spell.getSurface(player).isEmpty());
	}

	@Test
	void aDeepSwimmerIsNotBoxedIn() {
		world.getBlockAt(0, SURFACE_Y - 3, 0).setType(Material.WATER);
		world.getBlockAt(0, SURFACE_Y - 4, 0).setType(Material.STONE);

		moveTo(SURFACE_Y - 3);
		spell.hardCast(new SpellData(player));

		assertEquals(SURFACE_Y - 3, player.getLocation().getY(), 1e-6);
		assertTrue(spell.getSurface(player).isEmpty());
	}

	@Test
	void sneakingDives() {
		moveTo(SURFACE_Y + 1);
		spell.hardCast(new SpellData(player));
		assertFalse(spell.getSurface(player).isEmpty());

		player.setSneaking(true);
		server.getScheduler().performTicks(5);
		assertTrue(spell.getSurface(player).isEmpty());

		// Sneaking in the water: not lifted back up.
		moveTo(SURFACE_Y - 1);
		server.getScheduler().performTicks(5);
		assertEquals(SURFACE_Y - 1, player.getLocation().getY(), 1e-6);

		player.setSneaking(false);
		server.getScheduler().performTicks(5);
		assertEquals(SURFACE_Y - 1, player.getLocation().getY(), 1e-6, "still under the surface");

		// Swimming up until only the feet are in the water.
		moveTo(SURFACE_Y + 0.95);
		server.getScheduler().performTicks(5);
		assertEquals(SURFACE_Y + 1, player.getLocation().getY(), 1e-6);
	}

	@Test
	void sneakingDoesNotDiveWhenDisabled() {
		WaterwalkSpell noDive = spell("test-waterwalk-no-dive", WaterwalkSpell.class);

		moveTo(SURFACE_Y + 1);
		noDive.hardCast(new SpellData(player));

		player.setSneaking(true);
		server.getScheduler().performTicks(5);
		assertTrue(noDive.getSurface(player).contains(surface(0, 0)));
	}

	@Test
	void theSurfaceFollowsThePlayer() {
		moveTo(SURFACE_Y + 1);
		spell.hardCast(new SpellData(player));

		player.teleport(new Location(world, 3.5, SURFACE_Y + 1, 0.5));
		server.getScheduler().performTicks(5);

		Set<Block> blocks = spell.getSurface(player);
		assertTrue(blocks.contains(surface(3, 0)));
		assertFalse(blocks.contains(surface(0, 0)));
	}

	@Test
	void turningTheBuffOffGivesTheWaterBack() {
		moveTo(SURFACE_Y + 1);
		spell.hardCast(new SpellData(player));

		spell.turnOff(player);
		assertFalse(spell.isActive(player));
		assertTrue(spell.getSurface(player).isEmpty());
		assertEquals(Material.WATER, surface(0, 0).getType(), "the server never changes the water");
	}

}
