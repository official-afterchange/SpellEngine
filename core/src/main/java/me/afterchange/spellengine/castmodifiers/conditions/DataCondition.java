package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Function;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.data.DataLivingEntity;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("data")
public class DataCondition extends OperatorCondition {

	private static final Pattern DATA_PATTERN = Pattern.compile("([.\\w]+)([<>=:])(.+)");

	private Function<? super LivingEntity, String> dataElement;
	private String compare;

	private boolean constantValue;
	private boolean doReplacement;
	private double value;

	@Override
	public boolean initialize(@NotNull String var) {
		Matcher matcher = DATA_PATTERN.matcher(var);
		if (!matcher.matches()) return false;

		if (!super.initialize(matcher.group(2))) return false;

		dataElement = DataLivingEntity.getDataFunction(matcher.group(1));
		if (dataElement == null) return false;

		compare = matcher.group(3).replace("__", " ");

		try {
			value = Double.parseDouble(compare);
			constantValue = true;
		} catch (NumberFormatException e) {
			constantValue = false;
			doReplacement = MessageUtil.requireReplacement(compare);
		}

		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return data(caster, caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return data(caster, target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return data(caster, caster);
	}

	private boolean data(LivingEntity caster, LivingEntity target) {
		if (dataElement == null) return false;

		String localCompare = doReplacement ? MessageUtil.doReplacements(compare, caster, new SpellData(caster, target)) : compare;

		String data = dataElement.apply(target);
		try {
			double dataDouble = Double.parseDouble(data);
			double localDouble = constantValue ? value : Double.parseDouble(localCompare);
			return compare(dataDouble, localDouble);
		} catch (NumberFormatException e) {
			if (equals) return Objects.equals(data, localCompare);
		}

		return false;
	}

}
