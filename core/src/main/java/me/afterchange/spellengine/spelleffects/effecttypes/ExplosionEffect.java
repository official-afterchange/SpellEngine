package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * Creates an explosion. With the default power of 0 it is purely visual.
 */
@Name("explosion")
public class ExplosionEffect extends SpellEffect {

	private ConfigData<Float> power;
	private ConfigData<Boolean> setFire;
	private ConfigData<Boolean> breakBlocks;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		power = ConfigDataUtil.getFloat(config, "power", 0F);
		setFire = ConfigDataUtil.getBoolean(config, "set-fire", false);
		breakBlocks = ConfigDataUtil.getBoolean(config, "break-blocks", false);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		location.getWorld().createExplosion(location, Math.max(power.get(data), 0F), setFire.get(data), breakBlocks.get(data));
		return null;
	}

}
