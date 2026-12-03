package me.afterchange.spellengine.listeners;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;

import io.papermc.paper.event.player.AsyncChatEvent;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class MagicChatListener implements Listener {

	@EventHandler(ignoreCancelled = true)
	public void onPlayerChat(final AsyncChatEvent event) {
		handleIncantation(event.getPlayer(), Util.getStringFromComponent(event.message()));
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
		boolean casted = handleIncantation(event.getPlayer(), event.getMessage());
		if (casted) event.setCancelled(true);
	}

	private boolean handleIncantation(Player player, String message) {
		argument_check:
		if (message.contains(" ")) {
			String[] split = message.split(" ");

			Spell spell = SpellEngine.getIncantations().get(split[0].toLowerCase() + " *");
			if (spell == null) break argument_check;

			if (!spell.isHelperSpell() && !SpellEngine.getSpellbook(player).hasSpell(spell))
				return false;

			String[] args = new String[split.length - 1];
			System.arraycopy(split, 1, args, 0, args.length);

			SpellEngine.scheduleDelayedTask(() -> spell.hardCast(new SpellData(player, 1f, args)), 0);
			return true;
		}

		Spell spell = SpellEngine.getIncantations().get(message.toLowerCase());
		if (spell == null || !spell.isHelperSpell() && !SpellEngine.getSpellbook(player).hasSpell(spell))
			return false;

		SpellEngine.scheduleDelayedTask(() -> spell.hardCast(new SpellData(player)), 0);
		return true;
	}

}
