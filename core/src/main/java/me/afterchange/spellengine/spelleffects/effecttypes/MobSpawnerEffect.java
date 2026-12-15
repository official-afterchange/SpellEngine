package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

/**
 * Plays the mob spawner flames effect.
 */
@Name("spawn")
public class MobSpawnerEffect extends SpellEffect {

	private ConfigData<Integer> radius;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		radius = ConfigDataUtil.getInteger(config, "radius", 64);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		int radius = this.radius.get(data);
		location.getWorld().playEffect(location, Effect.MOBSPAWNER_FLAMES, 0, radius);
		return null;
	}

}
