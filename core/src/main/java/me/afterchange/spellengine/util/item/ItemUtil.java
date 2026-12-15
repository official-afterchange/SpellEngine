package me.afterchange.spellengine.util.item;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

public class ItemUtil {

	public static int getDurability(ItemStack item) {
		return item.getItemMeta() instanceof Damageable damageable ? damageable.getDamage() : 0;
	}

	/**
	 * @return whether the item has a legacy integer custom model data, stored as the first float of the custom model data component
	 */
	public static boolean hasCustomModelData(ItemMeta meta) {
		return meta != null && meta.hasCustomModelDataComponent() && !meta.getCustomModelDataComponent().getFloats().isEmpty();
	}

	public static int getCustomModelData(ItemMeta meta) {
		if (!hasCustomModelData(meta)) return 0;
		return meta.getCustomModelDataComponent().getFloats().getFirst().intValue();
	}

	public static void setCustomModelData(ItemMeta meta, int customModelData) {
		CustomModelDataComponent component = meta.getCustomModelDataComponent();
		component.setFloats(List.of((float) customModelData));
		meta.setCustomModelDataComponent(component);
	}

	public static Material getMaterial(String name) {
		return Material.matchMaterial(name);
	}

	public static <C extends Collection<Material>> C getMaterialList(List<String> strings, Supplier<C> supplier) {
		C ret = supplier.get();
		strings.forEach(string -> ret.add(getMaterial(string)));
		return ret;
	}

}
