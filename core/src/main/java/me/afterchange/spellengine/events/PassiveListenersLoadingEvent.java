package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.managers.PassiveManager;

/**
 * This event is fired whenever SpellEngine begins loading passive listeners.
 */
public class PassiveListenersLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	private final PassiveManager passiveManager;

	public PassiveListenersLoadingEvent(SpellEngine plugin, PassiveManager passiveManager) {
		this.plugin = plugin;
		this.passiveManager = passiveManager;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
	}

	public PassiveManager getPassiveManager() {
		return passiveManager;
	}

	@NotNull
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
