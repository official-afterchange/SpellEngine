package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

@Name("potion")
public class PotionEffect extends SpellEffect {

	private ConfigData<String> color;

	private ConfigData<Integer> duration;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		color = ConfigDataUtil.getString(config, "color", null);
		duration = ConfigDataUtil.getInteger(config, "duration", 30);
	}

	@Override
	public Runnable playEffectEntity(Entity entity, SpellData data) {
		if (!(entity instanceof LivingEntity le)) return null;

		String color = this.color.get(data);
		if (color == null) return null;

		int c;
		try {
			c = Integer.parseInt(color, 16);
		} catch (NumberFormatException e) {
			DebugHandler.debugNumberFormat(e);
			return null;
		}

		SpellEngine.getVolatileCodeHandler().addPotionGraphicalEffect(le, c, duration.get(data));
		return null;
	}

}
