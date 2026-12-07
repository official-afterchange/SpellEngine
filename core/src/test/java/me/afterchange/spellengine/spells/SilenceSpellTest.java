package me.afterchange.spellengine.spells;

import java.util.HashSet;
import java.util.concurrent.atomic.AtomicReference;

import net.kyori.adventure.text.Component;

import org.junit.jupiter.api.Test;

import org.bukkit.Bukkit;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.targeted.SilenceSpell;

import static org.junit.jupiter.api.Assertions.*;

class SilenceSpellTest extends SpellEngineTestBase {

	@Test
	void chatOfASilencedPlayerIsDeniedOnTheMainThread() throws Exception {
		loadSpells("""
			test-silence:
			    spell-class: ".targeted.SilenceSpell"
			    prevent-chat: true
			    duration: 200
			    str-silenced: "silenced"
			""");
		PlayerMock caster = addCaster();
		PlayerMock target = server.addPlayer();
		spell("test-silence", SilenceSpell.class).castAtEntity(new SpellData(caster, target, 1f));
		while (target.nextMessage() != null);

		Component text = Component.text("hello");
		AsyncChatEvent event = new AsyncChatEvent(true, target, new HashSet<>(), ChatRenderer.defaultRenderer(), text, text, null);
		AtomicReference<Throwable> failure = new AtomicReference<>();
		Thread chatThread = new Thread(() -> {
			try {
				Bukkit.getPluginManager().callEvent(event);
			} catch (Throwable t) {
				failure.set(t);
			}
		});
		chatThread.start();
		chatThread.join();

		assertNull(failure.get());
		assertTrue(event.isCancelled());
		assertNull(target.nextMessage(), "the denial ran off the main thread");

		server.getScheduler().performOneTick();
		assertEquals("silenced", target.nextMessage().replaceAll("§.", ""));
	}

}
