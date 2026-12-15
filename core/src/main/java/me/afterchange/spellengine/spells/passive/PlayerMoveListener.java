package me.afterchange.spellengine.spells.passive;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("playermove")
public class PlayerMoveListener extends PassiveListener {

	private double tolerance = -1;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		try {
			tolerance = Double.parseDouble(var);
		} catch (NumberFormatException e) {
			DebugHandler.debugNumberFormat(e);
		}
	}

	@OverridePriority
	@EventHandler
	public void onMove(PlayerMoveEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;
		if (tolerance >= 0 && LocationUtil.distanceLessThan(event.getFrom(), event.getTo(), tolerance)) return;

		boolean casted = passiveSpell.activate(caster);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
