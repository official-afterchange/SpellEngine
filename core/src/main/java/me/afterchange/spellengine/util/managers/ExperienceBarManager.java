package me.afterchange.spellengine.util.managers;

import java.util.Map;
import java.util.UUID;
import java.util.HashMap;
import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;

/**
 * Shows progress on players' experience bars. While an owner holds a player's bar (a cast time, a ritual...),
 * only that owner updates it.
 */
public class ExperienceBarManager {

	// By UUID, so a player who left is not kept in memory.
	private final Map<UUID, Object> locks = new HashMap<>();

	public void update(Player player, int level, float percent) {
		update(player, level, percent, null);
	}

	public void update(Player player, int level, float percent, Object object) {
		Object lock = locks.get(player.getUniqueId());
		if (lock == null || Objects.equals(object, lock)) {
			if (player.getOpenInventory().getType() == InventoryType.ENCHANTING) return;
			if (percent < 0F) percent = 0F;
			if (percent > 1F) percent = 1F;
			player.sendExperienceChange(percent, level);
		}
	}

	public void lock(Player player, Object object) {
		Object lock = locks.get(player.getUniqueId());
		if (lock == null || lock.equals(object)) {
			locks.put(player.getUniqueId(), object);
		}
	}

	public void unlock(Player player, Object object) {
		Object lock = locks.get(player.getUniqueId());
		if (lock == null) return;
		if (lock.equals(object)) locks.remove(player.getUniqueId());
	}

	/**
	 * @return whether an owner holds the player's experience bar
	 */
	public boolean isLocked(Player player) {
		return locks.containsKey(player.getUniqueId());
	}

	/**
	 * Releases the bar of a player who left, so a lock that was never released does not hold it when they join again.
	 */
	public void forget(Player player) {
		locks.remove(player.getUniqueId());
	}

}
