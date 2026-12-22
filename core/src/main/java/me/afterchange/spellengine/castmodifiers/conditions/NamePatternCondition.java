package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.text.ComponentUtil;

@Name("namepattern")
public class NamePatternCondition extends Condition {

	private Pattern compiledPattern;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		try {
			compiledPattern = Pattern.compile(var);
		} catch (PatternSyntaxException e) {
			MagicLog.error("Invalid regex in namepattern condition '" + var + "': " + e.getDescription());
			return false;
		}
		// note, currently won't translate the & to the color code,
		// this will need to be done through regex unicode format 
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return namePattern(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return namePattern(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean namePattern(LivingEntity target) {
		if (!(target instanceof Player pl)) return false;
		return compiledPattern.asMatchPredicate().test(pl.getName()) || compiledPattern.asMatchPredicate().test(ComponentUtil.getLegacyFromComponent(pl.displayName()));

	}

}
