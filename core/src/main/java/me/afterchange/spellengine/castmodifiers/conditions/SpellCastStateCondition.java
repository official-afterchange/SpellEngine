package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.ModifierResult;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.castmodifiers.IModifier;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.events.SpellEngineGenericPlayerEvent;

/**
 * Valid condition variable arguments are any of the following: {@link SpellCastState}
 */
@Name("spellcaststate")
public class SpellCastStateCondition extends Condition implements IModifier {

	private SpellCastState state;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		try {
			state = SpellCastState.valueOf(var.trim().toUpperCase());
			return true;
		} catch (IllegalArgumentException badValueString) {
			SpellEngine.error("Invalid SpellCastState of \"" + var.trim() + "\" on this modifier var");
			return false;
		}
	}

	@Override
	public boolean apply(SpellCastEvent event) {
		return event.getSpellCastState() == state;
	}

	@Override
	public boolean apply(ManaChangeEvent event) {
		return false;
	}

	@Override
	public boolean apply(SpellTargetEvent event) {
		return false;
	}

	@Override
	public boolean apply(SpellTargetLocationEvent event) {
		return false;
	}

	@Override
	public boolean apply(SpellEngineGenericPlayerEvent event) {
		return false;
	}

	@Override
	public ModifierResult apply(LivingEntity caster, SpellData data) {
		return new ModifierResult(data, false);
	}

	@Override
	public ModifierResult apply(LivingEntity caster, LivingEntity target, SpellData data) {
		return new ModifierResult(data, false);
	}

	@Override
	public ModifierResult apply(LivingEntity caster, Location target, SpellData data) {
		return new ModifierResult(data, false);
	}

	@Override
	public boolean check(LivingEntity caster) {
		return false;
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return false;
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

}
