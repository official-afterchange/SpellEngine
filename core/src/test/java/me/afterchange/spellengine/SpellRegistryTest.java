package me.afterchange.spellengine;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The spells of a load are found by internal name, in-game name, alias, tag and incantation.
 */
class SpellRegistryTest extends SpellEngineTestBase {

	private static final String SPELLS = """
		test-first:
		    spell-class: ".buff.DummySpell"
		    name: Test Flare
		    aliases: [tfl]
		    tags: [testfire]
		    incantations: [testignis]
		test-second:
		    spell-class: ".buff.DummySpell"
		    tags: [testfire]
		""";

	@Test
	void findsSpellsByEveryName() {
		loadSpells(SPELLS);
		SpellRegistry registry = SpellEngine.services().getSpellRegistry();
		Spell first = registry.getByInternalName("TEST-FIRST");

		assertNotNull(first);
		assertSame(first, registry.getByInGameName("test flare"));
		assertSame(first, registry.getByInGameName("TFL"));
		assertSame(first, registry.getByName("tfl"));
		assertSame(first, registry.getIncantations().get("testignis"));
		assertNull(registry.getByInternalName("test flare"), "an in-game name is not an internal name");
	}

	@Test
	void groupsSpellsByTag() {
		loadSpells(SPELLS);
		SpellRegistry registry = SpellEngine.services().getSpellRegistry();

		Set<String> fire = registry.getSpellsByTag().get("testfire").stream().map(Spell::getInternalName).collect(Collectors.toSet());
		assertEquals(Set.of("test-first", "test-second"), fire);
	}

	@Test
	void eachLoadHasItsOwnRegistry() {
		loadSpells(SPELLS);
		SpellRegistry before = SpellEngine.services().getSpellRegistry();
		reload();

		assertNotSame(before, SpellEngine.services().getSpellRegistry());
		assertTrue(before.isEmpty(), "the previous registry is cleared");
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-first"));
	}

	@Test
	void aRemovedSpellClassNamesItsReplacement() {
		assertEquals(".targeted.WallSpell", SpellRegistry.getReplacement("me.afterchange.spellengine.spells.instant.WallSpell"));
		assertNull(SpellRegistry.getReplacement("me.afterchange.spellengine.spells.targeted.WallSpell"));
	}

}
