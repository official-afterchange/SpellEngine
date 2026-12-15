package me.afterchange.spellengine.spells.passive;

import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import com.destroystokyo.paper.event.entity.EntityJumpEvent;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

// Cancelling this event causes the entity to be teleported back
// to the location they jumped from. This may cause unintended effects
// such as velocity being reset for the entity.
// The effect of the player's jump attempt is not visible to other
// players, but it is visible to the player doing the jump action.
@Name("jump")
public class JumpListener extends PassiveListener {

	@Override
	public void initialize(@NotNull String var) {
	}

	@OverridePriority
	@EventHandler
	public void onJump(EntityJumpEvent event) {
		handleEvent(event.getEntity(), event);
	}

	@OverridePriority
	@EventHandler
	public void onJump(PlayerJumpEvent event) {
		handleEvent(event.getPlayer(), event);
	}

	private void handleEvent(LivingEntity caster, Cancellable event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!canTrigger(caster)) return;

		boolean casted = passiveSpell.activate(caster);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
