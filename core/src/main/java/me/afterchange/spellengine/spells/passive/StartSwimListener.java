package me.afterchange.spellengine.spells.passive;

import org.jetbrains.annotations.NotNull;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityToggleSwimEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("startswim")
public class StartSwimListener extends PassiveListener {

	@Override
	public void initialize(@NotNull String var) {
	}

	@OverridePriority
	@EventHandler
	public void onSwim(EntityToggleSwimEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!(event.getEntity() instanceof LivingEntity caster)) return;
		if (!event.isSwimming()) return;
		if (!canTrigger(caster)) return;
		passiveSpell.activate(caster);
	}

}
