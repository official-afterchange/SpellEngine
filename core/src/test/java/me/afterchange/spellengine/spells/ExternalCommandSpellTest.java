package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExternalCommandSpell never makes the caster an operator, and players cannot pass target selectors to its commands.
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
		assertTrue(SpellEngine.services().getUnknownOptions().stream().noneMatch(option -> option.path().endsWith("temporary-op")));
	}


	@Test
	void playerArgumentsWithASelectorAreRefused() {
		loadSpells("""
			test-give:
			    spell-class: ".ExternalCommandSpell"
			    execute-on-console-instead: true
			    command-to-execute: ["give %1 diamond"]
			""");
		PlayerMock player = server.addPlayer();

		spell("test-give", Spell.class).hardCast(new SpellData(player, 1f, new String[] {"@a"}));

		assertEquals("You cannot use target selectors (@) here.", plain(player.nextMessage()));
	}

	@Test
	void selectorsCanBeAllowedPerSpell() {
		loadSpells("""
			test-give:
			    spell-class: ".ExternalCommandSpell"
			    execute-on-console-instead: true
			    allow-target-selectors: true
			    command-to-execute: ["give %1 diamond"]
			""");
		PlayerMock player = server.addPlayer();

		spell("test-give", Spell.class).hardCast(new SpellData(player, 1f, new String[] {"@a"}));

		String message = plain(player.nextMessage());
		assertTrue(message == null || !message.contains("selectors"), message);
	}

	private static String plain(String message) {
		return message == null ? null : message.replaceAll("§.", "");
	}

}
