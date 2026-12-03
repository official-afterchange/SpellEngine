package dev.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.Name;
import dev.spellengine.Spellbook;
import dev.spellengine.MagicSpells;
import dev.spellengine.util.SpellFilter;
import dev.spellengine.castmodifiers.Condition;

@Name("spellselected")
public class SpellSelectedCondition extends Condition {

	private SpellFilter filter;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		filter = SpellFilter.fromLegacyString(var);
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return spellSelected(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return spellSelected(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return spellSelected(caster);
	}

	private boolean spellSelected(LivingEntity target) {
		if (!(target instanceof Player pl)) return false;
		Spellbook spellbook = MagicSpells.getSpellbook(pl);
		ItemStack item = pl.getInventory().getItemInMainHand();

		return filter != null && filter.check(spellbook.getActiveSpell(item));
	}

}
