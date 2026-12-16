package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.DyeColor;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerShearEntityEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

// Optional trigger variable that can either be set to a dye color to accept or "all"
@Name("sheepshear")
public class SheepShearListener extends PassiveListener {

	private final EnumSet<DyeColor> dyeColors = EnumSet.noneOf(DyeColor.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split(",")) {
			try {
				DyeColor color = DyeColor.valueOf(s.trim().toUpperCase());
				dyeColors.add(color);
			} catch (IllegalArgumentException e) {
				MagicLog.error("Invalid dye color '" + s + "' in sheepshear trigger on passive spell '" + passiveSpell.getInternalName() + "'");
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onSheepShear(PlayerShearEntityEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		Entity entity = event.getEntity();
		if (!(entity instanceof Sheep)) return;

		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		Sheep target = (Sheep) event.getEntity();
		if (!dyeColors.isEmpty() && !dyeColors.contains(target.getColor())) return;

		boolean casted = passiveSpell.activate(caster, target);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
