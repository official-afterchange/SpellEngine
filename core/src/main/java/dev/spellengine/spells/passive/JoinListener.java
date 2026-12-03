package dev.spellengine.spells.passive;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;

import dev.spellengine.util.Name;
import dev.spellengine.util.OverridePriority;
import dev.spellengine.spells.passive.util.PassiveListener;

@Name("join")
public class JoinListener extends PassiveListener {

	@Override
	public void initialize(@NotNull String var) {
	}

	@OverridePriority
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		passiveSpell.activate(caster);
	}

}
