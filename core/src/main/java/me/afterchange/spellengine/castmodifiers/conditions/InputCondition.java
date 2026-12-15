package me.afterchange.spellengine.castmodifiers.conditions;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.InputPredicate;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("input")
public class InputCondition extends Condition {

	private InputPredicate predicate;

	@Override
	public boolean initialize(@NotNull String var) {
		predicate = InputPredicate.fromString(var);
		return predicate != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return caster instanceof Player player && predicate.test(player.getCurrentInput());
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return check(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
