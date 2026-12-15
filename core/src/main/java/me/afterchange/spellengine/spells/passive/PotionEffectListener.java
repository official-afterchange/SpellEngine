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
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.handlers.PotionEffectHandler;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

@Name("potioneffect")
public class PotionEffectListener extends PassiveListener {

	private boolean isAnyType = false;
	private EnumSet<Cause> causes = EnumSet.allOf(Cause.class);
	private EnumSet<Action> actions = EnumSet.allOf(Action.class);
	private final List<PotionEffectType> types = new ArrayList<>();

	@Override
	public void initialize(@NotNull String var) {
		if (var.isBlank()) return;

		String[] splits = var.trim().toUpperCase().split(" ");
		if (splits[0].equals("*")) isAnyType = true;
		else {
			for (String s : splits[0].split(",")) {
				PotionEffectType type = PotionEffectHandler.getPotionEffectType(s);

				if (type == null) {
					SpellEngine.error("Invalid effect '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
				else types.add(type);
			}
		}

		if (splits.length > 1 && !splits[1].equals("*")) {
			for (String s : splits[1].split(",")) {
				try {
					Action action = Action.valueOf(s);
					actions.add(action);
				} catch (IllegalArgumentException e) {
					SpellEngine.error("Invalid action '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
			}
		} else actions = EnumSet.allOf(Action.class);

		if (splits.length > 1 && !splits[2].equals("*")) {
			for (String s : splits[2].split(",")) {
				try {
					Cause cause = Cause.valueOf(s);
					causes.add(cause);
				} catch (IllegalArgumentException e) {
					SpellEngine.error("Invalid cause '" + s + "' in potioneffect trigger on passive spell '" + passiveSpell.getInternalName() + "'");
				}
			}
		} else causes = EnumSet.allOf(Cause.class);
	}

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
