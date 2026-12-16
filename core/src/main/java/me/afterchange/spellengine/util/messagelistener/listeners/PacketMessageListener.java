package me.afterchange.spellengine.util.messagelistener.listeners;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.ChatInterceptor;
import me.afterchange.spellengine.util.messagelistener.MessageListener;
import me.afterchange.spellengine.util.text.ComponentUtil;

/**
 * Blocks and records chat output by intercepting chat packets with SpellEngine's internal network handler.
 */
public class PacketMessageListener implements MessageListener {

	private final ChatInterceptor interceptor;
	private final Map<UUID, Recording> recordings = new ConcurrentHashMap<>();

	public PacketMessageListener(ChatInterceptor interceptor) {
		this.interceptor = interceptor;
	}

	@Override
	public void addPlayer(Player player, ListenerData data) {
		Recording recording = new Recording(data);
		recordings.put(player.getUniqueId(), recording);

		interceptor.start(player, message -> {
			if (data.storeChatOutput() != null) recording.record(ComponentUtil.getPlainString(message));
			return data.blockChatOutput();
		});
	}

	@Override
	public void removePlayer(Player player) {
		Recording recording = recordings.remove(player.getUniqueId());
		if (recording == null) return;

		interceptor.stop(player, () -> {
			String variable = recording.data.storeChatOutput();
			if (variable == null) return;

			// Called on the network thread: store the output on the main thread.
			String output = recording.output();
			MagicScheduler.runLater(() -> SpellEngine.services().getVariableManager().set(variable, player, output), 0);
		});

		// Sent after stopping, so it is not blocked itself.
		ListenerData data = recording.data;
		if (data.blockChatOutput() && data.strBlockedOutput() != null && !data.strBlockedOutput().isEmpty())
			player.sendMessage(ComponentUtil.getMiniMessage(data.strBlockedOutput()));
	}

	@Override
	public void turnOff() {
		interceptor.shutdown();
		recordings.clear();
	}

	private static final class Recording {

		private final ListenerData data;
		private final StringBuilder recorded = new StringBuilder();

		private Recording(ListenerData data) {
			this.data = data;
		}

		private synchronized void record(String message) {
			if (!recorded.isEmpty()) recorded.append("\n");
			recorded.append(message);
		}

		private synchronized String output() {
			return recorded.toString();
		}

	}

}
