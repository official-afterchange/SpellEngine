package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.SpellEngine;
import dev.spellengine.castmodifiers.Condition;
import dev.spellengine.spells.instant.VelocitySpell;

@Name("velocityactive")
public class VelocityActiveCondition extends Condition {

	private VelocitySpell velocitySpell;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = SpellEngine.getSpellByInternalName(var);
		if (!(spell instanceof VelocitySpell)) return false;
		velocitySpell = (VelocitySpell) spell;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return isJumping(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return isJumping(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean isJumping(LivingEntity target) {
		return velocitySpell.isJumping(target);
	}

}
