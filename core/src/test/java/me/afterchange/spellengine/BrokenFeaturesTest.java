package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.variables.meta.TimestampMinutesVariable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Options that did nothing, or the opposite of what they say, found by the audit of 3.0.0.
 */
class BrokenFeaturesTest extends SpellEngineTestBase {

	@Test
	void foodAddsSaturation() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 4
			    saturation: 2
			""");
		PlayerMock player = addCaster();
		player.setFoodLevel(10);
		player.setSaturation(1);

		spell("test-food", Spell.class).cast(new SpellData(player));

		assertEquals(14, player.getFoodLevel());
		assertEquals(3, player.getSaturation(), 0.001, "1 + 2: it used to be set to 0");
	}

	@Test
	void theShortClassNamesOfDefaultsYmlApply() throws IOException {
		Files.writeString(new File(plugin.getDataFolder(), "defaults.yml").toPath(), """
			".instant.FoodSpell":
			    food: 7
			""");
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			""");
		PlayerMock player = addCaster();
		player.setFoodLevel(0);

		spell("test-food", Spell.class).cast(new SpellData(player));
		assertEquals(7, player.getFoodLevel(), "the default of defaults.yml, not the built-in 4");
	}

	@Test
	void timestampMinutesIsExact() {
		long before = Instant.now().getEpochSecond() / 60;
		double minutes = new TimestampMinutesVariable().getValue("player");
		long after = Instant.now().getEpochSecond() / 60;

		assertTrue(minutes == before || minutes == after, "a float rounded it to an even number");
	}

}
