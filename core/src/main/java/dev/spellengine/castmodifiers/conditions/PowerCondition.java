package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.ModifierResult;
import dev.spellengine.events.SpellCastEvent;
import dev.spellengine.events.ManaChangeEvent;
import dev.spellengine.castmodifiers.IModifier;
import dev.spellengine.events.SpellTargetEvent;
import dev.spellengine.events.SpellTargetLocationEvent;
import dev.spellengine.events.MagicSpellsGenericPlayerEvent;
import dev.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("power")
public class PowerCondition extends OperatorCondition implements IModifier {

	private float power;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.length() < 2 || !super.initialize(var)) return false;

		try {
			power = Float.parseFloat(var.substring(1));
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	@Override
	public boolean apply(SpellCastEvent event) {
		return power(event.getPower());
	}

	@Override
	public boolean apply(ManaChangeEvent event) {
		// No power to check
		return false;
	}

	@Override
	public boolean apply(SpellTargetEvent event) {
		return power(event.getPower());
	}

	@Override
	public boolean apply(SpellTargetLocationEvent event) {
		return power(event.getPower());
	}

	@Override
	public boolean apply(MagicSpellsGenericPlayerEvent event) {
		// No power to check
		return false;
	}

	@Override
	public ModifierResult apply(LivingEntity caster, SpellData data) {
		return new ModifierResult(data, power(data.power()));
	}

	@Override
	public ModifierResult apply(LivingEntity caster, LivingEntity target, SpellData data) {
		return new ModifierResult(data, power(data.power()));
	}

	@Override
	public ModifierResult apply(LivingEntity caster, Location target, SpellData data) {
		return new ModifierResult(data, power(data.power()));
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

	public boolean power(float spellPower) {
		return compare(spellPower, power);
	}

}
