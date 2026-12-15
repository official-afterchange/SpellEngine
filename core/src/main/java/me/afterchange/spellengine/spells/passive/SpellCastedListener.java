package me.afterchange.spellengine.spells.passive;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

// Optional trigger variable of comma separated list of internal spell names to accept
@Name("spellcasted")
public class SpellCastedListener extends PassiveListener {

	private SpellFilter filter;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		filter = SpellFilter.fromLegacyString(var);
	}

	@OverridePriority
	@EventHandler
	public void onSpellCast(SpellCastedEvent event) {
		if (event.getSpellCastState() != SpellCastState.NORMAL) return;
		if (event.getPostCastAction() == PostCastAction.ALREADY_HANDLED) return;

		LivingEntity caster = event.getCaster();
		if (!canTrigger(caster)) return;

		Spell spell = event.getSpell();
		if (spell.equals(passiveSpell)) return;
		if (filter != null && !filter.check(spell)) return;

		passiveSpell.activate(caster);
	}

}
