package me.afterchange.spellengine.commands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * "/se reload" runs while SpellEngine is not loaded: after a failed load, it is how the fixed configuration gets
 * loaded. The other commands need SpellEngine loaded.
 */
class PlainReloadTest {

	@Test
	void onlyThePlainReloadRunsWhileUnloaded() {
		assertTrue(MagicCommands.isPlainReload("se reload"));
		assertTrue(MagicCommands.isPlainReload("/spellengine reload"));
		assertTrue(MagicCommands.isPlainReload("spellengine:se RELOAD"));
		assertFalse(MagicCommands.isPlainReload("se reload @a"), "the spellbook reload needs SpellEngine loaded");
		assertFalse(MagicCommands.isPlainReload("se cast reload"));
		assertFalse(MagicCommands.isPlainReload("other reload"));
	}

}
