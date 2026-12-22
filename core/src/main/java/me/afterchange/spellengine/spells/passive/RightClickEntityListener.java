package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.entity.MobUtil;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

// Trigger variable option is optional
// If not defined, it will trigger regardless of entity type
// If specified, it should be a comma separated list of entity types to accept
@Name("rightclickentity")
public class RightClickEntityListener extends PassiveListener {

	private final EnumSet<EntityType> entities = EnumSet.noneOf(EntityType.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.replace(" ", "").split(",")) {
			EntityType type = MobUtil.getEntityType(s);
			if (type == null) {
				MagicLog.error("Invalid entity type '" + s + "' in rightclickentity trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				continue;
			}

			entities.add(type);
		}
	}

	@OverridePriority
	@EventHandler
	public void onRightClickEntity(PlayerInteractAtEntityEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		// Once a click: the off hand fires the event too.
		if (event.getHand() != EquipmentSlot.HAND) return;

		Entity entity = event.getRightClicked();
		if (!entities.isEmpty() && !entities.contains(entity.getType())) return;

		Player caster = event.getPlayer();
		if (!canTrigger(caster)) return;

		boolean casted = entity instanceof LivingEntity ? passiveSpell.activate(caster, (LivingEntity) entity)
				: passiveSpell.activate(caster, entity.getLocation());
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
