package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.managers.LockOnManager;

/**
 * {@code lockedon}: the caster has a target locked with {@code .targeted.LockOnSpell}. With a target, the caster has
 * locked that target.
 */
@Name("lockedon")
public class LockedOnCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return lockedTarget(caster) != null;
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		LivingEntity locked = lockedTarget(caster);
		return locked != null && locked.equals(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private LivingEntity lockedTarget(LivingEntity caster) {
		LockOnManager manager = services.getLockOnManager();
		return manager == null ? null : manager.getTarget(caster);
	}

}
