package me.afterchange.spellengine.spells;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Location;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.instant.MarkSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Permanent marks of offline players, help limited to known spells, and the offhand cooldown display.
 */
class MarkHelpOffhandTest extends SpellEngineTestBase {

	private static final String SPELLS = """
		mark:
		    spell-class: ".instant.MarkSpell"
		test-food:
		    spell-class: ".instant.FoodSpell"
		    description: "Feeds you"
		test-helper:
		    spell-class: ".instant.FoodSpell"
		    helper-spell: true
		test-unknown:
		    spell-class: ".instant.FoodSpell"
		test-help:
		    spell-class: ".command.HelpSpell"
		test-cooldown:
		    spell-class: ".instant.FoodSpell"
		    cooldown: 60
		test-offhand:
		    spell-class: ".OffhandCooldownSpell"
		    item: stone
		    spell: test-cooldown
		""";

	@BeforeEach
	void setUp() {
		loadSpells(SPELLS);
	}

	private void cast(PlayerMock player, String name, String... args) {
		spell(name, Spell.class).hardCast(new SpellData(player, 1f, args));
	}

	private List<String> messages(PlayerMock player) {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = player.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

	@Test
	void marksOfOfflinePlayersAreKeptWhenOthersMark() throws Exception {
		// A player who is offline now: their mark was saved before, and they are no entity.
		UUID alex = UUID.randomUUID();
		PlayerMock other = addCaster();
		String world = other.getWorld().getName();
		Files.writeString(new File(plugin.getDataFolder(), "marks-mark.txt").toPath(), alex + ":" + world + ":10.0:64.0:20.0:0.0:0.0\n");
		reload();

		cast(other, "mark");
		reload();

		Location loaded = spell("mark", MarkSpell.class).getMarks().get(alex);
		assertNotNull(loaded, "the offline player's mark was saved again");
		assertEquals(10, loaded.getX(), 0.001);
	}

	@Test
	void helpOnlyDescribesKnownSpellsThatAreNotHelpers() {
		PlayerMock player = server.addPlayer();
		player.setOp(false);
		player.addAttachment(plugin, "spellengine.cast.test-help", true);
		SpellEngine.services().getSpellbook(player).addSpell(spell("test-help", Spell.class));
		SpellEngine.services().getSpellbook(player).addSpell(spell("test-food", Spell.class));

		cast(player, "test-help", "test-food");
		cast(player, "test-help", "test-unknown");

		assertEquals(List.of("test-food - Feeds you", "You do not know a spell by that name."), messages(player));
	}

	@Test
	void helpRefusesHelperSpellsEvenForOps() {
		PlayerMock op = addCaster();

		cast(op, "test-help", "test-helper");

		assertEquals(List.of("You do not know a spell by that name."), messages(op));
	}

	@Test
	void offhandCooldownTracksAPlayerOnce() {
		PlayerMock player = addCaster();
		OffhandCooldownSpell offhand = spell("test-offhand", OffhandCooldownSpell.class);

		cast(player, "test-offhand");
		cast(player, "test-offhand");

		assertEquals(1, offhand.getPlayers().size());
	}

}
