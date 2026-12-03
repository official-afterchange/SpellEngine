package dev.spellengine.listeners;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.player.PlayerInteractEvent;

import dev.spellengine.Spell;
import dev.spellengine.Spellbook;
import dev.spellengine.MagicSpells;
import dev.spellengine.util.CastItem;
import dev.spellengine.util.SpellData;

public class RightClickListener implements Listener {

	private final Map<CastItem, Spell> rightClickCastItems = new HashMap<>();
	private final Map<String, Long> lastCast = new HashMap<>();
	
	public RightClickListener() {
		for (Spell spell : MagicSpells.getSpells().values()) {
			for (CastItem item : spell.getRightClickCastItems()) {
				if (item == null) continue;

				Spell old = rightClickCastItems.put(item, spell);
				if (old != null)
					MagicSpells.error("The spell '" + spell.getInternalName() + "' has same right-click-cast-item as '" + old.getInternalName() + "'!");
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
		if (MagicSpells.isRespectingItemCooldowns() && player.hasCooldown(item)) return;

		Spellbook spellbook = MagicSpells.getSpellbook(player);
		if (!spellbook.hasSpell(spell) || !spellbook.canCast(spell)) return;

		if (!spell.isIgnoringGlobalCooldown()) {
			Long lastCastTime = lastCast.get(player.getName());
			if (lastCastTime != null && lastCastTime + MagicSpells.getGlobalCooldown() > System.currentTimeMillis()) return;
			lastCast.put(player.getName(), System.currentTimeMillis());
		}
			
		MagicSpells.scheduleDelayedTask(() -> spell.hardCast(new SpellData(player)), 0);
		event.setCancelled(true);
	}
	
}
