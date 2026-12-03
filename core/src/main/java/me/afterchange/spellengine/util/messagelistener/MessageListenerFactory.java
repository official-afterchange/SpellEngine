package me.afterchange.spellengine.util.messagelistener;

import org.bukkit.Bukkit;

import me.afterchange.spellengine.util.messagelistener.listeners.*;

public class MessageListenerFactory {

	private MessageListenerFactory() {}

	public static MessageListener create() {
		boolean hasProtocolLib = Bukkit.getPluginManager().isPluginEnabled("ProtocolLib");
		if (hasProtocolLib) return new ProtocolLibListener();
		else return new ConversationBlocker();
	}

}
