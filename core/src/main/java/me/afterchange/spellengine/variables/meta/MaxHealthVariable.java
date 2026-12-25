package me.afterchange.spellengine.variables.meta;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;
import me.afterchange.spellengine.util.entity.MobUtil;

public class MaxHealthVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) return MobUtil.getMaxHealth(p);
		return 0D;
	}

	@Override
	public Double getEntityValue(@NotNull LivingEntity entity) {
		return MobUtil.getMaxHealth(entity);
	}
	
	@Override
	public void set(String player, double amount) {
		Player p = Bukkit.getPlayerExact(player);
		if (p != null) MobUtil.setMaxHealth(p, amount);
	}

}
