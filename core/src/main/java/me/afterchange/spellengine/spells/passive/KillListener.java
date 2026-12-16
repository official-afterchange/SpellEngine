package me.afterchange.spellengine.spells.passive;

import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDeathEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.entity.MobUtil;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

// Trigger variable is optional
// If not specified, it will trigger on any entity type
// If specified, it should be a comma separated list of entity types to trigger on
@Name("kill")
public class KillListener extends PassiveListener {

	private final EnumSet<EntityType> types = EnumSet.noneOf(EntityType.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.replace(" ", "").split(",")) {
			EntityType type = MobUtil.getEntityType(s);
			if (type == null) {
				MagicLog.error("Invalid entity type '" + s + "' in kill trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				continue;
			}

			types.add(type);
		}
	}

	@OverridePriority
	@EventHandler
	public void onDeath(EntityDeathEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!types.isEmpty() && !types.contains(event.getEntityType())) return;

		LivingEntity caster = event.getEntity().getKiller();
		if (caster == null || !canTrigger(caster)) return;

		boolean casted = passiveSpell.activate(caster, event.getEntity());
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
