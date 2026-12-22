package me.afterchange.spellengine.util.item;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import me.afterchange.spellengine.SpellReagents;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.text.ComponentUtil;

public class InventoryUtil {

	private static final String SERIALIZATION_KEY_SIZE = "size";
	private static final String SERIALIZATION_KEY_TYPE = "type";
	private static final String SERIALIZATION_KEY_TITLE = "title";
	private static final String SERIALIZATION_KEY_CONTENTS = "contents";

	/*
	 * type: INVENTORY_TYPE/string
	 * size: integer
	 * title: string
	 * contents:
	 *     slot number: serialized itemstack
	 *     slot number: serialized itemstack
	 */
	public static Map<Object, Object> serializeInventoryContents(Inventory inv, InventoryView view) {
		Map<Object, Object> ret = new HashMap<>();
		ItemStack[] contents = inv.getContents();
		String inventoryType = inv.getType().name();
		int size = inv.getSize();
		String title = ComponentUtil.getStringFromComponent(view.title());
		
		// A map of slot to itemstack
		Map<Object, Object> serializedContents = createContentsMap(contents);
		
		ret.put(SERIALIZATION_KEY_SIZE, size);
		ret.put(SERIALIZATION_KEY_TYPE, inventoryType);
		ret.put(SERIALIZATION_KEY_TITLE, title);
		ret.put(SERIALIZATION_KEY_CONTENTS, serializedContents);

		return ret;
	}
	
	private static Map<Object, Object> createContentsMap(ItemStack[] items) {
		Map<Object, Object> serialized = new HashMap<>();
		int maxSlot = items.length - 1;
		for (int currentSlot = 0; currentSlot <= maxSlot; currentSlot++) {
			ItemStack currentItem = items[currentSlot];
			if (currentItem == null) continue;
			serialized.put(currentSlot, currentItem.serialize());
		}
		return serialized;
	}
	
	public static Inventory deserializeInventory(Map<Object, Object> serialized) {
		String strInventoryType = (String) serialized.get(SERIALIZATION_KEY_TYPE);
		int inventorySize = (Integer) serialized.get(SERIALIZATION_KEY_SIZE);
		String title = (String) serialized.get(SERIALIZATION_KEY_TITLE);
		Inventory ret;
		if (strInventoryType.equals(InventoryType.CHEST.name())) ret = Bukkit.createInventory(null, inventorySize, ComponentUtil.getMiniMessage(title));
		else ret = Bukkit.createInventory(null, InventoryType.valueOf(strInventoryType), ComponentUtil.getMiniMessage(title));

		// Handle the item contents
		Map<?, ?> serializedItems = (Map<?, ?>) serialized.get(SERIALIZATION_KEY_CONTENTS);
		ret.setContents(deserializeContentsMap(serializedItems, inventorySize));
		
		return ret;
	}
	
	private static ItemStack[] deserializeContentsMap(Map<?, ?> contents, int size) {
		ItemStack[] ret = new ItemStack[size];
		
		// Can we exit early?
		if (contents == null) return ret;
		
		for (int i = 0; i < size; i++) {
			if (!(contents.get(i) instanceof Map<?, ?> serializedStack)) continue;

			Map<String, Object> stack = new HashMap<>();
			serializedStack.forEach((key, value) -> stack.put(String.valueOf(key), value));
			ret[i] = ItemStack.deserialize(stack);
		}
		
		return ret;
	}

	public static boolean inventoryContains(EntityEquipment entityEquipment, SpellReagents.ReagentItem item) {
		if (entityEquipment == null) return false;
		MagicItemData itemData = item.getMagicItemData();
		if (itemData == null) return false;

		int count = 0;
		for (ItemStack itemInside : getEquipmentItems(entityEquipment)) {
			if (itemInside == null) continue;

			MagicItemData magicItemData = MagicItems.getMagicItemDataFromItemStack(itemInside);
			if (magicItemData == null) continue;

			if (itemData.matches(magicItemData)) count += itemInside.getAmount();
			if (count >= item.getAmount()) return true;
		}
		return false;
	}

	public static boolean inventoryContains(Inventory inventory, SpellReagents.ReagentItem item) {
		if (inventory == null) return false;
		MagicItemData itemData = item.getMagicItemData();
		if (itemData == null) return false;
		int count = 0;
		ItemStack[] items = inventory.getContents();
		for (ItemStack itemStack : items) {
			if (itemStack == null) continue;

			MagicItemData magicItemData = MagicItems.getMagicItemDataFromItemStack(itemStack);
			if (magicItemData == null) continue;

			if (itemData.matches(magicItemData)) count += itemStack.getAmount();
			if (count >= item.getAmount()) return true;
		}
		return false;
	}

