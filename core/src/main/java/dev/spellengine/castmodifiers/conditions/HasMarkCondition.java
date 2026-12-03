package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.SpellEngine;
import dev.spellengine.castmodifiers.Condition;
import dev.spellengine.spells.instant.MarkSpell;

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
