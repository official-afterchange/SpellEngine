package me.afterchange.spellengine.teams.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.teams.Team;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.teams.SpellEngineTeams;
import me.afterchange.spellengine.castmodifiers.Condition;

/**
 * {@code inteam <team>}: the caster (or the target) is in that team. {@code inteam *} checks for any team.
 */
@Name("inteam")
public class InTeamCondition extends Condition {

	private String teamName;

	@Override
	public boolean initialize(@NotNull String var) {
		var = var.trim().toLowerCase();
		if (var.isEmpty()) return false;

		teamName = var;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return inTeam(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return inTeam(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean inTeam(LivingEntity entity) {
		Team team = SpellEngineTeams.teams().getTeam(entity);
		if (team == null) return false;
		return teamName.equals("*") || team.getName().equals(teamName);
	}

}
