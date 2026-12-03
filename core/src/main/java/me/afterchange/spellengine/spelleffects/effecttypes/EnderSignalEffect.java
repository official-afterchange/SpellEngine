package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.Name;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spelleffects.SpellEffect;

@Name("ender")
public class EnderSignalEffect extends SpellEffect {

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		// TODO make a config loading schema
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		location.getWorld().playEffect(location, Effect.ENDER_SIGNAL, 0);
		return null;
	}

}
