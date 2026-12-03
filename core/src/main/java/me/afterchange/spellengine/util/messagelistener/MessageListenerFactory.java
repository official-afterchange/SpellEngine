package me.afterchange.spellengine.util.messagelistener;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.ChatInterceptor;
import me.afterchange.spellengine.util.messagelistener.listeners.*;

public class MessageListenerFactory {

	private MessageListenerFactory() {}

	public static MessageListener create() {
		ChatInterceptor interceptor = SpellEngine.getVolatileCodeHandler().getChatInterceptor();
		if (interceptor != null) return new PacketMessageListener(interceptor);

		// Unsupported server version: only blocks the output of some commands.
		return new ConversationBlocker();
	}

}
