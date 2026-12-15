package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EntityEquipment;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.magicitems.MagicItemData;

@Name("wearingprecise")
public class WearingPreciseCondition extends Condition {

	private MagicItemData itemData = null;
	
	@Override
	public boolean initialize(@NotNull String var) {
		itemData = MagicItems.getMagicItemDataFromString(var);
		return itemData != null;
	}
	
	@Override
	public boolean check(LivingEntity caster) {
		return checkInventory(caster);
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkInventory(target);
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean checkInventory(LivingEntity target) {
		EntityEquipment eq = target.getEquipment();
		if (eq == null) return false;

		if (checkItem(eq.getHelmet())) return true;
		if (checkItem(eq.getChestplate())) return true;
		if (checkItem(eq.getLeggings())) return true;
		return checkItem(eq.getBoots());
	}

	private boolean checkItem(ItemStack item) {
		MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
		if (data == null) return false;

		return itemData.matches(data);
	}
	
}
