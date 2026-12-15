package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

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
