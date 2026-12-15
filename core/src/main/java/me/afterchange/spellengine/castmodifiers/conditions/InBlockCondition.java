package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.Set;
import java.util.HashSet;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.data.BlockData;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("inblock")
public class InBlockCondition extends Condition {

	private Set<BlockData> blockDataSet;
	private BlockData blockData;

	@Override
	public boolean initialize(@NotNull String var) {
		String[] split = var.split(",(?![^\\[]*])");

		if (split.length > 1) {
			blockDataSet = new HashSet<>();

			for (String s : split) {
				BlockData data;
				try {
					data = Bukkit.createBlockData(s.trim().toLowerCase());
				} catch (IllegalArgumentException e) {
					return false;
				}

				if (!data.getMaterial().isBlock()) return false;

				blockDataSet.add(data);
			}

			return true;
		}

		try {
			blockData = Bukkit.createBlockData(var.trim().toLowerCase());
		} catch (IllegalArgumentException e) {
			return false;
		}

		return blockData.getMaterial().isBlock();
	}

	@Override
	public boolean check(LivingEntity caster) {
		return inBlock(caster.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return inBlock(target.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return inBlock(location);
	}

	private boolean inBlock(Location location) {
		BlockData bd = location.getBlock().getBlockData();
		if (blockData != null) return bd.matches(blockData);

		for (BlockData data : blockDataSet)
			if (bd.matches(data))
				return true;

		return false;
	}

}
