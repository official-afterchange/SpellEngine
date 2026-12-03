package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spelleffects.SpellEffect;
import dev.spellengine.util.config.ConfigDataUtil;

@Name("splash")
public class SplashPotionEffect extends SpellEffect {

	private ConfigData<Integer> pot;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		pot = ConfigDataUtil.getInteger(config, "potion", 0);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		location.getWorld().playEffect(location, Effect.POTION_BREAK, (int) pot.get(data));
		return null;
	}
	
}
