package me.afterchange.spellengine.listeners;

import me.afterchange.spellengine.util.Util;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.StorageHandler;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.util.managers.ExperienceBarManager;
import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.util.recipes.CustomRecipes;

public class MagicPlayerListener implements Listener {

	/**
	 * Reads the player's spellbook and variables while they log in, off the main thread,
	 * so joining does not wait for files or the database.
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void onPreLogin(AsyncPlayerPreLoginEvent event) {
		if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

		// A reload may unload SpellEngine while the player logs in. Preloading is only a head start:
		// without it, the data is read when the player joins.
		StorageHandler storage;
		VariableManager variables;
		try {
			if (!SpellEngine.isLoaded()) return;
			storage = SpellEngine.getStorageHandler();
			variables = SpellEngine.getVariableManager();
		} catch (NullPointerException e) {
			return;
		}

		UUID uuid = event.getUniqueId();
		String name = event.getName();
		if (storage != null) storage.preload(uuid, name);
		if (variables != null) variables.preloadPlayerVariables(name, uuid.toString().replace("-", ""));
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();

		SpellEngine.getSpellbooks().put(player.getUniqueId(), new Spellbook(player));

		if (SpellEngine.getManaHandler() != null) SpellEngine.getManaHandler().createManaBar(player);

		player.discoverRecipes(CustomRecipes.getAutoDiscover());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		Player player = event.getPlayer();

		Spellbook spellbook = SpellEngine.getSpellbooks().remove(player.getUniqueId());
		if (spellbook != null) spellbook.destroy();

		ExperienceBarManager expBar = SpellEngine.getExpBarManager();
		if (expBar != null) expBar.forget(player);

		player.undiscoverRecipes(CustomRecipes.getAutoDiscover());
		// Last: other quit handlers (variable saves) may still look the player up by name.
		Util.forgetUniqueId(player.getName());
	}
	
	// First, so the spellbook is the new world's before other plugins teach or save spells on this event.
	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
		if (!SpellEngine.arePlayerSpellsSeparatedPerWorld()) return;
		Player player = event.getPlayer();
		SpellEngine.debug("Player '" + player.getName() + "' changed from world '" + event.getFrom().getName() + "' to '" + player.getWorld().getName() + "', reloading spells");
		SpellEngine.getSpellbook(player).reload();
	}

	@EventHandler(ignoreCancelled = true)
	public void onDamage(EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		SpellUtil.updateManaBar(player);
	}

	@EventHandler(ignoreCancelled = true)
	public void onHealthRegain(EntityRegainHealthEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		SpellUtil.updateManaBar(player);
	}

	@EventHandler(ignoreCancelled = true)
	public void onFoodLevelChange(FoodLevelChangeEvent event) {
		SpellUtil.updateManaBar((Player) event.getEntity());
	}
	
}
