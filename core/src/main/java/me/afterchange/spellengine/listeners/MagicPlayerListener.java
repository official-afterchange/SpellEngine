package me.afterchange.spellengine.listeners;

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
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.SpellEngineServices;

public class MagicPlayerListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	public MagicPlayerListener(SpellEngineServices services) {
		this.services = services;
	}

	/**
	 * Reads the player's spellbook and variables while they log in, off the main thread,
	 * so joining does not wait for files or the database.
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void onPreLogin(AsyncPlayerPreLoginEvent event) {
		if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

		// A reload may unload SpellEngine while the player logs in: these are then null, or already closed.
		// Preloading is only a head start: without it, the data is read when the player joins.
		if (!SpellEngine.isLoaded()) return;
		StorageHandler storage = services.getStorageHandler();
		VariableManager variables = services.getVariableManager();

		UUID uuid = event.getUniqueId();
		String name = event.getName();
		if (storage != null) storage.preload(uuid, name);
		if (variables != null) variables.preloadPlayerVariables(name, uuid.toString().replace("-", ""));
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();

		services.getSpellbooks().put(player.getUniqueId(), new Spellbook(services, player));

		if (services.getManaHandler() != null) services.getManaHandler().createManaBar(player);

		player.discoverRecipes(services.getCustomRecipes().getAutoDiscover());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerQuit(PlayerQuitEvent event) {
		Player player = event.getPlayer();

		Spellbook spellbook = services.getSpellbooks().remove(player.getUniqueId());
		if (spellbook != null) spellbook.destroy();

		ExperienceBarManager expBar = services.getExpBarManager();
		if (expBar != null) expBar.forget(player);

		player.undiscoverRecipes(services.getCustomRecipes().getAutoDiscover());
		// Last: other quit handlers (variable saves) may still look the player up by name.
		PlayerUtil.forgetUniqueId(player.getName());
	}
	
	// First, so the spellbook is the new world's before other plugins teach or save spells on this event.
	@EventHandler(priority = EventPriority.LOWEST)
	public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
		if (!services.getSettings().arePlayerSpellsSeparatedPerWorld()) return;
		Player player = event.getPlayer();
		MagicLog.debug("Player '" + player.getName() + "' changed from world '" + event.getFrom().getName() + "' to '" + player.getWorld().getName() + "', reloading spells");
		services.getSpellbook(player).reload();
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
