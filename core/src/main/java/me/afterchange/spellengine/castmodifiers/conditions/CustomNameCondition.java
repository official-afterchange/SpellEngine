package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("customname")
public class CustomNameCondition extends Condition {

	private boolean requireReplacement;
	private String name;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;

		requireReplacement = MessageUtil.requireReplacement(var);
		name = var.replace("__", " ");

		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return false;
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkName(caster, target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean checkName(LivingEntity caster, LivingEntity target) {
		String checkedName = requireReplacement ? MessageUtil.doReplacements(name, caster, new SpellData(caster, target)) : name;
		return target.customName() != null && Util.getMiniMessage(checkedName).equals(target.customName());
	}

}
