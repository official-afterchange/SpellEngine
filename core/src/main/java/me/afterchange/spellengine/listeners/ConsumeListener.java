package me.afterchange.spellengine.listeners;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.CastItem;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellCastResult;

public class ConsumeListener implements Listener {

	private Map<CastItem, Spell> consumeCastItems = new HashMap<>();
	private Map<String, Long> lastCast = new HashMap<>();
	
	public ConsumeListener() {
		for (Spell spell : SpellEngine.getSpells().values()) {
			for (CastItem item : spell.getConsumeCastItems()) {
				Spell old = consumeCastItems.put(item, spell);
				if (old == null) continue;
				SpellEngine.error("The spell '" + spell.getInternalName() + "' has same consume-cast-item as '" + old.getInternalName() + "'!");
			}
		}
	}
	
	public boolean hasConsumeCastItems() {
		return !consumeCastItems.isEmpty();
	}
	
	@EventHandler
	public void onConsume(final PlayerItemConsumeEvent event) {
		CastItem castItem = new CastItem(event.getItem());
		final Spell spell = consumeCastItems.get(castItem);
		if (spell == null) return;

		Player player = event.getPlayer();
		Long lastCastTime = lastCast.get(player.getName());
		if (lastCastTime != null && lastCastTime + SpellEngine.getSettings().getGlobalCooldown() > System.currentTimeMillis()) return;
		lastCast.put(player.getName(), System.currentTimeMillis());

		if (SpellEngine.getSpellbook(player).canCast(spell)) {
			SpellCastResult result = spell.hardCast(new SpellData(player));
			if (result.state != SpellCastState.NORMAL) event.setCancelled(true);
		}
	}

}
