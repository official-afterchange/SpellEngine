package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.SpellEngine;
import dev.spellengine.util.SpellData;
import dev.spellengine.spelleffects.SpellEffect;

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
