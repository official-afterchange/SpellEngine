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
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.SpellData;

public class LeftClickListener implements Listener {

	private final Map<CastItem, Spell> leftClickCastItems = new HashMap<>();
	private final Map<String, Long> lastCast = new HashMap<>();

	public LeftClickListener() {
		for (Spell spell : SpellEngine.spells()) {
			for (CastItem item : spell.getLeftClickCastItems()) {
				if (item == null) continue;

				Spell old = leftClickCastItems.put(item, spell);
				if (old != null)
					SpellEngine.error("The spell '" + spell.getInternalName() + "' has same left-click-cast-item as '" + old.getInternalName() + "'!");
			}
		}
	}

	public boolean hasLeftClickCastItems() {
		return !leftClickCastItems.isEmpty();
	}

	@EventHandler
	public void onLeftClick(final PlayerInteractEvent event) {
		if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
		if (!event.hasItem()) return;

		ItemStack item = event.getItem();
		if (item == null) return;

		final Spell spell = leftClickCastItems.get(new CastItem(item));
		if (spell == null) return;

		Player player = event.getPlayer();
		if (SpellEngine.getSettings().isRespectingItemCooldowns() && player.hasCooldown(item)) return;

		Spellbook spellbook = SpellEngine.getSpellbook(player);
		if (!spellbook.hasSpell(spell) || !spellbook.canCast(spell)) return;

		if (!spell.isIgnoringGlobalCooldown()) {
			Long lastCastTime = lastCast.get(player.getName());
			if (lastCastTime != null && lastCastTime + SpellEngine.getSettings().getGlobalCooldown() > System.currentTimeMillis()) return;
			lastCast.put(player.getName(), System.currentTimeMillis());
		}

		MagicScheduler.runLater(() -> spell.hardCast(new SpellData(player)), 0);
	}

}
