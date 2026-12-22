package me.afterchange.spellengine.spells.passive;

import org.bukkit.event.HandlerList;
import me.afterchange.spellengine.util.SharedResource;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.HashSet;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;

import org.bukkit.entity.Arrow;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.util.magicitems.MagicItemDataParser;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;

@Name("missarrow")
public class MissArrowListener extends PassiveListener {

	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<ArrowTracker> ARROW_TRACKER = new SharedResource<>(listener -> HandlerList.unregisterAll(listener));

	private final Set<MagicItemData> items = new HashSet<>();

	@Override
	public void initialize(@NotNull String var) {
		ARROW_TRACKER.acquire(() -> {
			ArrowTracker created = new ArrowTracker();
			MagicEvents.register(created);
			return created;
		});

		if (var.isEmpty()) return;

		for (String s : var.split(MagicItemDataParser.DATA_REGEX)) {
			s = s.trim();

			MagicItemData itemData = MagicItems.getMagicItemDataFromString(s);
			if (itemData == null) {
				MagicLog.error("Invalid magic item '" + s + "' in missarrow trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				continue;
			}

			items.add(itemData);
		}
	}

	@Override
	public void turnOff() {
		ARROW_TRACKER.release();
	}

	@OverridePriority
	@EventHandler
	public void onHit(ProjectileHitEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (event.getHitBlock() == null) return;
		if (!(event.getEntity() instanceof Arrow arrow) || !ARROW_TRACKER.get().isTracking(arrow, this)) return;
		if (!(arrow.getShooter() instanceof LivingEntity caster) || !canTrigger(caster)) return;

		ARROW_TRACKER.get().removeTracking(arrow, this);

		if (!items.isEmpty()) {
			ItemStack weapon = arrow.getWeapon();
			if (weapon == null) return;

			MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(weapon);
			if (itemData == null || !contains(itemData)) return;
		}

		passiveSpell.activate(caster, arrow.getLocation());
	}

	private boolean contains(MagicItemData itemData) {
		for (MagicItemData data : items)
			if (data.matches(itemData))
				return true;

		return false;
	}

	private static class ArrowTracker implements Listener {

		private final Multimap<UUID, MissArrowListener> untracked = HashMultimap.create();
		private final Set<UUID> tracking = new HashSet<>();

		@EventHandler
		public void onShoot(ProjectileLaunchEvent event) {
			if (!(event.getEntity() instanceof Arrow arrow)) return;
			if (!(arrow.getShooter() instanceof LivingEntity)) return;

			tracking.add(arrow.getUniqueId());
		}

		@EventHandler
		public void onRemove(EntityRemoveEvent event) {
			UUID uuid = event.getEntity().getUniqueId();
			tracking.remove(uuid);
			untracked.removeAll(uuid);
		}

		@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
		public void onDamage(EntityDamageByEntityEvent event) {
			// The arrow that hit, not the entity it hit: it did not miss.
			UUID uuid = event.getDamager().getUniqueId();
			tracking.remove(uuid);
			untracked.removeAll(uuid);
		}

		public boolean isTracking(Arrow arrow, MissArrowListener instance) {
			UUID uuid = arrow.getUniqueId();
			return tracking.contains(uuid) && !untracked.containsEntry(uuid, instance);
		}

		public void removeTracking(Arrow arrow, MissArrowListener instance) {
			untracked.put(arrow.getUniqueId(), instance);
		}

	}

}
