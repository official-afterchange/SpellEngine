package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("oncooldown")
public class OnCooldownCondition extends Condition {

	private Spell spell;
	
	@Override
	public boolean initialize(@NotNull String var) {
		spell = SpellEngine.getSpellByInternalName(var);
		return spell != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return onCooldown(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return onCooldown(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean onCooldown(LivingEntity target) {
		return spell.onCooldown(target);
	}

}
