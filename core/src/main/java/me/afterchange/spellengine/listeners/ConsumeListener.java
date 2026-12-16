package me.afterchange.spellengine.listeners;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellCastResult;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.SpellEngineServices;

public class ConsumeListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	private Map<CastItem, Spell> consumeCastItems = new HashMap<>();
	private Map<String, Long> lastCast = new HashMap<>();
	
	public ConsumeListener(SpellEngineServices services) {
		this.services = services;
		for (Spell spell : services.getSpellRegistry().getSpells()) {
			for (CastItem item : spell.getConsumeCastItems()) {
				Spell old = consumeCastItems.put(item, spell);
				if (old == null) continue;
				MagicLog.error("The spell '" + spell.getInternalName() + "' has same consume-cast-item as '" + old.getInternalName() + "'!");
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
		if (lastCastTime != null && lastCastTime + services.getSettings().getGlobalCooldown() > System.currentTimeMillis()) return;
		lastCast.put(player.getName(), System.currentTimeMillis());

		if (services.getSpellbook(player).canCast(spell)) {
			SpellCastResult result = spell.hardCast(new SpellData(player));
			if (result.state != SpellCastState.NORMAL) event.setCancelled(true);
		}
	}

}
