package me.afterchange.spellengine.spells.targeted;

import org.bukkit.event.HandlerList;
import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.SharedResource;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class DisarmSpell extends TargetedSpell implements TargetedEntitySpell {

	// Dropped items only their owner can pick up. Kept across reloads, so the items on the ground stay protected.
	private static final Map<Item, UUID> disarmedItems = new HashMap<>();
	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<PickupListener> PICKUP_LISTENER = new SharedResource<>(listener -> {
		HandlerList.unregisterAll(listener);
		// Items that despawned or were destroyed without being picked up.
		disarmedItems.keySet().removeIf(item -> !item.isValid());
	});

	// Items taken with dont-drop, until they are given back: at the end of the duration, or at once when their owner
	// leaves or the spell turns off (reload, server stop), so they are never lost.
	private final Set<Disarmed> held = new HashSet<>();

	private Set<MagicItemData> disarmable;

	private final ConfigData<Boolean> dontDrop;
	private final ConfigData<Boolean> preventTheft;

	private final ConfigData<Integer> disarmDuration;

	private final String strInvalidItem;

	public DisarmSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		List<String> disarmableItems = getConfigStringList("disarmable-items", null);
		if (disarmableItems != null && !disarmableItems.isEmpty()) {
			disarmable = new HashSet<>();

			for (String itemName : disarmableItems) {
				MagicItemData data = MagicItems.getMagicItemDataFromString(itemName);
				if (data != null) disarmable.add(data);
			}
		}

		dontDrop = getConfigDataBoolean("dont-drop", false);
		preventTheft = getConfigDataBoolean("prevent-theft", true);

		disarmDuration = getConfigDataInt("disarm-duration", 100);

		strInvalidItem = getConfigString("str-invalid-item", "Your target could not be disarmed.");
	}

	@Override
	protected void initialize() {
		super.initialize();

		PICKUP_LISTENER.acquire(() -> {
			PickupListener listener = new PickupListener();
			registerEvents(listener);
			return listener;
		});
	}

	@Override
	protected void turnOff() {
		for (Disarmed disarmed : new ArrayList<>(held)) disarmed.giveBackNow();
		held.clear();

		PICKUP_LISTENER.release();
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		// Before the inventory is saved: given back later, the item would be lost.
		for (Disarmed disarmed : new ArrayList<>(held)) {
			if (disarmed.target.equals(event.getPlayer())) disarmed.giveBackNow();
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		LivingEntity target = data.target();

		ItemStack inHand = getItemInHand(target);
		// An empty hand gives air, not null: nothing to disarm.
		if (inHand == null || inHand.isEmpty()) return noTarget(strInvalidItem, data);

		if (disarmable != null) {
			MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(inHand);
			if (itemData == null || !contains(itemData)) return noTarget(strInvalidItem, data);
		}

		int disarmDuration = this.disarmDuration.get(data);
		if (!dontDrop.get(data)) {
			setItemInHand(target, null);

			Item item = target.getWorld().dropItemNaturally(target.getLocation(), inHand.clone());
			item.setPickupDelay(disarmDuration);
			if (preventTheft.get(data)) disarmedItems.put(item, target.getUniqueId());

			playSpellEffects(data);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		setItemInHand(target, null);
		Disarmed disarmed = new Disarmed(target, inHand, preventTheft.get(data));
		disarmed.taskId = MagicScheduler.runLater(disarmed::giveBack, disarmDuration);
		held.add(disarmed);

		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private boolean contains(MagicItemData itemData) {
		for (MagicItemData data : disarmable) {
			if (data.matches(itemData)) return true;
		}
		return false;
	}

	private ItemStack getItemInHand(LivingEntity entity) {
		EntityEquipment equip = entity.getEquipment();
		if (equip == null) return null;
		return equip.getItemInMainHand();
	}

	private void setItemInHand(LivingEntity entity, ItemStack item) {
		EntityEquipment equip = entity.getEquipment();
		if (equip == null) return;
		equip.setItemInMainHand(item);
	}

	/**
	 * An item taken from a target's hand with dont-drop, to give back.
	 */
	private final class Disarmed {

		private final LivingEntity target;
		private final ItemStack item;
		private final boolean preventTheft;
		private int taskId;

		private Disarmed(LivingEntity target, ItemStack item, boolean preventTheft) {
			this.target = target;
			this.item = item;
			this.preventTheft = preventTheft;
		}

		private void giveBackNow() {
			MagicScheduler.cancel(taskId);
			giveBack();
		}

		/**
		 * Puts the item back in the target's hand, or in its inventory if the hand is in use, or at its feet if full.
		 */
		private void giveBack() {
			if (!held.remove(this)) return;

			ItemStack inHand = getItemInHand(target);
			if (inHand == null || inHand.getType() == Material.AIR) {
				setItemInHand(target, item);
			} else if (target instanceof Player player) {
				int slot = player.getInventory().firstEmpty();
				if (slot >= 0) player.getInventory().setItem(slot, item);
				else {
					Item dropped = target.getWorld().dropItem(target.getLocation(), item);
					dropped.setPickupDelay(0);

					if (preventTheft) disarmedItems.put(dropped, target.getUniqueId());
				}
			}
		}

	}

	private static class PickupListener implements Listener {

		@EventHandler(ignoreCancelled = true)
		public void onItemPickup(EntityPickupItemEvent event) {
			Item item = event.getItem();

			UUID uuid = disarmedItems.get(item);
			if (uuid == null) return;

			if (uuid.equals(event.getEntity().getUniqueId())) disarmedItems.remove(item);
			else event.setCancelled(true);
		}

	}

}
