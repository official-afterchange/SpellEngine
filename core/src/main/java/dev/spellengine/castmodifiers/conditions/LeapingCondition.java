package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.SpellEngine;
import dev.spellengine.castmodifiers.Condition;
import dev.spellengine.spells.instant.LeapSpell;

@Name("leaping")
public class LeapingCondition extends Condition {

	private LeapSpell leapSpell;
	
	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = SpellEngine.getSpellByInternalName(var);
		if (!(spell instanceof LeapSpell)) return false;
		leapSpell = (LeapSpell) spell;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return isLeaping(caster);
	}
	
	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return isLeaping(target);
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean isLeaping(LivingEntity target) {
		return leapSpell.isJumping(target);
	}

}
