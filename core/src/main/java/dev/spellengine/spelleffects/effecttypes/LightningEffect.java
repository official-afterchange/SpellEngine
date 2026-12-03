package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;
import dev.spellengine.spelleffects.SpellEffect;

@Name("lightning")
public class LightningEffect extends SpellEffect {

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		// TODO make a config loading schema
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		location.getWorld().strikeLightningEffect(location);
		return null;
	}

}
