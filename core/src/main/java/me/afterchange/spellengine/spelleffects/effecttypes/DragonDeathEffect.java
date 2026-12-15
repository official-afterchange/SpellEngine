package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spelleffects.SpellEffect;

@Name("dragondeath")
public class DragonDeathEffect extends SpellEffect {

	@Override
	protected void loadFromConfig(ConfigurationSection config) {

	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		SpellEngine.getVolatileCodeHandler().playDragonDeathEffect(location);
		return null;
	}

}
