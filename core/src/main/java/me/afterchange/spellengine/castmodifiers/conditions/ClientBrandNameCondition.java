package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("clientname")
public class ClientBrandNameCondition extends Condition {

	private String clientBrandName;

	@Override
	public boolean initialize(@NotNull String var) {
		clientBrandName = var;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkClientName(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkClientName(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkClientName(caster);
	}

	private boolean checkClientName(LivingEntity target) {
		if (!(target instanceof Player player)) return false;
		String name = player.getClientBrandName();
		return clientBrandName.equalsIgnoreCase(name == null ? "null" : name);
	}

}
