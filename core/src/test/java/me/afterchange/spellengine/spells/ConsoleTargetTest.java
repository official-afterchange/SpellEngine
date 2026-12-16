package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.event.inventory.InventoryType;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.command.ListSpell;
import me.afterchange.spellengine.spells.command.ForgetSpell;
import me.afterchange.spellengine.spells.command.SublistSpell;
import me.afterchange.spellengine.spells.command.AdminTeachSpell;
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
		test-admin-teach:
		    spell-class: ".command.AdminTeachSpell"
		test-list:
		    spell-class: ".command.ListSpell"
		test-sublist:
		    spell-class: ".command.SublistSpell"
		test-menu:
		    spell-class: ".MenuSpell"
		    options:
		        option1:
		            slot: 0
		            item: stone
		test-player-menu:
		    spell-class: ".PlayerMenuSpell"
		    title: "Players"
		""";

	@Test
	void forgetRefusesAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);
		SpellEngine.services().getSpellbook(bob).addSpell(learned);
		SpellEngine.services().getSpellbook(bobby).addSpell(learned);

		spell("test-forget", ForgetSpell.class).castFromConsole(console(), new String[] {"Bo", "test-learned"});

		assertTrue(SpellEngine.services().getSpellbook(bob).hasSpell(learned, false));
		assertTrue(SpellEngine.services().getSpellbook(bobby).hasSpell(learned, false));
	}

	@Test
	void forgetStillAcceptsAnExactName() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);
		SpellEngine.services().getSpellbook(bob).addSpell(learned);

		spell("test-forget", ForgetSpell.class).castFromConsole(console(), new String[] {"Bob", "test-learned"});

		assertFalse(SpellEngine.services().getSpellbook(bob).hasSpell(learned, false));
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

	@Test
	void adminTeachRefusesAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);

		spell("test-admin-teach", AdminTeachSpell.class).castFromConsole(console(), new String[] {"Bo", learned.getPermissionName()});

		assertFalse(SpellEngine.services().getSpellbook(bob).hasSpell(learned, false));
		assertFalse(SpellEngine.services().getSpellbook(bobby).hasSpell(learned, false));
	}

	@Test
	void adminTeachStillAcceptsAnExactName() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");
		Spell learned = spell("test-learned", Spell.class);

		spell("test-admin-teach", AdminTeachSpell.class).castFromConsole(console(), new String[] {"Bob", learned.getPermissionName()});

		assertTrue(SpellEngine.services().getSpellbook(bob).hasSpell(learned, false));
	}

	@Test
	void listAndSublistRefuseAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		server.addPlayer("Bob");
		server.addPlayer("Bobby");

		spell("test-list", ListSpell.class).castFromConsole(console(), new String[] {"Bo"});
		assertEquals("No such player.", server.getConsoleSender().nextMessage());

		spell("test-sublist", SublistSpell.class).castFromConsole(console(), new String[] {"Bo"});
		assertEquals("No such player.", server.getConsoleSender().nextMessage());
	}

	@Test
	void listStillAcceptsAnExactName() {
		loadSpells(SPELLS);
		server.addPlayer("Bob");
		server.addPlayer("Bobby");

		spell("test-list", ListSpell.class).castFromConsole(console(), new String[] {"Bob"});

		assertTrue(server.getConsoleSender().nextMessage().startsWith("Bob's spells: "));
	}

	@Test
	void menusRefuseAPartialNameMatchingSeveralPlayers() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");

		assertFalse(spell("test-menu", Spell.class).castFromConsole(console(), new String[] {"Bo"}));
		assertFalse(spell("test-player-menu", Spell.class).castFromConsole(console(), new String[] {"Bo"}));
		server.getScheduler().performTicks(5);

		assertNotEquals(InventoryType.CHEST, bob.getOpenInventory().getType());
		assertNotEquals(InventoryType.CHEST, bobby.getOpenInventory().getType());
	}

	@Test
	void menuStillAcceptsAnExactName() {
		loadSpells(SPELLS);
		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");

		assertTrue(spell("test-menu", Spell.class).castFromConsole(console(), new String[] {"Bob"}));
		server.getScheduler().performTicks(5);

		assertEquals(InventoryType.CHEST, bob.getOpenInventory().getType());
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
