package me.afterchange.spellengine.castmodifiers;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineServices;

/**
 * Annotations:
 * <ul>
 *     <li>{@link Name} (required): Holds the configuration name of the condition.</li>
 *     <li>{@link DependsOn} (optional): Requires listed plugins to be enabled before this condition is created.</li>
 * </ul>
 */
public abstract class Condition {

	// The services of the load this condition was made in: options, spells, spellbooks and managers.
	protected final SpellEngineServices services = SpellEngine.services();

	public abstract boolean initialize(@NotNull String var);

	public abstract boolean check(LivingEntity livingEntity);

	public abstract boolean check(LivingEntity livingEntity, LivingEntity target);

	public abstract boolean check(LivingEntity livingEntity, Location location);

}
