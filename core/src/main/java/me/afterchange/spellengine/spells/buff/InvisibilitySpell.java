package me.afterchange.spellengine.spells.buff;

import me.afterchange.spellengine.util.SharedResource;
import java.util.*;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;

import org.bukkit.entity.*;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;

import io.papermc.paper.event.player.PlayerTrackEntityEvent;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.runtime.MagicEvents;

public class InvisibilitySpell extends BuffSpell {

	// Shared by every spell of this class: created by the first, unregistered when the last turns off.
	private static final SharedResource<InvisibilityManager> MANAGER = new SharedResource<>(HandlerList::unregisterAll);

	private final ConfigData<Double> mobRadius;

	private final ConfigData<Boolean> preventPickups;

	public InvisibilitySpell(MagicConfig config, String spellName) {
		super(config, spellName);

		mobRadius = getConfigDataDouble("mob-radius", 30);

		preventPickups = getConfigDataBoolean("prevent-pickups", true);

		MANAGER.acquire(InvisibilityManager::new);
	}

	@Override
	public boolean castBuff(SpellData data) {
		MANAGER.get().castBuff(this, data.target(), mobRadius.get(data), preventPickups.get(data));
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		// The shared manager is gone once every InvisibilitySpell is turned off.
		return MANAGER.get() != null && MANAGER.get().isActive(this, entity);
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		if (MANAGER.get() != null) MANAGER.get().turnOffBuff(this, entity);
	}

	@Override
	protected void turnOff() {
		super.turnOff();

		MANAGER.release();
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return MANAGER.get() != null ? MANAGER.get().getActiveEntities(this) : Collections.emptyList();
	}

	private static class InvisibilityManager implements Listener {

		private final Map<UUID, InvisibilityData> entities = new Object2ObjectArrayMap<>();

		public InvisibilityManager() {
			MagicEvents.register(this);
		}

		public void castBuff(InvisibilitySpell spell, LivingEntity caster, double radius, boolean preventPickups) {
			InvisibilityData data = entities.computeIfAbsent(caster.getUniqueId(), uuid -> {
				PlayerUtil.forEachPlayerOnline(player -> player.hideEntity(SpellEngine.getInstance(), caster));
				return new InvisibilityData();
			});

			data.spells.put(spell.internalName, preventPickups);
			data.preventPickups |= preventPickups;

			radius = Math.min(radius, SpellEngine.services().getSettings().getGlobalRadius());
			for (Entity entity : caster.getNearbyEntities(radius, radius, radius)) {
				if (!(entity instanceof Mob mob)) continue;

				LivingEntity target = mob.getTarget();
				if (target == null || !target.equals(caster)) continue;

				mob.setTarget(null);
			}
		}

		public boolean isActive(InvisibilitySpell spell, LivingEntity entity) {
			InvisibilityData data = entities.get(entity.getUniqueId());
			return data != null && data.spells.containsKey(spell.internalName);
		}

		public Collection<UUID> getActiveEntities(InvisibilitySpell spell) {
			return entities.entrySet().stream()
				.filter(entry -> entry.getValue().spells.containsKey(spell.internalName))
				.map(Map.Entry::getKey)
				.toList();
		}

		public void turnOffBuff(InvisibilitySpell spell, LivingEntity entity) {
			UUID uuid = entity.getUniqueId();
			InvisibilityData data = entities.get(uuid);

			boolean preventPickups = data.spells.removeBoolean(spell.internalName);
			if (data.spells.isEmpty()) {
				entities.remove(uuid);
				PlayerUtil.forEachPlayerOnline(player -> player.showEntity(SpellEngine.getInstance(), entity));
				return;
			}

			if (preventPickups && data.preventPickups) {
				data.preventPickups = false;

				var it = data.spells.values().iterator();
				while (it.hasNext()) {
					if (it.nextBoolean()) {
						data.preventPickups = true;
						break;
					}
				}
			}
		}

		@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
		public void onEntityItemPickup(EntityPickupItemEvent event) {
			InvisibilityData data = entities.get(event.getEntity().getUniqueId());
			if (data == null || !data.preventPickups) return;

			event.setCancelled(true);
		}

		@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
		public void onEntityTarget(EntityTargetLivingEntityEvent event) {
			LivingEntity target = event.getTarget();
			if (target == null || !entities.containsKey(target.getUniqueId())) return;

			event.setCancelled(true);
		}

		@EventHandler(priority = EventPriority.LOWEST)
		public void onTrack(PlayerTrackEntityEvent event) {
			Entity entity = event.getEntity();
			if (!(entity instanceof LivingEntity caster) || !entities.containsKey(caster.getUniqueId())) return;

			event.setCancelled(true);
			event.getPlayer().hideEntity(SpellEngine.getInstance(), caster);
		}

	}

	private static class InvisibilityData {

		private final Object2BooleanArrayMap<String> spells = new Object2BooleanArrayMap<>();
		private boolean preventPickups;

	}

}
