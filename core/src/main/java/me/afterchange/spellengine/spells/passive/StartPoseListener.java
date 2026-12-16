package me.afterchange.spellengine.spells.passive;

import java.util.Set;
import java.util.EnumSet;

import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityPoseChangeEvent;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("startpose")
public class StartPoseListener extends PassiveListener {

	private Set<Pose> poses;

	@Override
	public void initialize(@NotNull String var) {
		if (var.isEmpty()) return;

		poses = EnumSet.noneOf(Pose.class);

		for (String pose : var.split(",")) {
			try {
				poses.add(Pose.valueOf(pose.trim().toUpperCase()));
			} catch (IllegalArgumentException e) {
				MagicLog.error("Invalid pose '" + pose + "' in startpose trigger on passive spell '" + passiveSpell.getInternalName() + "'");
			}
		}
	}

	@OverridePriority
	@EventHandler
	public void onPoseChange(EntityPoseChangeEvent event) {
		if (!(event.getEntity() instanceof LivingEntity caster) || !canTrigger(caster)) return;
		if (poses != null && !poses.contains(event.getPose())) return;

		passiveSpell.activate(caster);
	}

}
