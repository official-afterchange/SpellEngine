package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.MessageUtil;
import dev.spellengine.util.Name;
import dev.spellengine.MagicSpells;
import dev.spellengine.util.SpellData;
import dev.spellengine.castmodifiers.Condition;

@Name("hasscoreboardtag")
public class HasScoreboardTagCondition extends Condition {

	private boolean doReplacement;
	private String tag;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		doReplacement = MessageUtil.requireReplacement(var);
		tag = var;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkTags(caster, caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkTags(caster, target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean checkTags(LivingEntity caster, LivingEntity target) {
		String localTag = doReplacement ? MessageUtil.doReplacements(tag, caster, new SpellData(caster, target)) : tag;
		return target.getScoreboardTags().contains(localTag);
	}

}
