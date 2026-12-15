package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.castmodifiers.conditions.util.OperatorCondition;

@Name("mana")
public class ManaCondition extends OperatorCondition {

	private ManaHandler mana;

	private int amount;
	private boolean percent = false;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.length() < 2 || !super.initialize(var)) return false;

		String number = var.substring(1);

		mana = SpellEngine.getManaHandler();
		if (mana == null) return false;

		try {
			if (number.endsWith("%")) {
				percent = true;
				number = number.replace("%", "");
			}
			amount = Integer.parseInt(number);
			return true;
		} catch (NumberFormatException e) {
			DebugHandler.debugNumberFormat(e);
			return false;
		}
	}

	@Override
	public boolean check(LivingEntity caster) {
		return mana(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return mana(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean mana(LivingEntity target) {
		if (!(target instanceof Player pl)) return false;
		double currentMana = mana.getMana(pl);
		double percentMana = currentMana / mana.getMaxMana(pl) * 100D;
		return compare(percent ? percentMana : currentMana, amount);
	}

}
