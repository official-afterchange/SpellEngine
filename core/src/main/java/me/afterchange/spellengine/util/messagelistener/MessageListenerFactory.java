package me.afterchange.spellengine.util.messagelistener;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.ChatInterceptor;
import me.afterchange.spellengine.util.messagelistener.listeners.*;

public class MessageListenerFactory {

	private MessageListenerFactory() {}

	public static MessageListener create() {
		ChatInterceptor interceptor = SpellEngine.services().getVolatileCodeHandler().getChatInterceptor();
		if (interceptor != null) return new PacketMessageListener(interceptor);

		// Unsupported server version: chat output can be neither blocked nor recorded.
		return new UnsupportedMessageListener();
	}

}
