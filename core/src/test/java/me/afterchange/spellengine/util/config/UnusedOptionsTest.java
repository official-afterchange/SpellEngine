package me.afterchange.spellengine.util.config;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import java.util.List;

import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.config.usage.ConfigUsage.UnknownOption;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Options written in the configuration files that nothing reads are reported, with a suggestion when one is close.
 */
class UnusedOptionsTest extends SpellEngineTestBase {

	@Test
	void defaultConfigurationHasNoUnusedOptions() {
		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void typoInASpellOptionIsReportedWithASuggestion() {
		loadSpells("""
			test-typo:
			    spell-class: ".buff.DummySpell"
			    cooldwn: 5
			    rnage: 10
			""");

		assertEquals(List.of(
			new UnknownOption("spells-test.yml", "test-typo.cooldwn", false, "cooldown"),
			new UnknownOption("spells-test.yml", "test-typo.rnage", false, "range")
		), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void optionsOfAnotherSpellTypeAreReported() {
		loadSpells("""
			test-other:
			    spell-class: ".buff.DummySpell"
			    explosion-size: 4
			""");

		List<UnknownOption> unknown = SpellEngine.services().getUnknownOptions();
		assertEquals(1, unknown.size());
		assertEquals("test-other.explosion-size", unknown.getFirst().path());
	}

	@Test
	void validOptionsAreNotReported() {
		loadSpells("""
			test-valid:
			    spell-class: ".buff.DummySpell"
			    cooldown: 5
			    range: 10
			    toggle: false
			    cost: [mana 10]
			    modifiers: [sneaking required]
			    str-cast-self: "Done"
			    effects:
			        sound:
			            position: caster
			            effect: sound
			            sound: entity.player.levelup
			            volume: 0.5
			""");

		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void typoInAnEffectOptionIsReported() {
		loadSpells("""
			test-effect:
			    spell-class: ".buff.DummySpell"
			    effects:
			        sound:
			            position: caster
			            effect: sound
			            sound: entity.player.levelup
			            volum: 0.5
			""");

		assertEquals(List.of(new UnknownOption("spells-test.yml", "test-effect.effects.sound.volum", false, "volume")),
			SpellEngine.services().getUnknownOptions());
	}

	@Test
	void effectLibColorWrittenAsASectionIsRead() {
		loadSpells("""
			test-color:
			    spell-class: ".buff.DummySpell"
			    effects:
			        circle:
			            position: caster
			            effect: effectlib
			            effectlib:
			                class: CircleEffect
			                particle: dust
			                color:
			                    red: 0
			                    green: 200
			                    blu: 0
			""");

		// red and green are EffectLib color components: only the typo is reported.
		assertEquals(List.of(new UnknownOption("spells-test.yml", "test-color.effects.circle.effectlib.color.blu", false, "blue")),
			SpellEngine.services().getUnknownOptions());
	}

	@Test
	void unknownSectionIsReportedOnceWithoutItsKeys() {
		loadSpells("""
			test-section:
			    spell-class: ".buff.DummySpell"
			    efects:
			        sound:
			            position: caster
			            effect: sound
			""");

		assertEquals(List.of(new UnknownOption("spells-test.yml", "test-section.efects", true, "effects")),
			SpellEngine.services().getUnknownOptions());
	}

	@Test
	void disabledSpellsAreNotChecked() {
		loadSpells("""
			test-disabled:
			    spell-class: ".buff.DummySpell"
			    enabled: false
			    cooldwn: 5
			""");

		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void spellsThatFailedToLoadAreNotChecked() {
		// PasteSpell needs WorldEdit, which is not installed here: its own error is reported instead.
		loadSpells("""
			test-failed:
			    spell-class: ".targeted.PasteSpell"
			    cooldwn: 5
			""");

		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void typoInAVariableIsReported() {
		loadSpells("""
			variables:
			    test_points:
			        type: player
			        defualt: 0
			test-spell:
			    spell-class: ".buff.DummySpell"
			""");

		assertEquals(List.of(new UnknownOption("spells-test.yml", "variables.test_points.defualt", false, "default")),
			SpellEngine.services().getUnknownOptions());
	}

	@Test
	void typoInGeneralIsReported() {
		appendTo("general.yml", "\ndebugg: true\n");
		reload();

		assertEquals(List.of(new UnknownOption("general.yml", "debugg", false, "debug")), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void typoInManaIsReported() {
		appendTo("mana.yml", "\nenable-mana-sytem: true\n");
		reload();

		assertEquals(List.of(new UnknownOption("mana.yml", "enable-mana-sytem", false, "enable-mana-system")),
			SpellEngine.services().getUnknownOptions());
	}

	@Test
	void manaSettingsAreNotReportedWhileTheManaSystemIsTurnedOff() {
		File file = new File(plugin.getDataFolder(), "mana.yml");
		try {
			String yaml = Files.readString(file.toPath());
			assertTrue(yaml.contains("enable-mana-system: true"));
			Files.writeString(file.toPath(), yaml.replace("enable-mana-system: true", "enable-mana-system: false"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		reload();

		assertFalse(SpellEngine.services().getSettings().isManaSystemEnabled());
		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void settingsOfTheStorageTypeInUseAreChecked() {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("\r\n", "\n");
			assertTrue(yaml.contains("storage:\n    type: txt"));
			yaml = yaml.replace("storage:\n    type: txt", "storage:\n    type: sqlite")
				.replace("    sqlite:\n        file: spellbooks.db", "    sqlite:\n        file: spellbooks.db\n        flie: other.db");
			Files.writeString(file.toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		reload();

		assertEquals(List.of(new UnknownOption("general.yml", "storage.sqlite.flie", false, "file")), SpellEngine.services().getUnknownOptions());
	}

	private void appendTo(String fileName, String text) {
		File file = new File(plugin.getDataFolder(), fileName);
		try {
			Files.writeString(file.toPath(), Files.readString(file.toPath()) + text);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
