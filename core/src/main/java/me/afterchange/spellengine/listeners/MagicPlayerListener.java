package me.afterchange.spellengine.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellUtil;
import me.afterchange.spellengine.util.recipes.CustomRecipes;

public class MagicPlayerListener implements Listener {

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

		player.undiscoverRecipes(CustomRecipes.getAutoDiscover());
	}
	
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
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
