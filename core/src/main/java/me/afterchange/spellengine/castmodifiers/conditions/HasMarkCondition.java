package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.spells.instant.MarkSpell;

@Name("hasmark")
public class HasMarkCondition extends Condition {

	private MarkSpell spell;
	
	@Override
	public boolean initialize(@NotNull String var) {
		Spell s = SpellEngine.getSpellByInternalName(var);
		if (s == null) return false;
		if (!(s instanceof MarkSpell)) return false;

		spell = (MarkSpell) s;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return hasMark(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return hasMark(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean hasMark(LivingEntity target) {
		return spell.getMarks().containsKey(target.getUniqueId());
	}

}
