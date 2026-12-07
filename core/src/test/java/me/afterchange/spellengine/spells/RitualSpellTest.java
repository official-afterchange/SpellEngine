package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import org.bukkit.event.player.PlayerInteractEntityEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.instant.RitualSpell;

import static org.junit.jupiter.api.Assertions.*;

class RitualSpellTest extends SpellEngineTestBase {

	// The ritual is checked every 5 ticks and lasts 20 ticks, with 2 participants.
	private static final String SPELLS = """
		test-ritual:
		    spell-class: ".instant.RitualSpell"
		    spell: test-ritual-effect
		    tick-interval: 5
		    ritual-duration: 20
		    req-participants: 2
		    cooldown: 30
		    set-cooldown-immediately: false
		    set-cooldown-for-all: true
		    show-progress-on-exp-bar: false
		    str-ritual-success: "ritual success"
		    str-ritual-failed: "ritual failed"
		    str-ritual-interrupted: "ritual interrupted"
		    str-interrupted: "interrupted"
		test-ritual-effect:
		    spell-class: ".instant.DummySpell"
		    helper-spell: true
		""";

	@Test
	void participantQuittingStopsEveryRitualTheyAreIn() {
		loadSpells(SPELLS);
		RitualSpell ritual = spell("test-ritual", RitualSpell.class);

		PlayerMock first = addCaster();
		PlayerMock second = addCaster();
		PlayerMock participant = addCaster();
		start(ritual, first);
		start(ritual, second);
		join(participant, first);
		join(participant, second);

		// Each ritual the participant is in is stopped. Bukkit logs a listener's exception instead of
		// throwing it, so a failure shows as a ritual left running.
		assertDoesNotThrow(participant::disconnect);
		assertTrue(messages(first).contains("interrupted"));
		assertTrue(messages(second).contains("interrupted"));
	}

	@Test
	void participantDyingStopsEveryRitualTheyAreIn() {
		loadSpells(SPELLS);
		RitualSpell ritual = spell("test-ritual", RitualSpell.class);

		PlayerMock first = addCaster();
		PlayerMock second = addCaster();
		PlayerMock participant = addCaster();
		start(ritual, first);
		start(ritual, second);
		join(participant, first);
		join(participant, second);

		assertDoesNotThrow(() -> participant.setHealth(0));
		assertTrue(messages(first).contains("interrupted"));
		assertTrue(messages(second).contains("interrupted"));
	}

	@Test
	void ritualInterruptedOnItsLastTickDoesNotSucceed() {
		loadSpells(SPELLS);
		RitualSpell ritual = spell("test-ritual", RitualSpell.class);

		PlayerMock caster = addCaster();
		PlayerMock participant = addCaster();
		start(ritual, caster);
		join(participant, caster);

		server.getScheduler().performTicks(15);
		caster.setLocation(caster.getLocation().add(1, 0, 0));
		server.getScheduler().performTicks(5);

		assertEquals(List.of("ritual interrupted"), messages(caster));
		assertFalse(ritual.onCooldown(caster), "the interrupted ritual set its cooldown");
	}

	@Test
	void successfulRitualSetsTheCooldownOfEveryParticipant() {
		loadSpells(SPELLS);
		RitualSpell ritual = spell("test-ritual", RitualSpell.class);

		PlayerMock caster = addCaster();
		PlayerMock participant = addCaster();
		start(ritual, caster);
		join(participant, caster);

		server.getScheduler().performTicks(20);

		assertEquals(List.of("ritual success"), messages(caster));
		assertTrue(ritual.onCooldown(caster));
		assertTrue(ritual.onCooldown(participant), "set-cooldown-for-all did not reach the participant");
	}

	private void start(RitualSpell ritual, PlayerMock caster) {
		ritual.cast(SpellCastState.NORMAL, new SpellData(caster));
	}

	private void join(PlayerMock participant, PlayerMock caster) {
		server.getPluginManager().callEvent(new PlayerInteractEntityEvent(participant, caster));
	}

	private static List<String> messages(PlayerMock player) {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = player.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

}
