package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("hasspell")
public class HasSpellCondition extends Condition {

	private Spell spell;

	@Override
	public boolean initialize(@NotNull String var) {
		spell = SpellEngine.getSpellByInternalName(var);
		return spell != null;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return hasSpell(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return hasSpell(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean hasSpell(LivingEntity target) {
		return target instanceof Player pl && SpellEngine.getSpellbook(pl).hasSpell(spell);
	}

}
