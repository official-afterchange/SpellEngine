package me.afterchange.spellengine.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.entity.EntityData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.zones.NoMagicZoneManager;
import me.afterchange.spellengine.spelleffects.effecttypes.*;
import me.afterchange.spellengine.events.ParticleProjectileHitEvent;
import me.afterchange.spellengine.util.entity.MobUtil;
import me.afterchange.spellengine.SpellEngineServices;

public class MagicSpellListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	private final NoMagicZoneManager noMagicZoneManager;

	public MagicSpellListener(SpellEngineServices services) {
		this.services = services;
		noMagicZoneManager = services.getNoMagicZoneManager();
	}

	@EventHandler
	public void onSpellTarget(SpellTargetEvent event) {
		// Check if target has noTarget permission / is in noMagicZone / is an invisible marker armorstand
		LivingEntity target = event.getTarget();
		Spell spell = event.getSpell();

		if (target == null)
			return;

		if (isSpellEngineEntity(target)) {
			event.setCancelled(true);
			return;
		}

		if (Perm.NO_TARGET.has(target))  {
			event.setCancelled(true);
			return;
		}

		if (spell != null && noMagicZoneManager != null && noMagicZoneManager.willFizzle(target, spell))
			event.setCancelled(true);
	}

	@EventHandler
	public void onProjectileHit(ParticleProjectileHitEvent event) {
		LivingEntity target = event.getTarget();
		if (target == null) return;
		if (isSpellEngineEntity(target)) event.setCancelled(true);
	}

	/**
	 * This is for backwards compatibility for removing entities in unloaded chunks.
	 * @see Entity#setPersistent(boolean)
	 */
	@EventHandler
	public void onEntitiesLoad(EntitiesLoadEvent event) {
		// The entities load apart from their chunk: when the chunk loads, they are often not there yet.
		for (Entity entity : event.getEntities()) {
			if (!isSpellEngineEntity(entity)) continue;
			entity.remove();
		}
	}

	@EventHandler
	public void onEntityDamage(EntityDamageEvent event) {
		Entity entity = event.getEntity();
		if (!isSpellEngineEntity(entity)) return;
		event.setCancelled(true);
	}

	@EventHandler
	public void onEntityRemove(EntityRemoveEvent event) {
		MobUtil.forEachPassenger(event.getEntity(), passenger -> {
			PersistentDataContainer container = passenger.getPersistentDataContainer();
			if (!container.has(EntityData.MS_PASSENGER)) return;

			if (passenger.isPersistent()) {
				container.remove(EntityData.MS_PASSENGER);
				return;
			}

			passenger.remove();
		});
	}

	@EventHandler
	public void onEntityDismount(EntityDismountEvent event) {
		event.getEntity().getPersistentDataContainer().remove(EntityData.MS_PASSENGER);
	}

	private boolean isSpellEngineEntity(Entity entity) {
		return entity.getScoreboardTags().contains(ArmorStandEffect.ENTITY_TAG) || entity.getScoreboardTags().contains(EntityEffect.ENTITY_TAG);
	}

	@EventHandler
	public void onFireworkDamage(EntityDamageByEntityEvent event) {
		if (!event.getDamager().getPersistentDataContainer().has(FireworksEffect.MS_FIREWORK)) return;
		event.setCancelled(true);
	}

	@EventHandler
	public void onInvPickup(InventoryPickupItemEvent event) {
		if (!event.getItem().getPersistentDataContainer().has(ItemSprayEffect.MS_ITEM_SPRAY)) return;
		event.setCancelled(true);
	}

}
