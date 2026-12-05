package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExternalCommandSpell never makes the caster an operator.
 */
class ExternalCommandSpellTest extends SpellEngineTestBase {

	@Test
	void temporaryOpIsIgnoredAndReported() {
		loadSpells("""
			test-command:
			    spell-class: ".ExternalCommandSpell"
			    temporary-op: true
			    command-to-execute: [version]
			""");

		PlayerMock player = server.addPlayer();
		player.setOp(false);
		Spell spell = spell("test-command", Spell.class);

		spell.hardCast(new SpellData(player));

		assertFalse(player.isOp());
		// The option is reported by its own error, not again as an unused option.
		assertTrue(SpellEngine.getUnknownOptions().stream().noneMatch(option -> option.path().endsWith("temporary-op")));
	}

}
