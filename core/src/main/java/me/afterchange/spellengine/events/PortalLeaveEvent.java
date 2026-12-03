package me.afterchange.spellengine.events;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.spells.instant.PortalSpell;

/**
 * This event is fired whenever an entity leaves a portal from {@link PortalSpell}.
 */
public class PortalLeaveEvent extends PortalEvent {

	public PortalLeaveEvent(LivingEntity entity, Location destination, PortalSpell portalSpell) {
		super(entity, destination, portalSpell);
	}

}
