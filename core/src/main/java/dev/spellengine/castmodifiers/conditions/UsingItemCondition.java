package dev.spellengine.castmodifiers.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import dev.spellengine.util.Name;
import dev.spellengine.castmodifiers.Condition;
import dev.spellengine.util.magicitems.MagicItems;
import dev.spellengine.util.magicitems.MagicItemData;

@Name("usingitem")
public class UsingItemCondition extends Condition {

	private MagicItemData itemData;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return true;
		itemData = MagicItems.getMagicItemDataFromString(var);
		return itemData != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkUsing(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkUsing(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean checkUsing(LivingEntity target) {
		if (!target.hasActiveItem()) return false;
		if (itemData == null) return true;

		ItemStack item = target.getActiveItem();
		MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);

		return itemData.matches(data);
	}

}
