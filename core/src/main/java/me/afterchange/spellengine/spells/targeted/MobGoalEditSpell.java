package me.afterchange.spellengine.spells.targeted;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.ai.CustomGoal;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.config.ConfigReaderUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.runtime.MagicLog;

public class MobGoalEditSpell extends TargetedSpell implements TargetedEntitySpell {

	private final List<GoalData> add = new ArrayList<>();
	private final List<GoalKey<@NotNull Mob>> remove = new ArrayList<>();
	private final EnumSet<GoalType> removeTypes = EnumSet.noneOf(GoalType.class);
	private final List<GoalKey<?>> removeVanilla = new ArrayList<>();

	private final ConfigData<Boolean> removeAll;

	public MobGoalEditSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		removeAll = getConfigDataBoolean("remove-all", false);

		List<String> removeTypeStrings = getConfigStringList("remove-types", null);
		if (removeTypeStrings != null) {
			for (String string : removeTypeStrings) {
				GoalType type = Util.enumValueSafe(GoalType.class, string);
				if (type == null) {
					MagicLog.error("MobGoalEditSpell '" + internalName + "' lists an invalid value in 'remove-types': " + string);
					continue;
				}
				removeTypes.add(type);
			}
		}

		List<String> removeStrings = getConfigStringList("remove", null);
		if (removeStrings != null) {
			for (String string : removeStrings) {
				NamespacedKey key = null;
				try {
					key = NamespacedKey.fromString(string, SpellEngine.getInstance());
				} catch (IllegalArgumentException ignored) {
					// Reported below.
				}
				if (key == null) {
					MagicLog.error("MobGoalEditSpell '" + internalName + "' lists an invalid key in 'remove': " + string);
					continue;
				}
				remove.add(GoalKey.of(Mob.class, key));
			}
		}
	}

	@Override
	protected void initialize() {
		super.initialize();

		List<String> removeVanillaStrings = getConfigStringList("remove-vanilla", null);
		if (removeVanillaStrings != null) {
			for (String string : removeVanillaStrings) {
				GoalKey<?> vanillaGoal = services.getCustomGoalsManager().getVanillaGoal(string);
				if (vanillaGoal == null) {
					MagicLog.error("MobGoalEditSpell '" + internalName + "' lists an invalid vanilla goal in 'remove-vanilla': " + string);
					continue;
				}
				removeVanilla.add(vanillaGoal);
			}
		}

		List<?> addList = getConfigList("add", null);
		if (addList != null) {
			for (Object object : addList) {
				if (!(object instanceof Map<?, ?> map)) continue;
				ConfigurationSection section = ConfigReaderUtil.mapToSection(map);

				int priority = section.getInt("priority", 0);
				String goalName = section.getString("goal", "").toLowerCase();
				ConfigurationSection goalSection = section.getConfigurationSection("data");

				if (!services.getCustomGoalsManager().getGoals().containsKey(goalName)) {
					MagicLog.error("MobGoalEditSpell '" + internalName + "' lists an invalid goal name: '" + goalName + "'");
					continue;
				}

				add.add(new GoalData(goalName, priority, goalSection));
			}
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Mob mob)) return noTarget(data);

		if (removeAll.get(data)) Bukkit.getMobGoals().removeAllGoals(mob);

		for (GoalType type : removeTypes) {
			Bukkit.getMobGoals().removeAllGoals(mob, type);
		}

		for (GoalKey<@NotNull Mob> key : remove) {
			Bukkit.getMobGoals().removeGoal(mob, key);
		}

		for (GoalKey<?> key : removeVanilla) {
			// We have to loop through because casting to parameter types is tricky.
			// It loops through on each MobGoals#removeGoal call anyway.
			for (Goal<@NotNull Mob> goal : Bukkit.getMobGoals().getAllGoals(mob)) {
				if (!goal.getKey().equals(key)) continue;
				Bukkit.getMobGoals().removeGoal(mob, goal);
			}
		}

		for (GoalData goalData : add) {
			CustomGoal goal = services.getCustomGoalsManager().getGoal(goalData.goalName(), mob, data);
			if (goal == null) {
				MagicLog.error("MobGoalEditSpell '" + internalName + "' lists an invalid goal name on 'add': '" + goalData.goalName() + "'");
				continue;
			}
			boolean success = goal.initialize(goalData.section());
			if (!success) {
				MagicLog.error("MobGoalEditSpell '" + internalName +"' is missing a 'data' option under 'add' for goal: " + goalData.goalName());
				continue;
			}
			Bukkit.getMobGoals().addGoal(mob, goalData.priority(), goal);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private record GoalData(String goalName, int priority, ConfigurationSection section) {}

}
