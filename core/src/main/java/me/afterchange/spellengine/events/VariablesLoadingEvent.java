package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.managers.VariableManager;

/**
 * This event is fired whenever SpellEngine begins loading variables.
 */
public class VariablesLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	private final VariableManager variableManager;

	public VariablesLoadingEvent(SpellEngine plugin, VariableManager variableManager) {
		this.plugin = plugin;
		this.variableManager = variableManager;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
	}

	public VariableManager getVariableManager() {
		return variableManager;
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
