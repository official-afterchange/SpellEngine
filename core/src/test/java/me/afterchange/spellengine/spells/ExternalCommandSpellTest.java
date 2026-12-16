package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import net.kyori.adventure.text.Component;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SharedResource;
import me.afterchange.spellengine.volatilecode.ChatInterceptor;
import me.afterchange.spellengine.util.messagelistener.listeners.PacketMessageListener;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExternalCommandSpell never makes the caster an operator, players cannot pass target selectors to its commands, it
 * blocks the commands of command-to-block, and the chat output it blocks always comes back.
 */
class ExternalCommandSpellTest extends SpellEngineTestBase {

	@Test
	void temporaryOpIsIgnoredAndReported() {
		loadSpells("""
			test-command:
			    spell-class: ".ExternalCommandSpell"
			    temporary-op: true
			    command-to-execute: [version]
			""");

		PlayerMock player = server.addPlayer();
		player.setOp(false);
		Spell spell = spell("test-command", Spell.class);

		spell.hardCast(new SpellData(player));

		assertFalse(player.isOp());
		// The option is reported by its own error, not again as an unused option.
		assertTrue(SpellEngine.services().getUnknownOptions().stream().noneMatch(option -> option.path().endsWith("temporary-op")));
	}


	@Test
	void playerArgumentsWithASelectorAreRefused() {
		loadSpells("""
			test-give:
			    spell-class: ".ExternalCommandSpell"
			    execute-on-console-instead: true
			    command-to-execute: ["give %1 diamond"]
			""");
		PlayerMock player = server.addPlayer();

		spell("test-give", Spell.class).hardCast(new SpellData(player, 1f, new String[] {"@a"}));

		assertEquals("You cannot use target selectors (@) here.", plain(player.nextMessage()));
	}

	@Test
	void selectorsCanBeAllowedPerSpell() {
		loadSpells("""
			test-give:
			    spell-class: ".ExternalCommandSpell"
			    execute-on-console-instead: true
			    allow-target-selectors: true
			    command-to-execute: ["give %1 diamond"]
			""");
		PlayerMock player = server.addPlayer();

		spell("test-give", Spell.class).hardCast(new SpellData(player, 1f, new String[] {"@a"}));

		String message = plain(player.nextMessage());
		assertTrue(message == null || !message.contains("selectors"), message);
	}

	private static String plain(String message) {
		return message == null ? null : message.replaceAll("§.", "");
	}

	private static final String BLOCKING = """
		test-block:
		    spell-class: ".ExternalCommandSpell"
		    command-to-block: [home, "/Spawn"]
		""";

	private boolean blocked(PlayerMock player, String message) {
		PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, message);
		server.getPluginManager().callEvent(event);
		return event.isCancelled();
	}

	@Test
	void theCommandsToBlockAreBlocked() {
		loadSpells(BLOCKING);
		PlayerMock player = server.addPlayer();
		player.setOp(false);

		assertTrue(blocked(player, "/home"));
		assertTrue(blocked(player, "/home base"));
		assertTrue(blocked(player, "/HOME"));
		assertTrue(blocked(player, "/spawn"), "written with its slash and in another case in the configuration");
	}

	@Test
	void otherCommandsAreNotBlocked() {
		loadSpells(BLOCKING);
		PlayerMock player = server.addPlayer();
		player.setOp(false);

		assertFalse(blocked(player, "/homes"), "another command starting with the same name");
		assertFalse(blocked(player, "/warp home"));
	}

	@Test
	void operatorsAreNotBlocked() {
		loadSpells(BLOCKING);
		PlayerMock player = server.addPlayer();
		player.setOp(true);

		assertFalse(blocked(player, "/home"));
	}

	/**
	 * Records which players have their chat output intercepted.
	 */
	private static final class RecordingInterceptor implements ChatInterceptor {

		private final List<Player> intercepted = new ArrayList<>();

		@Override
		public void start(Player player, Predicate<Component> handler) {
			intercepted.add(player);
		}

		@Override
		public void stop(Player player, Runnable onStopped) {
			intercepted.remove(player);
			onStopped.run();
		}

		@Override
		public void shutdown() {
			intercepted.clear();
		}

	}

	@Test
	void theChatComesBackAfterACommandError() throws Exception {
		loadSpells("""
			test-broken:
			    spell-class: ".ExternalCommandSpell"
			    block-chat-output: true
			    command-to-execute: ["DELAY not-a-number", "version"]
			""");

		// The message listener shared by the spells of this class, on a chat interceptor that records.
		RecordingInterceptor interceptor = new RecordingInterceptor();
		Field shared = ExternalCommandSpell.class.getDeclaredField("MESSAGE_LISTENER");
		shared.setAccessible(true);
		Field value = SharedResource.class.getDeclaredField("value");
		value.setAccessible(true);
		value.set(shared.get(null), new PacketMessageListener(interceptor));

		PlayerMock player = server.addPlayer();
		spell("test-broken", Spell.class).hardCast(new SpellData(player));
		assertTrue(interceptor.intercepted.contains(player), "blocked while the commands run");
		server.getScheduler().performTicks(2);

		assertFalse(interceptor.intercepted.contains(player), "the chat of the player is still blocked");
	}

}
