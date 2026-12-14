package me.afterchange.spellengine.volatilecode;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Shows other items than the real ones on a player's hotbar, at the network level: every inventory packet that would
 * send a hotbar slot to the player is rewritten with the item shown, so the real items never flash back.
 * <p>
 * Changes are ordered with the packets sent to the player: packets sent after {@link #set} show the given items, and
 * packets sent after {@link #clear} show the real items again.
 */
public interface HotbarOverride {

	/**
	 * Starts showing these items on the player's hotbar, or changes them.
	 *
	 * @param player the player
	 * @param items  the 9 hotbar slots, from left to right; null shows an empty slot
	 */
	void set(Player player, ItemStack[] items);

	/**
	 * Stops rewriting the player's hotbar. The real items are not sent again: update the inventory afterwards.
	 */
	void clear(Player player);

}
