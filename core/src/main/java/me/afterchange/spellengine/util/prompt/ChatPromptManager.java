package me.afterchange.spellengine.util.prompt;

import java.util.Map;
import java.util.UUID;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import io.papermc.paper.event.player.AsyncChatEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.runtime.MagicEvents;

/**
 * Asks players {@link ChatPrompt}s and reads their answers from chat. While a player has a prompt, their chat
 * messages are answers: they are not sent to the chat. A player asked several prompts answers them in order.
 * <p>
 * Prompts are started and answered on the main thread. Chat events are only checked on the chat thread.
 */
public class ChatPromptManager implements Listener {

	// Changed on the main thread only; read on the chat thread to know whether a message is an answer.
	private final Map<UUID, Deque<Session>> sessions = new ConcurrentHashMap<>();

	public ChatPromptManager() {
		MagicEvents.register(this);
	}

	/**
	 * Asks the player a prompt, after the prompts they were already asked.
	 */
	public void start(Player player, ChatPrompt prompt, SpellData data) {
		Session session = new Session(player, prompt, data);

		Deque<Session> queue = sessions.computeIfAbsent(player.getUniqueId(), uuid -> new ArrayDeque<>());
		queue.add(session);
		if (queue.peek() == session) begin(session);
	}

	/**
	 * @return whether the player is answering a prompt
	 */
	public boolean isPrompted(Player player) {
		return sessions.containsKey(player.getUniqueId());
	}

	/**
	 * Ends every prompt and unregisters the listener.
	 */
	public void stop() {
		sessions.values().forEach(queue -> queue.forEach(Session::cancelTimeout));
		sessions.clear();
		HandlerList.unregisterAll(this);
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onChat(AsyncChatEvent event) {
		Player player = event.getPlayer();
		if (!sessions.containsKey(player.getUniqueId())) return;

		event.setCancelled(true);
		String input = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());
		MagicScheduler.runLater(() -> answer(player, input), 0);
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		Deque<Session> queue = sessions.remove(event.getPlayer().getUniqueId());
		if (queue != null) queue.forEach(Session::cancelTimeout);
	}

	void answer(Player player, String input) {
		Deque<Session> queue = sessions.get(player.getUniqueId());
		if (queue == null) return;

		Session session = queue.peek();
		if (session == null) return;
		ChatPrompt prompt = session.prompt;

		if (prompt.localEcho()) player.sendMessage(ComponentUtil.getMiniMessage(prompt.prefix()).append(Component.text(input)));

		if (input.equals(prompt.escapeSequence())) {
			next(player, session);
			return;
		}

		if (!prompt.validator().test(input)) {
			// Ask again, with a new timeout.
			begin(session);
			return;
		}

		if (prompt.variable() != null) SpellEngine.services().getVariableManager().set(prompt.variable(), player.getName(), input);
		next(player, session);
	}

	private void begin(Session session) {
		String message = session.prompt.prefix() + session.prompt.text();
		if (!message.isEmpty()) session.player.sendMessage(ComponentUtil.getMiniMessage(message, session.player, session.data));

		session.cancelTimeout();
		int timeout = session.prompt.timeoutTicks();
		if (timeout > 0) session.timeoutTask = MagicScheduler.runLater(() -> next(session.player, session), timeout);
	}

	/**
	 * Ends the session, if it is still the player's current one, and asks the next prompt.
	 */
	private void next(Player player, Session session) {
		Deque<Session> queue = sessions.get(player.getUniqueId());
		if (queue == null || queue.peek() != session) return;

		session.cancelTimeout();
		queue.poll();

		Session nextSession = queue.peek();
		if (nextSession == null) sessions.remove(player.getUniqueId());
		else begin(nextSession);
	}

	private static final class Session {

		private final Player player;
		private final ChatPrompt prompt;
		private final SpellData data;

		private int timeoutTask = -1;

		private Session(Player player, ChatPrompt prompt, SpellData data) {
			this.player = player;
			this.prompt = prompt;
			this.data = data;
		}

		private void cancelTimeout() {
			if (timeoutTask == -1) return;
			MagicScheduler.cancel(timeoutTask);
			timeoutTask = -1;
		}

	}

}
