package me.afterchange.spellengine.spells.passive;

import java.util.List;
import java.util.EnumSet;
import java.util.ArrayList;

import org.jetbrains.annotations.NotNull;

import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent.*;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.handlers.PotionEffectHandler;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("potioneffect")
public class PotionEffectListener extends PassiveListener {

	private boolean isAnyType = false;
	private EnumSet<Cause> causes = EnumSet.allOf(Cause.class);
	private EnumSet<Action> actions = EnumSet.allOf(Action.class);
	private final List<PotionEffectType> types = new ArrayList<>();

	@Override
	public void initialize(@NotNull String var) {
		// No argument: any effect, any action, any cause.
		if (var.isBlank()) {
			isAnyType = true;
			return;
		}

		String[] splits = var.trim().toUpperCase().split(" ");
		if (splits[0].equals("*")) isAnyType = true;
		else {
			for (String s : splits[0].split(",")) {
				PotionEffectType type = PotionEffectHandler.getPotionEffectType(s);

				if (type == null) {
					MagicLog.error("Invalid effect '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
				else types.add(type);
			}
		}

		// The listed actions and causes only: the sets start empty, and are all of them when none is valid.
		if (splits.length > 1 && !splits[1].equals("*")) {
			actions = EnumSet.noneOf(Action.class);
			for (String s : splits[1].split(",")) {
				try {
					actions.add(Action.valueOf(s));
				} catch (IllegalArgumentException e) {
					MagicLog.error("Invalid action '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
			}
			if (actions.isEmpty()) actions = EnumSet.allOf(Action.class);
		}

		if (splits.length > 2 && !splits[2].equals("*")) {
			causes = EnumSet.noneOf(Cause.class);
			for (String s : splits[2].split(",")) {
				try {
					causes.add(Cause.valueOf(s));
				} catch (IllegalArgumentException e) {
					MagicLog.error("Invalid cause '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
			}
			if (causes.isEmpty()) causes = EnumSet.allOf(Cause.class);
		}
	}

	@OverridePriority
	@EventHandler
	public void onPotionEffect(EntityPotionEffectEvent event) {
		if (!(event.getEntity() instanceof LivingEntity entity)) return;
		if (!isCancelStateOk(event.isCancelled())) return;

		if (!actions.contains(event.getAction()) || !causes.contains(event.getCause())) return;
		if (!canTrigger(entity)) return;

		if (!isAnyType) {
			// The effect used by the event is referenced differently based on the action, so unfortunately this is needed.
			PotionEffectType type = switch (event.getAction()) {
				case ADDED -> {
					PotionEffect effect = event.getNewEffect();
					yield effect == null ? null : effect.getType();
				}
				case CHANGED -> event.getModifiedType();
				case REMOVED, CLEARED -> {
					PotionEffect effect = event.getOldEffect();
					yield effect == null ? null : effect.getType();
				}
			};

			if (type == null || !types.contains(type)) return;
		}

		boolean casted = passiveSpell.activate(entity);
		if (cancelDefaultAction(casted)) event.setCancelled(true);
	}

}
