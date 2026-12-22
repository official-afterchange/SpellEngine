package me.afterchange.spellengine.spells.passive;

import java.util.Set;
import java.util.HashSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryCloseEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.util.text.ComponentUtil;

// Optional trigger variable that may contain a comma separated list of inventory names to trigger on
@Name("inventoryclose")
public class InventoryCloseListener extends PassiveListener {

	private final Set<String> inventoryNames = new HashSet<>();

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split(",")) {
			inventoryNames.add(s.trim());
		}
	}

	@OverridePriority
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		// No names: any inventory.
		if (!inventoryNames.isEmpty() && !inventoryNames.contains(ComponentUtil.getStringFromComponent(event.getView().title()))) return;

		HumanEntity caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		passiveSpell.activate(caster);
	}

}
