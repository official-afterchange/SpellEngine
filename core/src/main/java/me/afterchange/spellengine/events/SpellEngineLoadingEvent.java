package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;

/**
 * This event is fired whenever SpellEngine begins loading, either after the server first starts,
 * after a server reload (/reload), or after an internal reload (/se reload).
 *
 */
public class SpellEngineLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	public SpellEngineLoadingEvent(SpellEngine plugin) {
		this.plugin = plugin;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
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
