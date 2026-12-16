package me.afterchange.spellengine;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.config.GeneralSettings;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.magicitems.MagicItems;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Each load of SpellEngine makes its own services, the objects of a load keep them, and the unload closes them.
 */
class SpellEngineServicesTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-services:
			    spell-class: ".buff.DummySpell"
			""");
	}

	@Test
	void eachLoadMakesNewServices() {
		SpellEngineServices first = SpellEngine.services();

		reload();

		assertNotSame(first, SpellEngine.services());
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-services"));
	}

	@Test
	void aSpellKeepsTheServicesOfItsLoad() {
		Spell spell = spell("test-services", Spell.class);
		assertSame(SpellEngine.services(), spell.getServices());

		reload();

		Spell reloaded = spell("test-services", Spell.class);
		assertNotSame(spell, reloaded);
		assertSame(SpellEngine.services(), reloaded.getServices());
		assertNotSame(spell.getServices(), reloaded.getServices());
	}

	@Test
	void theUnloadClosesTheServicesOfItsLoad() {
		SpellEngineServices closed = SpellEngine.services();

		reload();

		assertTrue(closed.getSpellRegistry().getSpells().isEmpty());
		assertNull(closed.getSpellbooks());
		assertNull(closed.getMagicConfig());
		assertNull(closed.getStorageHandler());
		assertNull(closed.getVariableManager());
		assertNull(closed.getModifierListener());
		assertTrue(closed.getMagicItems().isEmpty());
	}

	@Test
	void notLoadedTheServicesHaveTheDefaultOptionsAndNothingElse() {
		plugin.unload();

		SpellEngineServices none = SpellEngine.services();
		assertSame(SpellEngineServices.NONE, none);
		assertSame(GeneralSettings.DEFAULTS, none.getSettings());
		assertTrue(none.getSpellRegistry().getSpells().isEmpty());
		assertNull(none.getStorageHandler());
		assertNull(none.getVariableManager());

		// Nothing is kept for a load that does not exist.
		none.getMagicItems().put("kept", null);
		assertTrue(none.getMagicItems().isEmpty());

		// A second unload, as the server stop does after a failed load, leaves them as they are.
		plugin.unload();
		assertSame(SpellEngineServices.NONE, SpellEngine.services());
	}

	@Test
	void theMagicItemsAreThoseOfTheCurrentLoad() {
		assertSame(SpellEngine.services().getMagicItems(), MagicItems.getMagicItems());

		reload();

		assertSame(SpellEngine.services().getMagicItems(), MagicItems.getMagicItems());
	}

	@Test
	void theUnloadStopsTheAnimationsOfItsLoad() {
		AtomicInteger ticks = new AtomicInteger();
		SpellAnimation animation = new SpellAnimation(1, true) {
			@Override
			protected void onTick(int tick) {
				ticks.incrementAndGet();
			}
		};

		server.getScheduler().performTicks(3);
		int played = ticks.get();
		assertTrue(played > 0);
		assertTrue(SpellEngine.services().getAnimations().contains(animation));

		reload();
		server.getScheduler().performTicks(3);

		assertEquals(played, ticks.get());
		assertFalse(SpellEngine.services().getAnimations().contains(animation));
	}

}
