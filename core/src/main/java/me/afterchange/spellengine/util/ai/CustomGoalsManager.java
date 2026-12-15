package me.afterchange.spellengine.util.ai;

import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

import org.bukkit.entity.Mob;

import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.VanillaGoal;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.ai.goals.*;
import me.afterchange.spellengine.handlers.DebugHandler;

public class CustomGoalsManager {

	private static final Map<String, GoalKey<?>> VANILLA_GOAL_KEYS = new HashMap<>();
	static {
		for (Field field : VanillaGoal.class.getDeclaredFields()) {
			try {
				if (!(field.get(null) instanceof GoalKey<?> key)) continue;
				VANILLA_GOAL_KEYS.put(field.getName(), key);
			}
			catch (IllegalAccessException ignored) {
				// VanillaGoal only has public constants.
			}
		}
	}

	private final Map<String, Class<? extends CustomGoal>> GOALS = new HashMap<>();

	public CustomGoalsManager() {
		initialize();
	}

	/**
	 * @return {@link VanillaGoal} mapped by the passed field name.
	 */
	public GoalKey<?> getVanillaGoal(String fieldName) {
		return VANILLA_GOAL_KEYS.get(fieldName.toUpperCase());
	}

	public Map<String, Class<? extends CustomGoal>> getGoals() {
		return GOALS;
	}

	/**
	 * @param goal must be annotated with {@link Name}.
	 */
	public void addGoal(Class<? extends CustomGoal> goal) {
		Name name = goal.getAnnotation(Name.class);
		if (name == null) throw new IllegalStateException("Missing 'Name' annotation from CustomGoal class: " + goal.getName());
		GOALS.put(name.value(), goal);
	}

	public CustomGoal getGoal(String name, Mob mob, SpellData data) {
		Class<? extends CustomGoal> clazz = GOALS.get(name);
		if (clazz == null) return null;
		try {
			return clazz.getDeclaredConstructor(Mob.class, SpellData.class).newInstance(mob, data);
		} catch (Exception e) {
			DebugHandler.debugGeneral(e);
			return null;
		}
	}

	private void initialize() {
		addGoal(LookAtEntityTypeGoal.class);
		addGoal(PathToGoal.class);
	}

}
