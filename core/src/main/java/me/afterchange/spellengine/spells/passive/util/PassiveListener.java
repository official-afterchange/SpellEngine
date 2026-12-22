package me.afterchange.spellengine.spells.passive.util;

import java.util.Collection;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.magicitems.MagicItemData;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.util.entity.ValidTargetList;
import me.afterchange.spellengine.SpellEngineServices;

/**
 * Annotations:
 * <ul>
 *     <li>{@link Name} (required): Holds the configuration name of the passive listener.</li>
 *     <li>{@link DependsOn} (optional): Requires listed plugins to be enabled before this passive listener is created.</li>
 * </ul>
 */
public abstract class PassiveListener implements Listener {

	// The services of the load this passive listener was made in: options, spells, spellbooks and managers.
	protected final SpellEngineServices services = SpellEngine.services();

	protected PassiveSpell passiveSpell;

	protected EventPriority priority;

	public PassiveSpell getPassiveSpell() {
		return passiveSpell;
	}

	public void setPassiveSpell(PassiveSpell passiveSpell) {
		this.passiveSpell = passiveSpell;
	}

	public EventPriority getEventPriority() {
		return priority;
	}

	public void setEventPriority(EventPriority priority) {
		this.priority = priority;
	}

	public boolean canTrigger(LivingEntity caster) {
		return canTrigger(caster, true);
	}

	public boolean canTrigger(LivingEntity caster, boolean ignoreGameMode) {
		ValidTargetList triggerList = passiveSpell.getTriggerList();
		if (!triggerList.canTarget(caster, ignoreGameMode)) return false;

		if (caster instanceof Player player && !passiveSpell.isHelperSpell()) {
			Spellbook spellbook = services.getSpellbook(player);
			return spellbook.hasSpell(passiveSpell, true);
		}

		return true;
	}
		
	public boolean cancelDefaultAction(boolean casted) {
		if (passiveSpell == null) return true;
		if (casted && passiveSpell.cancelDefaultAction()) return true;
		if (!casted && passiveSpell.cancelDefaultActionWhenCastFails()) return true;
		return false;
	}
	
	public boolean isCancelStateOk(boolean cancelled) {
		if (passiveSpell == null) return false;
		if (passiveSpell.ignoreCancelled() && cancelled) return false;
		if (passiveSpell.requireCancelledEvent() && !cancelled) return false;
		return true;
	}
	
	/**
	 * Whether the item matches one of the items of the trigger: the check the item triggers share.
	 */
	protected static boolean anyMatches(Collection<MagicItemData> items, MagicItemData itemData) {
		for (MagicItemData data : items) {
			if (data.matches(itemData)) return true;
		}
		return false;
	}

	public abstract void initialize(@NotNull String var);

	/**
	 * @return whether this trigger can be written as a string ({@code - damage}), or only as a section
	 *         ({@code - trigger: damage})
	 */
	public boolean supportsStringFormat() {
		return true;
	}

	public boolean initialize(@NotNull ConfigurationSection config) {
		return false;
	}

	public void turnOff() {
		// No op
	}
	
	@Override
	public boolean equals(Object other) {
		return this == other; // Don't want to make things equal unless they are the same object
	}
	
}
