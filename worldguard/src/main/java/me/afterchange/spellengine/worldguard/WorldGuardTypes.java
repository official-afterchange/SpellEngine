package me.afterchange.spellengine.worldguard;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;

import me.afterchange.spellengine.events.ConditionsLoadingEvent;
import me.afterchange.spellengine.events.NoMagicZonesLoadingEvent;
import me.afterchange.spellengine.util.managers.ConditionManager;
import me.afterchange.spellengine.worldguard.zones.NoMagicZoneWorldGuard;
import me.afterchange.spellengine.worldguard.conditions.InRegionCondition;
import me.afterchange.spellengine.worldguard.conditions.WorldGuardStateFlagCondition;
import me.afterchange.spellengine.worldguard.conditions.WorldGuardBooleanFlagCondition;
import me.afterchange.spellengine.worldguard.conditions.WorldGuardRegionMembershipCondition;

/**
 * Adds the WorldGuard conditions and the worldguard no-magic zone type to SpellEngine, on each of its loads.
 */
public class WorldGuardTypes implements Listener {

	@EventHandler
	public void onConditionsLoading(ConditionsLoadingEvent event) {
		ConditionManager manager = event.getConditionManager();
		manager.addCondition(InRegionCondition.class);
		manager.addCondition(WorldGuardRegionMembershipCondition.class);
		manager.addCondition(WorldGuardBooleanFlagCondition.class);
		manager.addCondition(WorldGuardStateFlagCondition.class);
	}

	@EventHandler
	public void onZonesLoading(NoMagicZonesLoadingEvent event) {
		event.getZoneManager().addZoneType(NoMagicZoneWorldGuard.class);
	}

}
