package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.MagicSpells;
import dev.spellengine.castmodifiers.Condition;

@Name("oncooldown")
public class OnCooldownCondition extends Condition {

	private Spell spell;
	
	@Override
	public boolean initialize(@NotNull String var) {
		spell = MagicSpells.getSpellByInternalName(var);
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
