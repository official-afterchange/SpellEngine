package me.afterchange.spellengine.util.ai;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.entity.Mob;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;

/**
 * Annotate this class with {@link Name} which will hold the configuration name of the goal.
 */
public abstract class CustomGoal implements Goal<@NotNull Mob> {

	protected final Mob mob;
	protected final SpellData data;

	protected static final Random RANDOM = ThreadLocalRandom.current();

	public CustomGoal(Mob mob, SpellData data) {
		this.mob = mob;
		this.data = data;
	}

	public abstract boolean initialize(@Nullable ConfigurationSection config);

	@NotNull
	@Override
	public final GoalKey<@NotNull Mob> getKey() {
		Name name = getClass().getAnnotation(Name.class);
		if (name == null) throw new IllegalStateException("Missing 'Name' annotation on Goal class: " + getClass().getName());
		return GoalKey.of(Mob.class, new NamespacedKey(SpellEngine.getInstance(), name.value()));
	}

}
