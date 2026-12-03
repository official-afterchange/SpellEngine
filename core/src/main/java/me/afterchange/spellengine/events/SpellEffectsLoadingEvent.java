package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.managers.SpellEffectManager;

/**
 * This event is fired whenever SpellEngine begins loading spell effects.
 */
public class SpellEffectsLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	private final SpellEffectManager spellEffectManager;

	public SpellEffectsLoadingEvent(SpellEngine plugin, SpellEffectManager spellEffectManager) {
		this.plugin = plugin;
		this.spellEffectManager = spellEffectManager;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
	}

	public SpellEffectManager getSpellEffectManager() {
		return spellEffectManager;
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
