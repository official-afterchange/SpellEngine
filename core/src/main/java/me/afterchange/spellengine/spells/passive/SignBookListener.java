package me.afterchange.spellengine.spells.passive;

import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;

import org.jetbrains.annotations.NotNull;

import net.kyori.adventure.text.Component;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerEditBookEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.util.text.ComponentUtil;

// Trigger variable is optional
// If not specified, it will trigger on any book
// If specified, it should be a comma separated list of page text to trigger on
@Name("signbook")
public class SignBookListener extends PassiveListener {

	private final Set<String> text = new HashSet<>();

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		text.addAll(Arrays.asList(var.split(",")));
	}

	@OverridePriority
	@EventHandler
	public void onBookEdit(PlayerEditBookEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!event.isSigning()) return;

		Player player = event.getPlayer();
		if (!canTrigger(player)) return;

		if (text.isEmpty()) {
			boolean casted = passiveSpell.activate(player);
			if (cancelDefaultAction(casted)) event.setCancelled(true);
			return;
		}

		for (Component page : event.getNewBookMeta().pages()) {
			if (!text.contains(ComponentUtil.getStringFromComponent(page))) continue;
			boolean casted = passiveSpell.activate(player);
			if (cancelDefaultAction(casted)) event.setCancelled(true);
			return;
		}
	}

}
