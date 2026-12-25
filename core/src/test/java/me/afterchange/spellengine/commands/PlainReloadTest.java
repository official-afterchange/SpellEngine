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
		assertTrue(MagicCommands.runsUnloaded("se reload"));
		assertTrue(MagicCommands.runsUnloaded("/spellengine reload"));
		assertTrue(MagicCommands.runsUnloaded("spellengine:se RELOAD"));
		assertTrue(MagicCommands.runsUnloaded("se validate"));
		assertFalse(MagicCommands.runsUnloaded("se reload @a"), "the spellbook reload needs SpellEngine loaded");
		assertFalse(MagicCommands.runsUnloaded("se cast reload"));
		assertFalse(MagicCommands.runsUnloaded("other reload"));
	}

}
