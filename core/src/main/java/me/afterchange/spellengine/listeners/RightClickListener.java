package me.afterchange.spellengine.listeners;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.player.PlayerInteractEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.SpellEngineServices;

public class RightClickListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	private final Map<CastItem, Spell> rightClickCastItems = new HashMap<>();
	private final Map<String, Long> lastCast = new HashMap<>();
	
	public RightClickListener(SpellEngineServices services) {
		this.services = services;
		for (Spell spell : services.getSpellRegistry().getSpells()) {
			for (CastItem item : spell.getRightClickCastItems()) {
				if (item == null) continue;

				Spell old = rightClickCastItems.put(item, spell);
				if (old != null)
					MagicLog.error("The spell '" + spell.getInternalName() + "' has same right-click-cast-item as '" + old.getInternalName() + "'!");
			}
		}
	}
	
	public boolean hasRightClickCastItems() {
		return !rightClickCastItems.isEmpty();
	}
	
	@EventHandler
	public void onRightClick(final PlayerInteractEvent event) {
		if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (!event.hasItem()) return;

		ItemStack item = event.getItem();
		if (item == null) return;

		final Spell spell = rightClickCastItems.get(new CastItem(item));
		if (spell == null) return;

		Player player = event.getPlayer();
		if (services.getSettings().isRespectingItemCooldowns() && player.hasCooldown(item)) return;

		Spellbook spellbook = services.getSpellbook(player);
		if (!spellbook.hasSpell(spell) || !spellbook.canCast(spell)) return;

		if (!spell.isIgnoringGlobalCooldown()) {
			Long lastCastTime = lastCast.get(player.getName());
			if (lastCastTime != null && lastCastTime + services.getSettings().getGlobalCooldown() > System.currentTimeMillis()) return;
			lastCast.put(player.getName(), System.currentTimeMillis());
		}
			
		MagicScheduler.runLater(() -> spell.hardCast(new SpellData(player)), 0);
		event.setCancelled(true);
	}
	
}
