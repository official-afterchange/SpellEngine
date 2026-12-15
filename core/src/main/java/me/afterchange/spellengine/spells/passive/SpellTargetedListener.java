package me.afterchange.spellengine.spells.passive;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

// Optional trigger variable of comma separated list of internal spell names to accept
@Name("spelltargeted")
public class SpellTargetedListener extends PassiveListener {

	private SpellFilter filter;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		filter = SpellFilter.fromLegacyString(var);
	}

	@OverridePriority
	@EventHandler
	public void onSpellTarget(SpellTargetEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		LivingEntity target = event.getTarget();
		if (!canTrigger(target)) return;

		if (filter != null && !filter.check(event.getSpell())) return;

		boolean casted = passiveSpell.activate(target, event.getCaster());
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
