package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.targeted.LoopSpell;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("loopactive")
public class LoopActiveCondition extends OperatorCondition {

	private static final Pattern OPERATORS = Pattern.compile("[:=<>]");

	protected LoopSpell loop;
	protected int value;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = SpellEngine.getSpellByInternalName(var);
		if (spell instanceof LoopSpell loopSpell) {
			loop = loopSpell;
			moreThan = true;
			value = 0;

			return true;
		}

		Matcher matcher = OPERATORS.matcher(var);
		while (matcher.find()) {
			spell = SpellEngine.getSpellByInternalName(var.substring(0, matcher.start()));
			if (!(spell instanceof LoopSpell loopSpell)) continue;

			String number = var.substring(matcher.start());
			if (number.length() < 2 || !super.initialize(number)) continue;

			try {
				value = Integer.parseInt(number.substring(1));
			} catch (NumberFormatException e) {
				continue;
			}

			loop = loopSpell;

			return true;
		}

		return loop != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		int count = loop.getActiveLoops().get(caster.getUniqueId()).size();
		return compare(count, value);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return check(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
