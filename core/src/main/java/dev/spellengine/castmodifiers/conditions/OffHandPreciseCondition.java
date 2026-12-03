package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EntityEquipment;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.Name;
import dev.spellengine.castmodifiers.Condition;
import dev.spellengine.util.magicitems.MagicItems;
import dev.spellengine.util.magicitems.MagicItemData;

@Name("offhandprecise")
public class OffHandPreciseCondition extends Condition {

	private MagicItemData itemData = null;
	
	@Override
	public boolean initialize(@NotNull String var) {
		itemData = MagicItems.getMagicItemDataFromString(var);
		return itemData != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return offHand(caster);
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return offHand(target);
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}
	
	private boolean offHand(LivingEntity target) {
		EntityEquipment equipment = target.getEquipment();
		if (equipment == null) return false;
		ItemStack item = equipment.getItemInOffHand();

		MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
		if (data == null) return false;

		return itemData.matches(data);
	}

}
