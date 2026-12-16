package me.afterchange.spellengine.util.messagelistener.listeners;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.messagelistener.MessageListener;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Used when this server version cannot intercept chat packets: chat output is neither blocked nor recorded.
 * A warning is logged the first time a spell asks for it.
 */
public class UnsupportedMessageListener implements MessageListener {

	private boolean warned;

	@Override
	public void addPlayer(Player player, ListenerData data) {
		if (warned || (!data.blockChatOutput() && data.storeChatOutput() == null)) return;

		warned = true;
		MagicLog.error("'block-chat-output' and 'store-chat-output' of ExternalCommandSpell are not supported on this server version.");
	}

	@Override
	public void removePlayer(Player player) {
	}

	@Override
	public void turnOff() {
	}

}
