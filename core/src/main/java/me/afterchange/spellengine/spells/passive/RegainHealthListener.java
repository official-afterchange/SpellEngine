package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("regainhealth")
public class RegainHealthListener extends PassiveListener {

	private final EnumSet<RegainReason> reasons = EnumSet.noneOf(RegainReason.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String datum : var.split(",")) {
			try {
				reasons.add(RegainReason.valueOf(datum.toUpperCase()));
			} catch (IllegalArgumentException e) {
				MagicLog.error("Invalid health regain reason '" + datum + "' in regainhealth trigger on passive spell '" + passiveSpell.getName() + "'");
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onRegainHealth(EntityRegainHealthEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		Entity entity = event.getEntity();
		if (!(entity instanceof LivingEntity caster)) return;
		if (!canTrigger(caster)) return;
		if (!reasons.isEmpty() && !reasons.contains(event.getRegainReason())) return;

		boolean casted = passiveSpell.activate(caster);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
