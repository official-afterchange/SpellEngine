package me.afterchange.spellengine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spells that cannot be loaded are skipped without stopping the others.
 */
class SpellLoadingTest extends SpellEngineTestBase {

	@Test
	void spellNeedingAMissingPluginIsSkipped() {
		// PasteSpell uses WorldEdit, which is not installed here.
		loadSpells("""
			test-paste:
			    spell-class: ".targeted.PasteSpell"
			    schematic: house
			test-after:
			    spell-class: ".buff.DummySpell"
			""");

		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-paste"));
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-after"));
	}

}
