package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.spells.targeted.LevitateSpell;

@Name("levitated")
public class LevitatedCondition extends Condition {

	private LevitateSpell levitateSpell;

	@Override
	public boolean initialize(@NotNull String var) {
		Spell spell = SpellEngine.getSpellByInternalName(var);
		if (!(spell instanceof LevitateSpell levitate)) return false;
		levitateSpell = levitate;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return levitateSpell.isBeingLevitated(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		for (LevitateSpell.Levitator levitator : levitateSpell.getLevitating().values()) {
			if (!levitator.getData().target().equals(caster)) continue;
			if (!levitator.getData().caster().equals(target)) continue;
			return true;
		}
		return false;
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
