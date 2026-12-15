package me.afterchange.spellengine.util.entity;

import org.bukkit.entity.LivingEntity;

@FunctionalInterface
public interface ValidTargetChecker {

	boolean isValidTarget(LivingEntity entity);

}
