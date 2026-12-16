package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import io.papermc.paper.event.player.AsyncChatEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.targeted.ConversationSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ConversationSpell asks a question in chat and stores the player's answer in a variable.
 */
class ConversationSpellTest extends SpellEngineTestBase {

	private PlayerMock player;

	@BeforeEach
	void setUp() {
		loadSpells("""
			variables:
			    answer:
			        type: playerstring
			test-yes-no:
			    spell-class: ".targeted.ConversationSpell"
			    target-self: true
			    conversation:
			        prefix: "[Quest] "
			        timeout-seconds: 2
			        escape-sequence: "Exit"
			        first-prompt:
			            prompt-type: fixed-set
			            prompt-text: "Yes or No?"
			            options: ["Yes", "No"]
			            variable-name: answer
			test-number:
			    spell-class: ".targeted.ConversationSpell"
			    target-self: true
			    conversation:
			        local-echo: false
			        first-prompt:
			            prompt-type: regex
			            prompt-text: "A number?"
			            regexp: "[0-9]+"
			            variable-name: answer
			test-game-mode:
			    spell-class: ".targeted.ConversationSpell"
			    target-self: true
			    conversation:
			        local-echo: false
			        first-prompt:
			            prompt-type: enum
			            prompt-text: "A game mode?"
			            enum-class: org.bukkit.GameMode
			            variable-name: answer
			""");

		player = addCaster();
	}

	private void cast(String spellName) {
		spell(spellName, ConversationSpell.class).hardCast(new SpellData(player));
	}

	private void say(String message) {
		player.chat(message);
		server.getScheduler().waitAsyncEventsFinished();
		server.getScheduler().performOneTick();
	}

	private String answer() {
		return SpellEngine.services().getVariableManager().getStringValue("answer", player);
	}

	private List<String> messages() {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = player.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

	@Test
	void aValidAnswerIsStored() {
		cast("test-yes-no");
		assertEquals(List.of("[Quest] Yes or No?"), messages());

		say("Yes");

		assertEquals("Yes", answer());
		assertEquals(List.of("[Quest] Yes"), messages(), "the answer is echoed");
	}

	@Test
	void anInvalidAnswerAsksAgain() {
		cast("test-yes-no");
		messages();

		say("Maybe");
		assertEquals(List.of("[Quest] Maybe", "[Quest] Yes or No?"), messages());
		assertNotEquals("Maybe", answer());

		say("No");
		assertEquals("No", answer());
	}

	@Test
	void theAnswerIsNotSentToTheChat() {
		List<Boolean> cancelled = new ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler(priority = EventPriority.MONITOR)
			public void onChat(AsyncChatEvent event) {
				cancelled.add(event.isCancelled());
			}
		}, plugin);
		cast("test-yes-no");

		say("Yes");
		// The prompt is over: chat works again.
		say("Hello");

		assertEquals(List.of(true, false), cancelled);
		assertEquals("Yes", answer());
	}

	@Test
	void theEscapeSequenceEndsThePrompt() {
		cast("test-yes-no");

		say("Exit");
		say("Yes");

		assertNotEquals("Yes", answer());
	}

	@Test
	void thePromptEndsAfterTheTimeout() {
		cast("test-yes-no");

		server.getScheduler().performTicks(2 * 20 + 1);
		say("Yes");

		assertNotEquals("Yes", answer());
	}

	@Test
	void regexPrompt() {
		cast("test-number");
		messages();

		say("abc");
		assertEquals(List.of("A number?"), messages(), "asked again, without echo");

		say("42");
		assertEquals("42", answer());
	}

	@Test
	void enumPrompt() {
		cast("test-game-mode");

		say("FLYING");
		say("CREATIVE");

		assertEquals("CREATIVE", answer());
	}

	@Test
	void promptsAreAskedInOrder() {
		cast("test-number");
		cast("test-yes-no");
		assertEquals(List.of("A number?"), messages(), "the second prompt waits");

		say("7");
		assertEquals("7", answer());
		assertEquals(List.of("[Quest] Yes or No?"), messages());

		say("No");
		assertEquals("No", answer());
	}

	@Test
	void quittingEndsThePrompt() {
		cast("test-yes-no");

		player.disconnect();
		player.reconnect();
		say("Yes");

		assertNotEquals("Yes", answer());
	}

	@Test
	void invalidPromptsAreReported() {
		loadSpells("""
			test-no-section:
			    spell-class: ".targeted.ConversationSpell"
			test-bad-regex:
			    spell-class: ".targeted.ConversationSpell"
			    conversation:
			        first-prompt:
			            prompt-type: regex
			            regexp: "[0-9"
			test-not-enum:
			    spell-class: ".targeted.ConversationSpell"
			    conversation:
			        first-prompt:
			            prompt-type: enum
			            enum-class: org.bukkit.potion.PotionEffectType
			""");

		// Loaded, but casting does nothing.
		for (String name : List.of("test-no-section", "test-bad-regex", "test-not-enum")) {
			assertDoesNotThrow(() -> spell(name, ConversationSpell.class).hardCast(new SpellData(player)));
		}
		assertTrue(messages().isEmpty());
	}

}
