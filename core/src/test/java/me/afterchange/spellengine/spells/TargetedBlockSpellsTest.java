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
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.data.Ageable;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that change blocks: farm, replace and destroy.
 * <p>
 * EntombSpell is not covered: it centers its target with teleportAsync, which MockBukkit does not implement.
 */
class TargetedBlockSpellsTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private PlayerMock caster;
	private World world;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-farm:
			    spell-class: ".targeted.FarmSpell"
			    radius: 1
			    growth: 2
			test-replace:
			    spell-class: ".targeted.ReplaceSpell"
			    replace-blocks: [stone]
			    replace-with: [gold_block]
			    radius-up: 0
			    radius-down: 0
			    radius-horiz: 1
			    duration: 20
			    check-plugins: false
			test-destroy:
			    spell-class: ".targeted.DestroySpell"
			    vertical-radius: 0
			    horizontal-radius: 1
			    block-types-to-remove: [dirt]
			    check-plugins: false
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 3; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	private Block block(int x, int y, int z) {
		return world.getBlockAt(x, y, z);
	}

	@Test
	void farmPlantsOnFarmlandAndGrowsCrops() {
		block(0, Y - 1, 0).setType(Material.FARMLAND);
		block(1, Y - 1, 0).setType(Material.FARMLAND);
		block(1, Y, 0).setType(Material.WHEAT);

		castAt("test-farm", new Location(world, 0, Y, 0));

		assertEquals(Material.WHEAT, block(0, Y, 0).getType(), "planted");
		assertEquals(1, ((Ageable) block(0, Y, 0).getBlockData()).getAge());
		assertTrue(((Ageable) block(1, Y, 0).getBlockData()).getAge() > 0, "grown");
		assertEquals(Material.AIR, block(-1, Y, 0).getType(), "no farmland");
	}

	@Test
	void replaceSwapsTheListedBlocksForItsDuration() {
		block(0, Y - 1, 1).setType(Material.DIRT);

		castAt("test-replace", new Location(world, 0, Y - 1, 0));

		assertEquals(Material.GOLD_BLOCK, block(0, Y - 1, 0).getType());
		assertEquals(Material.GOLD_BLOCK, block(1, Y - 1, 1).getType());
		assertEquals(Material.DIRT, block(0, Y - 1, 1).getType(), "not in replace-blocks");

		server.getScheduler().performTicks(21);
		assertEquals(Material.STONE, block(0, Y - 1, 0).getType(), "restored");
	}

	@Test
	void destroyRemovesTheListedBlocksAndThrowsTheOthers() {
		block(0, Y - 1, 0).setType(Material.DIRT);
		block(1, Y - 1, 0).setType(Material.DIRT);

		castAt("test-destroy", new Location(world, 0, Y - 1, 0));

		assertEquals(Material.AIR, block(0, Y - 1, 0).getType());
		assertEquals(Material.AIR, block(1, Y - 1, 0).getType());
		List<FallingBlock> thrown = new ArrayList<>(world.getEntitiesByClass(FallingBlock.class));
		assertEquals(7, thrown.size(), "the 7 stone blocks of the 3x3 area");
		assertTrue(thrown.stream().allMatch(block -> block.getBlockData().getMaterial() == Material.STONE), "dirt is removed, not thrown");
	}

}
