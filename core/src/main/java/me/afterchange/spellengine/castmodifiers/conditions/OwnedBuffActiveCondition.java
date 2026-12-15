package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("ownedbuffactive")
public class OwnedBuffActiveCondition extends Condition {

	private BuffSpell buff;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = SpellEngine.getSpellByInternalName(var);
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
