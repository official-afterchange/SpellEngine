package me.afterchange.spellengine;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.spells.RandomSpell;
import me.afterchange.spellengine.util.config.MagicConfig;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A spell that fails a loading step is reported, and the load goes on with the other spells.
 */
class SpellInitializeErrorsTest extends SpellEngineTestBase {

	/**
	 * Fails to initialize and to turn off, like a misconfigured spell.
	 */
	public static class FailingSpell extends InstantSpell {

		public FailingSpell(MagicConfig config, String spellName) {
			super(config, spellName);
		}

		@Override
		protected void initialize() {
			super.initialize();
			throw new IllegalStateException("broken on purpose");
		}

		@Override
		protected void turnOff() {
			super.turnOff();
			throw new IllegalStateException("broken on purpose");
		}

		@Override
		public CastResult cast(SpellData data) {
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

	}

	/**
	 * Remembers that it was initialized and turned off.
	 */
	public static class RecordingSpell extends InstantSpell {

		boolean initialized;
		boolean turnedOff;

		public RecordingSpell(MagicConfig config, String spellName) {
			super(config, spellName);
		}

		@Override
		protected void initialize() {
			super.initialize();
			initialized = true;
		}

		@Override
		protected void turnOff() {
			super.turnOff();
			turnedOff = true;
		}

		@Override
		public CastResult cast(SpellData data) {
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

	}

	private static final String SPELLS = """
		test-a-failing:
		    spell-class: "me.afterchange.spellengine.SpellInitializeErrorsTest$FailingSpell"
		test-z-recording:
		    spell-class: "me.afterchange.spellengine.SpellInitializeErrorsTest$RecordingSpell"
		""";

	@Test
	void aSpellFailingToInitializeDoesNotStopTheLoad() {
		// loadSpells fails if SpellEngine is not loaded afterwards.
		loadSpells(SPELLS);

		assertTrue(spell("test-z-recording", RecordingSpell.class).initialized);
		assertNotNull(SpellEngine.services().getVariableManager(), "the variables are loaded after the spells");
		assertNotNull(SpellEngine.services().getPassiveManager(), "the passive triggers are the last step");
	}

	@Test
	void aSpellFailingToTurnOffDoesNotStopTheUnload() {
		loadSpells(SPELLS);
		RecordingSpell recording = spell("test-z-recording", RecordingSpell.class);

		assertDoesNotThrow(plugin::unload);

		assertTrue(recording.turnedOff);
		assertFalse(SpellEngine.isLoaded());
		plugin.load();
		server.getScheduler().performOneTick();
	}

	@Test
	void aRandomSpellWithoutSpellsDoesNotStopTheLoad() {
		loadSpells("""
			test-random:
			    spell-class: ".RandomSpell"
			""");

		assertNotNull(spell("test-random", RandomSpell.class));
	}

	@Test
	void aRandomSpellOptionWithoutWeightIsSkipped() {
		loadSpells("""
			test-target:
			    spell-class: "me.afterchange.spellengine.SpellInitializeErrorsTest$RecordingSpell"
			test-random:
			    spell-class: ".RandomSpell"
			    spells:
			        - test-target
			        - test-target 5
			""");

		assertNotNull(spell("test-random", RandomSpell.class));
		assertTrue(spell("test-target", RecordingSpell.class).initialized);
	}

}