	public static ItemStack[] getEquipmentItems(EntityEquipment equipment) {
		EquipmentSlot[] slots = EquipmentSlot.values();
		ItemStack[] items = new ItemStack[slots.length];
		for (int i = 0; i < slots.length; i++) {
			items[i] = equipment.getItem(slots[i]);
		}
		return items;
	}

	public static boolean removeFromInventory(Inventory inventory, SpellReagents.ReagentItem item) {
		MagicItemData itemData = item.getMagicItemData();
		if (itemData == null) return false;

		int amt = item.getAmount();
		MagicItemData magicData;
		ItemStack[] items = inventory.getContents();
		for (int i = 0; i < items.length; i++) {
			if (items[i] == null) continue;

			magicData = MagicItems.getMagicItemDataFromItemStack(items[i]);
			if (magicData == null || !itemData.matches(magicData)) continue;

			if (items[i].getAmount() > amt) {
				items[i].setAmount(items[i].getAmount() - amt);
				amt = 0;
				break;
			}

			if (items[i].getAmount() == amt) {
				items[i] = null;
				amt = 0;
				break;
			}

			amt -= items[i].getAmount();
			items[i] = null;
		}

		if (amt == 0) {
			inventory.setContents(items);
			return true;
		}

		return false;
	}

	public static boolean removeFromInventory(EntityEquipment entityEquipment, SpellReagents.ReagentItem item) {
		MagicItemData itemData = item.getMagicItemData();
		if (itemData == null) return false;

		int amt = item.getAmount();
		MagicItemData magicData;
		ItemStack[] armorContents = entityEquipment.getArmorContents();
		ItemStack[] items = new ItemStack[6];
		System.arraycopy(armorContents, 0, items, 0, 4);
		items[4] = entityEquipment.getItemInMainHand();
		items[5] = entityEquipment.getItemInOffHand();

		for (int i = 0; i < items.length; i++) {
			if (items[i] == null) continue;

			magicData = MagicItems.getMagicItemDataFromItemStack(items[i]);
			if (magicData == null || !itemData.matches(magicData)) continue;

			if (items[i].getAmount() > amt) {
				items[i].setAmount(items[i].getAmount() - amt);
				amt = 0;
				break;
			}

			if (items[i].getAmount() == amt) {
				items[i] = null;
				amt = 0;
				break;
			}

			amt -= items[i].getAmount();
			items[i] = null;
		}

		if (amt == 0) {
			ItemStack[] updatedArmorContents = new ItemStack[4];
			System.arraycopy(items, 0, updatedArmorContents, 0, 4);
			entityEquipment.setArmorContents(updatedArmorContents);
			entityEquipment.setItemInMainHand(items[4]);
			entityEquipment.setItemInOffHand(items[5]);
			return true;
		}
		return false;
	}

	public static boolean addToInventory(Inventory inventory, ItemStack item, boolean stackExisting, boolean ignoreMaxStack) {
		int amt = item.getAmount();
		// Work on copies: the stacks returned are mirrors of the inventory's own, so changing them would add part of the
		// item even when it does not all fit, and the caller then gives or drops the whole item again.
		ItemStack[] items = inventory.getStorageContents();
		for (int i = 0; i < items.length; i++) {
			if (items[i] != null) items[i] = items[i].clone();
		}

		if (stackExisting) {
			for (ItemStack itemStack : items) {
				if (itemStack == null || !itemStack.isSimilar(item)) continue;

				if (itemStack.getAmount() + amt <= itemStack.getMaxStackSize()) {
					itemStack.setAmount(itemStack.getAmount() + amt);
					amt = 0;
					break;
				}

				int diff = itemStack.getMaxStackSize() - itemStack.getAmount();
				itemStack.setAmount(itemStack.getMaxStackSize());
				amt -= diff;
			}
		}

		if (amt > 0) {
			for (int i = 0; i < items.length; i++) {
				if (items[i] != null) continue;
				if (amt > item.getMaxStackSize() && !ignoreMaxStack) {
					items[i] = item.clone();
					items[i].setAmount(item.getMaxStackSize());
					amt -= item.getMaxStackSize();
					continue;
				}

				items[i] = item.clone();
				items[i].setAmount(amt);
				amt = 0;
				break;
			}
		}

		if (amt == 0) {
			inventory.setStorageContents(items);
			return true;
		}

		return false;
	}

}
