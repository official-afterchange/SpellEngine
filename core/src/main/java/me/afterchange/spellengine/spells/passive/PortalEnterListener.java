package me.afterchange.spellengine.spells.passive;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;

import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.events.PortalEnterEvent;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("portalenter")
public class PortalEnterListener extends PassiveListener {

	private SpellFilter filter;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		filter = SpellFilter.fromLegacyString(var);
	}

	@OverridePriority
	@EventHandler
	public void onEnter(PortalEnterEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		LivingEntity entity = event.getEntity();
		if (!canTrigger(entity)) return;

		if (filter != null && !filter.check(event.getPortalSpell())) return;

		boolean casted = passiveSpell.activate(entity);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
