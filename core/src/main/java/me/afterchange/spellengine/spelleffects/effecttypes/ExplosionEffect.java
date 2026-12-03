package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.Name;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spelleffects.SpellEffect;

@Name("explosion")
public class ExplosionEffect extends SpellEffect {

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		// TODO make a config loading schema
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		location.getWorld().createExplosion(location, 0F);
		return null;
	}

}
