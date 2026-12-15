package me.afterchange.spellengine.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.zones.NoMagicZoneManager;

/**
 * Fired on each load, before the no-magic zones of zones.yml are read: add zone types here with
 * {@link NoMagicZoneManager#addZoneType(Class)}.
 */
public class NoMagicZonesLoadingEvent extends Event {

	private static final HandlerList handlers = new HandlerList();

	private final SpellEngine plugin;

	private final NoMagicZoneManager zoneManager;

	public NoMagicZonesLoadingEvent(SpellEngine plugin, NoMagicZoneManager zoneManager) {
		this.plugin = plugin;
		this.zoneManager = zoneManager;
	}

	/**
	 * Gets the instance of the SpellEngine plugin
	 * @return plugin instance
	 */
	public SpellEngine getPlugin() {
		return plugin;
	}

	public NoMagicZoneManager getZoneManager() {
		return zoneManager;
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
