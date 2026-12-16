package me.afterchange.spellengine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spells lent to ops, and spells kept when a player forgets all of theirs.
 */
class SpellbookGrantTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-granted:
			    spell-class: ".buff.DummySpell"
			    always-granted: true
			test-learned:
			    spell-class: ".buff.DummySpell"
			""");
	}

	@Test
	void opsKnowEverySpellWithoutSavingThem() {
		PlayerMock player = server.addPlayer();
		player.setOp(true);
		reload();

		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertTrue(spellbook.hasSpell(spell("test-learned", Spell.class), false));
		spellbook.save();

		player.setOp(false);
		reload();

		assertFalse(SpellEngine.services().getSpellbook(player).hasSpell(spell("test-learned", Spell.class), false));
	}

	@Test
	void spellsLearnedByAnOpAreSaved() {
		PlayerMock player = server.addPlayer();
		player.setOp(true);
		reload();

		// Forgotten then taught: no longer lent, so it is saved.
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		Spell learned = spell("test-learned", Spell.class);
		spellbook.removeSpell(learned);
		spellbook.addSpell(learned);
		spellbook.save();

		player.setOp(false);
		reload();

		assertTrue(SpellEngine.services().getSpellbook(player).hasSpell(learned, false));
	}

	@Test
	void forgettingAllSpellsKeepsAlwaysGrantedOnes() {
		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		Spell granted = spell("test-granted", Spell.class);
		Spell learned = spell("test-learned", Spell.class);
		spellbook.addSpell(learned);
		assertTrue(spellbook.hasSpell(granted, false));

		spellbook.forgetAllSpells();

		assertTrue(spellbook.hasSpell(granted, false));
		assertFalse(spellbook.hasSpell(learned, false));
	}

}
