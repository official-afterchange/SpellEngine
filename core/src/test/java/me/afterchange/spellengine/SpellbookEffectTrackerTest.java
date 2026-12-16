package me.afterchange.spellengine;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.spelleffects.EffectPosition;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The effects a spell plays on a player are cancelled when the player loses the spell.
 */
class SpellbookEffectTrackerTest extends SpellEngineTestBase {

	@Test
	void addingAKnownSpellAgainKeepsItsRunningEffects() {
		loadSpells("""
			test-spell:
			    spell-class: ".buff.DummySpell"
			""");
		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		Spell spell = spell("test-spell", Spell.class);

		spellbook.addSpell(spell);

		// What playSpellEffects records for an effect that lasts.
		AtomicBoolean cancelled = new AtomicBoolean();
		spell.callbacks.get(player.getUniqueId().toString()).get(EffectPosition.CASTER).add(() -> cancelled.set(true));

		spellbook.addSpell(spell);
		spellbook.removeSpell(spell);

		assertTrue(cancelled.get(), "the effect started before the spell was added again was never cancelled");
	}

}
