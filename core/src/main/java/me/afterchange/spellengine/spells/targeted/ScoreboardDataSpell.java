package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scoreboard.Objective;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class ScoreboardDataSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<String> variableName;
	private final ConfigData<String> objectiveName;

	public ScoreboardDataSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		variableName = getConfigDataString("variable-name", "");
		objectiveName = getConfigDataString("objective-name", "");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);
		data = info.spellData();

		return setScore(caster, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		return setScore(caster, data);
	}

	private CastResult setScore(Player caster, SpellData data) {
		Variable variable = SpellEngine.getVariableManager().getVariable(variableName.get(data));
		if (variable == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Objective objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(objectiveName.get(data));
		if (objective == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int score = objective.getScoreFor(data.target()).getScore();
		SpellEngine.getVariableManager().set(variable, caster, String.valueOf(score));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
