package me.afterchange.spellengine.spells.passive;

import java.util.Set;
import java.util.EnumSet;

import org.jetbrains.annotations.NotNull;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityTargetEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

import static org.bukkit.event.entity.EntityTargetEvent.TargetReason;

@Name("entitytarget")
public class EntityTargetListener extends PassiveListener {

	private final Set<TargetReason> targetReasons = EnumSet.noneOf(TargetReason.class);

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;
		for (String s : var.split("\\|")) {
			try {
				TargetReason reason = TargetReason.valueOf(s.trim().toUpperCase());
				targetReasons.add(reason);
			} catch (IllegalArgumentException e) {
				MagicLog.error("Invalid target reason'" + s + "' in entitytarget trigger on passive spell '" + passiveSpell.getInternalName() + "'.");
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onEntityTarget(EntityTargetEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!(event.getEntity() instanceof LivingEntity caster)) return;
		if (!(event.getTarget() instanceof LivingEntity target)) return;

		if (!targetReasons.isEmpty() && !targetReasons.contains(event.getReason())) return;
		if (!canTrigger(caster)) return;

		boolean casted = passiveSpell.activate(caster, target);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
