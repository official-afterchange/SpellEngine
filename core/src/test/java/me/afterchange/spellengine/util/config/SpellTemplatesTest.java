package me.afterchange.spellengine.util.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.config.usage.ConfigUsage.UnknownOption;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A spell that uses a template becomes the spells the template creates, with its parameters filled in.
 */
class SpellTemplatesTest extends SpellEngineTestBase {

	private static final String BOLT = """
		templates:
		    bolt:
		        params:
		            color: FF0000
		            blocks: [red_wool, red_concrete]
		            on-hit: []
		        spells:
		            "${id}":
		                spell-class: ".buff.DummySpell"
		                description: "${id} in ${color}"
		                cooldown: 4
		                effects:
		                    charge:
		                        position: caster
		                        effect: sound
		                        sound: block.note_block.pling
		                        volume: 0.5
		            "${id}_hit":
		                spell-class: ".buff.DummySpell"
		                helper-spell: true
		                description: "${blocks}"
		            "${id}_chain":
		                spell-class: ".buff.DummySpell"
		                helper-spell: true
		                description: "list"
		                str-cast-self: "${on-hit}"
		""";

	private static MagicConfig config() {
		return SpellEngine.services().getMagicConfig();
	}

	@Test
	void aSpellBecomesTheSpellsOfItsTemplate() {
		loadSpells(BOLT + """
			fire-bolt:
			    template: bolt
			    params:
			        color: FF8000
			""");

		assertEquals("fire-bolt in FF8000", spell("fire-bolt", Spell.class).getDescription());
		assertTrue(spell("fire-bolt_hit", Spell.class).isHelperSpell());
		assertNotNull(spell("fire-bolt_chain", Spell.class));
		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void defaultParametersAreUsedWhenTheSpellGivesNone() {
		loadSpells(BOLT + """
			red-bolt:
			    template: bolt
			""");

		assertEquals("red-bolt in FF0000", spell("red-bolt", Spell.class).getDescription());
	}

	@Test
	void aParameterAloneKeepsItsTypeAndAListParameterIsSpliced() {
		loadSpells(BOLT + """
			ice-bolt:
			    template: bolt
			    params:
			        blocks: [ice, packed_ice]
			        on-hit: [freeze, slow]
			""");

		assertEquals(List.of("ice", "packed_ice"), config().getList("spells.ice-bolt_hit.description", null));

		// A list element that is only a list parameter is replaced by the list's elements.
		loadSpells(BOLT.replace("str-cast-self: \"${on-hit}\"", "str-cast-self: [first, \"${on-hit}\", last]") + """
			ice-bolt:
			    template: bolt
			    params:
			        on-hit: [freeze, slow]
			""");
		assertEquals(List.of("first", "freeze", "slow", "last"), config().getList("spells.ice-bolt_chain.str-cast-self", null));
	}

	@Test
	void theSpellsOwnKeysAreMergedOverTheTemplate() {
		loadSpells(BOLT + """
			wind-bolt:
			    template: bolt
			    cooldown: 9
			    effects:
			        charge:
			            volume: 0.8
			""");

		assertEquals(9, config().getInt("spells.wind-bolt.cooldown"));
		// Merged key by key: the rest of the effect stays.
		assertEquals(0.8, config().getDouble("spells.wind-bolt.effects.charge.volume"));
		assertEquals("block.note_block.pling", config().getString("spells.wind-bolt.effects.charge.sound", null));
		assertFalse(config().contains("spells.wind-bolt.template"));
		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void spellsWithoutATemplateAreUnchanged() {
		loadSpells(BOLT + """
			plain:
			    spell-class: ".buff.DummySpell"
			    description: "costs ${nothing}"
			""");

		assertEquals("costs ${nothing}", spell("plain", Spell.class).getDescription());
		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("bolt"));
		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("templates"));
	}

	@Test
	void aTemplateCanBeUsedFromAnotherFile() throws IOException {
		Files.writeString(new File(plugin.getDataFolder(), "spells-templates.yml").toPath(), BOLT);
		loadSpells("""
			far-bolt:
			    template: bolt
			""");

		assertEquals("far-bolt in FF0000", spell("far-bolt", Spell.class).getDescription());
	}

