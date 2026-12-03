package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.managers.ConditionManager;

/**
 * This event is fired whenever SpellEngine begins loading conditions.
 */
public class ConditionsLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	private final ConditionManager conditionManager;

	public ConditionsLoadingEvent(SpellEngine plugin, ConditionManager conditionManager) {
		this.plugin = plugin;
		this.conditionManager = conditionManager;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
	}

	public ConditionManager getConditionManager() {
		return conditionManager;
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
