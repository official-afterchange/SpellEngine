package me.afterchange.spellengine.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spell files are read in name order, so a spell defined in two files always comes from the last one.
 */
class SpellFileOrderTest extends SpellEngineTestBase {

	@Test
	void theLastFileByNameDefinesASpellDefinedTwice() throws IOException {
		// Written in reverse order, so that the file system's creation order cannot give the right answer.
		for (String letter : new String[] {"c", "b", "a"}) {
			Files.writeString(new File(plugin.getDataFolder(), "spells-order-" + letter + ".yml").toPath(), """
				order-test:
				    spell-class: ".instant.MarkSpell"
				    permanent-marks: false
				    description: from %s
				""".formatted(letter));
		}

		reload();

		assertEquals("from c", spell("order-test", Spell.class).getDescription());
	}

	@Test
	void aTestSpellReplacesTheDefaultSpellOfTheSameName() {
		// spells-test.yml comes after spells-regular.yml, which has a mark spell with a cost and a cooldown.
		loadSpells("""
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			    description: test mark
			""");

		assertEquals("test mark", spell("mark", Spell.class).getDescription());
	}

}
