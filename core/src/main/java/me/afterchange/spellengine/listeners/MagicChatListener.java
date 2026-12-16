package me.afterchange.spellengine.listeners;

import java.util.Map;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;

import io.papermc.paper.event.player.AsyncChatEvent;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.SpellEngineServices;

public class MagicChatListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	public MagicChatListener(SpellEngineServices services) {
		this.services = services;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerChat(final AsyncChatEvent event) {
		Player player = event.getPlayer();
		String message = ComponentUtil.getStringFromComponent(event.message());

		// Chat runs off the main thread: look the incantation up on the main thread, where spells and spellbooks live.
		if (Bukkit.isPrimaryThread()) {
			castIncantation(player, message);
			return;
		}

		SpellEngine plugin = SpellEngine.getInstance();
		if (plugin == null || !plugin.isEnabled()) return;
		try {
			MagicScheduler.run(() -> castIncantation(player, message));
		} catch (IllegalPluginAccessException ignored) {
			// The plugin was disabled in the meantime.
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
		Runnable cast = findIncantation(event.getPlayer(), event.getMessage());
		if (cast == null) return;

		event.setCancelled(true);
		MagicScheduler.runLater(cast, 0);
	}

	private static void castIncantation(Player player, String message) {
		if (!player.isOnline()) return;

		Runnable cast = findIncantation(player, message);
		if (cast != null) cast.run();
	}

	/**
	 * Finds the spell a message incants. Call it on the main thread.
	 *
	 * @return what casts the spell, or {@code null} if the message incants no spell the player knows
	 */
	private static Runnable findIncantation(Player player, String message) {
		// Unloaded during a reload.
		Map<String, Spell> incantations = SpellEngine.services().getSpellRegistry().getIncantations();
		if (incantations == null || !SpellEngine.isLoaded()) return null;

		if (message.contains(" ")) {
			String[] split = message.split(" ");

			Spell spell = incantations.get(split[0].toLowerCase() + " *");
			if (spell != null) {
				if (!knows(player, spell)) return null;

				String[] args = new String[split.length - 1];
				System.arraycopy(split, 1, args, 0, args.length);

				return () -> spell.hardCast(new SpellData(player, 1f, args));
			}
		}

		Spell spell = incantations.get(message.toLowerCase());
		if (spell == null || !knows(player, spell)) return null;

		return () -> spell.hardCast(new SpellData(player));
	}

	private static boolean knows(Player player, Spell spell) {
		return spell.isHelperSpell() || SpellEngine.services().getSpellbook(player).hasSpell(spell);
	}

}
