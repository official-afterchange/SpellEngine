package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.command.ForgetSpell;
import me.afterchange.spellengine.spells.command.ScrollSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * From the console, command spells only target a player whose name is matched by no one else.
 */
class ConsoleTargetTest extends SpellEngineTestBase {

	private static final String SPELLS = """
		test-forget:
		    spell-class: ".command.ForgetSpell"
		test-scroll:
		    spell-class: ".command.ScrollSpell"
		test-learned:
		    spell-class: ".buff.DummySpell"
		""";

	@Test
	void forgetRefusesAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);
		SpellEngine.getSpellbook(bob).addSpell(learned);
		SpellEngine.getSpellbook(bobby).addSpell(learned);

		spell("test-forget", ForgetSpell.class).castFromConsole(console(), new String[] {"Bo", "test-learned"});

		assertTrue(SpellEngine.getSpellbook(bob).hasSpell(learned, false));
		assertTrue(SpellEngine.getSpellbook(bobby).hasSpell(learned, false));
	}

	@Test
	void forgetStillAcceptsAnExactName() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);
		SpellEngine.getSpellbook(bob).addSpell(learned);

		spell("test-forget", ForgetSpell.class).castFromConsole(console(), new String[] {"Bob", "test-learned"});

		assertFalse(SpellEngine.getSpellbook(bob).hasSpell(learned, false));
	}

	@Test
	void scrollRefusesAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");

		spell("test-scroll", ScrollSpell.class).castFromConsole(console(), new String[] {"Bo", "test-learned"});

		assertTrue(isEmpty(bob));
		assertTrue(isEmpty(bobby));
	}

	@Test
	void scrollWithoutASpellShowsTheUsage() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		ScrollSpell scroll = spell("test-scroll", ScrollSpell.class);

		assertDoesNotThrow(() -> scroll.castFromConsole(console(), new String[] {"Bob"}));
		assertTrue(isEmpty(bob));
	}

	private CommandSender console() {
		return server.getConsoleSender();
	}

	private static boolean isEmpty(PlayerMock player) {
		for (ItemStack item : player.getInventory().getContents())
			if (item != null && item.getType() != Material.AIR) return false;
		return true;
	}

}
