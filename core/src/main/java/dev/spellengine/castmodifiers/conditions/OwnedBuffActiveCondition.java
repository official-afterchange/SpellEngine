package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.Spell;
import dev.spellengine.util.Name;
import dev.spellengine.MagicSpells;
import dev.spellengine.spells.BuffSpell;
import dev.spellengine.castmodifiers.Condition;

@Name("ownedbuffactive")
public class OwnedBuffActiveCondition extends Condition {

	private BuffSpell buff;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = MagicSpells.getSpellByInternalName(var);
		if (!(spell instanceof BuffSpell)) return false;
		buff = (BuffSpell) spell;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return isOwned(caster, caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return isOwned(caster, target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean isOwned(LivingEntity caster, LivingEntity target) {
		if (target == null) return false;
		return buff.isActiveAndNotExpired(target) && buff.getLastCaster(target).equals(caster);
	}

}
