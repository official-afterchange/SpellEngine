package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.compat.CompatBasics;

@Name("pluginenabled")
public class PluginEnabledCondition extends Condition {

	private String pluginName = null;
	
	@Override
	public boolean initialize(@NotNull String var) {
		var = var.trim();
		if (var.isEmpty()) return false;
		pluginName = var;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkPlugin();
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkPlugin();
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkPlugin();
	}
	
	private boolean checkPlugin() {
		if (pluginName == null) return false;
		return CompatBasics.pluginEnabled(pluginName);
	}

}