	@Test
	void templatesCanUseTemplates() {
		loadSpells(BOLT + """
			    double:
			        params:
			            second-color: 00FF00
			        spells:
			            "${id}":
			                spell-class: ".buff.DummySpell"
			                description: double
			            "${id}_second":
			                template: bolt
			                params:
			                    color: "${second-color}"
			twin:
			    template: double
			""");

		assertEquals("double", spell("twin", Spell.class).getDescription());
		assertEquals("twin_second in 00FF00", spell("twin_second", Spell.class).getDescription());
		assertNotNull(spell("twin_second_hit", Spell.class));
	}

	@Test
	void aWrittenSpellIsNotReplacedByATemplate() {
		List<String> logged = logged(() -> {
			loadSpells(BOLT + """
				stone-bolt:
				    template: bolt
				stone-bolt_hit:
				    spell-class: ".buff.DummySpell"
				    description: written
				""");
			return null;
		});

		assertEquals("written", spell("stone-bolt_hit", Spell.class).getDescription());
		assertTrue(logged.stream().anyMatch(line -> line.contains("stone-bolt_hit") && line.contains("already written")), "logged: " + logged);
	}

	@Test
	void errorsSkipOnlyTheSpellThatUsesTheTemplate() {
		List<String> logged = logged(() -> {
			loadSpells(BOLT.replace("description: \"${id} in ${color}\"", "description: \"${id} in ${color} ${missing}\"") + """
				    loop:
				        spells:
				            "${id}":
				                spell-class: ".buff.DummySpell"
				            "${id}_again":
				                template: loop
				broken:
				    template: bolt
				unknown:
				    template: nothing
				looping:
				    template: loop
				fine:
				    spell-class: ".buff.DummySpell"
				""");
			return null;
		});

		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("broken"));
		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("unknown"));
		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("looping"));
		assertNotNull(spell("fine", Spell.class));
		assertTrue(logged.stream().anyMatch(line -> line.contains("'broken'") && line.contains("'missing'")), "logged: " + logged);
		assertTrue(logged.stream().anyMatch(line -> line.contains("'unknown'") && line.contains("unknown template 'nothing'")), "logged: " + logged);
		assertTrue(logged.stream().anyMatch(line -> line.contains("'looping'") && line.contains("uses itself")), "logged: " + logged);
	}

	@Test
	void aPresetGivesItsParametersAndTheSpellsParamsWin() {
		String presets = "        presets:\n            fire:\n                color: FF8000\n                blocks: [magma_block]\n";
		loadSpells(BOLT.replace("            on-hit: []\n", "            on-hit: []\n" + presets) + """
			fire-bolt:
			    template: bolt
			    preset: fire
			blue-fire-bolt:
			    template: bolt
			    preset: fire
			    params:
			        color: 0080FF
			""");

		assertEquals("fire-bolt in FF8000", spell("fire-bolt", Spell.class).getDescription());
		assertEquals(List.of("magma_block"), config().getList("spells.fire-bolt_hit.description", null));
		assertEquals("blue-fire-bolt in 0080FF", spell("blue-fire-bolt", Spell.class).getDescription());
		assertEquals(List.of("magma_block"), config().getList("spells.blue-fire-bolt_hit.description", null));
		assertFalse(config().contains("spells.fire-bolt.preset"));
		assertEquals(List.of(), SpellEngine.services().getUnknownOptions());
	}

	@Test
	void anUnknownPresetSkipsTheSpell() {
		List<String> logged = logged(() -> {
			loadSpells(BOLT + """
				odd-bolt:
				    template: bolt
				    preset: nothing
				""");
			return null;
		});

		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("odd-bolt"));
		assertTrue(logged.stream().anyMatch(line -> line.contains("'odd-bolt'") && line.contains("no preset 'nothing'")), "logged: " + logged);
	}

	@Test
	void unusedOptionsInATemplateAreReported() {
		loadSpells(BOLT.replace("cooldown: 4", "cooldwn: 4") + """
			typo-bolt:
			    template: bolt
			""");

		assertEquals(List.of(new UnknownOption("spells-test.yml", "templates.bolt.spells.${id}.cooldwn", false, "cooldown")),
			SpellEngine.services().getUnknownOptions());
	}

	private List<String> logged(Supplier<Void> action) {
		List<String> logged = new ArrayList<>();
		Handler handler = new Handler() {
			@Override
			public void publish(LogRecord record) {
				logged.add(record.getMessage());
			}

			@Override
			public void flush() {}

			@Override
			public void close() {}
		};

		plugin.getLogger().addHandler(handler);
		try {
			action.get();
		} finally {
			plugin.getLogger().removeHandler(handler);
		}
		return logged;
	}

}
