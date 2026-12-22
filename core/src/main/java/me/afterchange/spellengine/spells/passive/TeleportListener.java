package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

// Optional trigger variable of comma separated list of teleport causes to accept
@Name("teleport")
public class TeleportListener extends PassiveListener {

	private final EnumSet<TeleportCause> teleportCauses = EnumSet.noneOf(TeleportCause.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split(",")) {
			try {
				TeleportCause cause = TeleportCause.valueOf(s.trim().toUpperCase());
				teleportCauses.add(cause);
			} catch (IllegalArgumentException e) {
				// Keep to support old usage
				String compat = s.trim().toUpperCase().replace("_", "");
				boolean found = false;

				for (TeleportCause cause : TeleportCause.values()) {
					if (!cause.name().replace("_", "").equals(compat)) continue;
					teleportCauses.add(cause);
					found = true;
					break;
				}

				if (!found)
					MagicLog.error("Invalid teleport cause '" + s + "' in teleport trigger on passive spell '" + passiveSpell.getInternalName() + "'");
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onTeleport(PlayerTeleportEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		if (!teleportCauses.isEmpty() && !teleportCauses.contains(event.getCause())) return;

		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		boolean casted = passiveSpell.activate(caster);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
