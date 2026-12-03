package me.afterchange.spellengine.events;

import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public class SpellEngineEntityRegainHealthEvent extends EntityRegainHealthEvent implements ISpellEngineCompatEvent {

	public SpellEngineEntityRegainHealthEvent(Entity entity, double amount, RegainReason regainReason) {
		super(entity, amount, regainReason);
	}

}
