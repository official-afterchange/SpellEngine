package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.MagicSpells;
import dev.spellengine.spells.BuffSpell;
import dev.spellengine.castmodifiers.Condition;

@Name("buffactive")
public class BuffActiveCondition extends Condition {

	private BuffSpell buff;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = MagicSpells.getSpellByInternalName(var);
		if (spell instanceof BuffSpell) {
			buff = (BuffSpell) spell;
			return true;
		}
		return false;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return active(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return active(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean active(LivingEntity target) {
		return buff.isActiveAndNotExpired(target);
	}

}
