package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.util.item.ItemUtil;
import me.afterchange.spellengine.runtime.MagicLog;

// Trigger variable accepts a comma separated list of blocks to accept
@Name("rightclickblocktype")
public class RightClickBlockTypeListener extends PassiveListener {

	private final EnumSet<Material> materials = EnumSet.noneOf(Material.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split(",")) {
			s = s.trim();
			Material m = ItemUtil.getMaterial(s);
			if (m == null) {
				MagicLog.error("Invalid block type on rightclickblocktype trigger '" + var + "' on passive spell '" + passiveSpell.getInternalName() + "'");
				continue;
			}

			materials.add(m);
		}
	}

	@OverridePriority
	@EventHandler
	public void onRightClick(PlayerInteractEvent event) {
		if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		// Once a click: the off hand fires the event too.
		if (event.getHand() != EquipmentSlot.HAND) return;
		if (!isCancelStateOk(isCancelled(event))) return;

		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		Block block = event.getClickedBlock();
		if (block == null) return;

		if (!materials.isEmpty() && !materials.contains(block.getType())) return;

		boolean casted = passiveSpell.activate(event.getPlayer(), block.getLocation().add(0.5, 0.5, 0.5));
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

	private boolean isCancelled(PlayerInteractEvent event) {
		return event.useInteractedBlock() == Event.Result.DENY;
	}

}
