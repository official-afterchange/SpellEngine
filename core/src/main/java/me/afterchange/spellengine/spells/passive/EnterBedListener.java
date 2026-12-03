package me.afterchange.spellengine.spells.passive;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerBedEnterEvent;

import me.afterchange.spellengine.util.Name;
import me.afterchange.spellengine.util.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("enterbed")
public class EnterBedListener extends PassiveListener {

	@Override
	public void initialize(@NotNull String var) {
	}

	@OverridePriority
	@EventHandler
	public void onDeath(PlayerBedEnterEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		Player player = event.getPlayer();
		if (!canTrigger(player)) return;

		boolean casted = passiveSpell.activate(player);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
