package me.afterchange.spellengine.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.instant.MarkSpell;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lookups by player name read that exact player, not another one whose name starts with it.
 */
class ExactPlayerLookupTest extends SpellEngineTestBase {

	private PlayerMock bobby;

	@BeforeEach
	void setUp() {
		// Bob is not online: only Bobby is. Added first, so that the world exists when the variables load.
		bobby = server.addPlayer("Bobby");
		String world = bobby.getWorld().getName();

		loadSpells("""
			variables:
			    distance:
			        type: distancetolocation
			        target-location: "%s,0,64,0"
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			""".formatted(world));

		bobby.teleport(bobby.getLocation().set(30, 64, 0));
	}

	@Test
	void distanceVariableOfAnOfflinePlayerIsNotAnotherPlayers() {
		double bobbyDistance = SpellEngine.services().getVariableManager().getValue("distance", "Bobby");
		double bobDistance = SpellEngine.services().getVariableManager().getValue("distance", "Bob");

		assertEquals(30, bobbyDistance, 0.5);
		assertNotEquals(bobbyDistance, bobDistance, "Bob is not Bobby");
	}

	@Test
	void markOfAnOfflinePlayerIsNotAnotherPlayers() {
		spell("mark", Spell.class).hardCast(new SpellData(bobby));
		MarkSpell mark = spell("mark", MarkSpell.class);

		assertNotNull(mark.getEffectiveMark("Bobby"));
		assertNull(mark.getEffectiveMark("Bob"));
	}

}
