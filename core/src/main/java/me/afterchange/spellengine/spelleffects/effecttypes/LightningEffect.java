package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.entity.LightningStrike;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * Strikes a harmless lightning bolt.
 */
@Name("lightning")
public class LightningEffect extends SpellEffect {

	private ConfigData<Integer> flashes;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		flashes = ConfigDataUtil.getInteger(config, "flashes", -1);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		LightningStrike strike = location.getWorld().strikeLightningEffect(location);

		int flashes = this.flashes.get(data);
		if (flashes >= 0) strike.setFlashCount(flashes);

		return null;
	}

}
