package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("resourcepack")
public class ResourcePackListener extends PassiveListener {

	private final EnumSet<Status> packStatus = EnumSet.noneOf(Status.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split(",")) {
			s = s.trim().toUpperCase();

			switch (s) {
				case "LOADED":
					packStatus.add(Status.SUCCESSFULLY_LOADED);
					break;
				case "FAILED":
					packStatus.add(Status.FAILED_DOWNLOAD);
					break;
				default:
					try {
						Status status = Status.valueOf(s);
						packStatus.add(status);
					} catch (IllegalArgumentException e) {
						MagicLog.error("Invalid resource pack status '" + s + "' in resourcepack trigger on passive spell '" + passiveSpell.getInternalName() + "'");
					}
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onPlayerResourcePack(PlayerResourcePackStatusEvent event) {
		if (!packStatus.isEmpty() && !packStatus.contains(event.getStatus())) return;
		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;
		passiveSpell.activate(caster);
	}

}
