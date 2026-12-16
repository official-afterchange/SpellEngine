package me.afterchange.spellengine.listeners;

import java.util.HashSet;
import java.util.concurrent.atomic.AtomicReference;

import net.kyori.adventure.text.Component;

import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Casting spells by typing their incantation in chat or as a command.
 */
class IncantationTest extends SpellEngineTestBase {

	private PlayerMock player;
	private Spell spell;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-incanted:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    cooldown: 60
			    incantations: [abracadabra, "/shazam"]
			""");
		player = addCaster();
		spell = spell("test-incanted", Spell.class);
		SpellEngine.services().getSpellbook(player).addSpell(spell);
	}

	@Test
	void chatFromAnotherThreadCastsOnTheMainThread() throws Exception {
		AtomicReference<Throwable> failure = new AtomicReference<>();
		Thread chatThread = new Thread(() -> {
			try {
				Bukkit.getPluginManager().callEvent(chat("abracadabra", true));
			} catch (Throwable t) {
				failure.set(t);
			}
		});
		chatThread.start();
		chatThread.join();

		assertNull(failure.get());
		assertFalse(spell.onCooldown(player), "nothing is cast off the main thread");

		server.getScheduler().performOneTick();

		assertTrue(spell.onCooldown(player));
	}

	@Test
	void chatOnTheMainThreadCastsAtOnce() {
		Bukkit.getPluginManager().callEvent(chat("ABRACADABRA", false));

		assertTrue(spell.onCooldown(player));
	}

	@Test
	void otherMessagesCastNothing() {
		Bukkit.getPluginManager().callEvent(chat("hello", false));
		server.getScheduler().performOneTick();

		assertFalse(spell.onCooldown(player));
	}

	@Test
	void unknownSpellsAreNotCast() {
		PlayerMock stranger = server.addPlayer();
		Component text = Component.text("abracadabra");

		Bukkit.getPluginManager().callEvent(new AsyncChatEvent(false, stranger, new HashSet<>(), ChatRenderer.defaultRenderer(), text, text, null));

		assertFalse(spell.onCooldown(stranger));
	}

	@Test
	void chatDuringAReloadIsIgnored() {
		plugin.unload();

		assertDoesNotThrow(() -> Bukkit.getPluginManager().callEvent(chat("abracadabra", false)));

		plugin.load();
	}

	@Test
	void commandIncantationIsCancelledThenCast() {
		PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, "/shazam");
		Bukkit.getPluginManager().callEvent(event);

		assertTrue(event.isCancelled());
		assertFalse(spell.onCooldown(player));

		server.getScheduler().performOneTick();
		assertTrue(spell.onCooldown(player));
	}

	private AsyncChatEvent chat(String message, boolean async) {
		Component text = Component.text(message);
		return new AsyncChatEvent(async, player, new HashSet<>(), ChatRenderer.defaultRenderer(), text, text, null);
	}

}
