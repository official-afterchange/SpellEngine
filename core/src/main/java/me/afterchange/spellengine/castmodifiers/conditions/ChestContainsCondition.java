package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.magicitems.MagicItemData;

@Name("chestcontains")
public class ChestContainsCondition extends Condition {

	private static final Pattern FORMAT = Pattern.compile("(?<loc>[^,]+,-?\\d+,-?\\d+,-?\\d+),(?<item>.*)");

	//world,x,y,z,item

	private Location location;

	private MagicItemData itemData;

	@Override
	public boolean initialize(@NotNull String var) {
		Matcher matcher = FORMAT.matcher(var);
		if (!matcher.find()) return false;

		location = LocationUtil.fromString(matcher.group("loc"));
		itemData = MagicItems.getMagicItemDataFromString(matcher.group("item").trim());

		return location != null && itemData != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkChest();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkChest();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkChest();
	}

	private boolean checkChest() {
		Block block = location.getBlock();
		if (!BlockUtils.isChest(block)) return false;

		for (ItemStack item : ((Chest) block.getState()).getInventory().getContents()) {
			MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
			if (data == null) continue;
			if (itemData.matches(data)) return true;
		}

		return false;
	}

}
