package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Options renamed to match the other spells: the old names keep working, and the new name wins when both are set.
 */
class RenamedOptionsTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private int destroyed(String options) {
		loadSpells("""
			test-destroy:
			    spell-class: ".targeted.DestroySpell"
			    block-types-to-remove: [dirt]
			    check-plugins: false
			""" + options);
		PlayerMock caster = addCaster();
		World world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++) world.getBlockAt(x, Y, z).setType(Material.DIRT);

		((TargetedLocationSpell) spell("test-destroy", Spell.class)).castAtLocation(new SpellData(caster, new Location(world, 0, Y, 0), 1f, null));

		int count = 0;
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++)
				if (world.getBlockAt(x, Y, z).getType() == Material.AIR) count++;
		return count;
	}

	@Test
	void theNewNamesWork() {
		assertEquals(9, destroyed("""
			    vertical-radius: 0
			    horizontal-radius: 1
			"""));
	}

	@Test
	void theOldNamesStillWork() {
		assertEquals(9, destroyed("""
			    vert-radius: 0
			    horiz-radius: 1
			"""));
	}

	@Test
	void theNewNameWinsOverTheOldOne() {
		assertEquals(1, destroyed("""
			    vert-radius: 0
			    vertical-radius: 0
			    horiz-radius: 2
			    horizontal-radius: 0
			"""));
	}

}
