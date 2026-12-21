package me.afterchange.spellengine.teams.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.teams.Relation;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.teams.SpellEngineTeams;
import me.afterchange.spellengine.castmodifiers.Condition;

/**
 * {@code allyteam}: the caster and the target are in the same team or in allied teams.
 */
@Name("allyteam")
public class AllyTeamCondition extends Condition {

	@Override
	public boolean initialize(@NotNull String var) {
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return false;
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		Relation relation = SpellEngineTeams.teams().getRelation(caster, target);
		return relation == Relation.TEAMMATE || relation == Relation.ALLY;
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
