package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

@Name("blockbreak")
public class BlockBreakEffect extends SpellEffect {

	private static int sourceId = 0;

	private ConfigData<Integer> range;
	private ConfigData<Integer> stage;
	@Override
	public void loadFromConfig(ConfigurationSection config) {
		range = ConfigDataUtil.getInteger(config, "range", 32);
		stage = ConfigDataUtil.getInteger(config, "stage", 0);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		int stage = this.stage.get(data);
		float progress = (stage >= 0 && stage <= 9) ? Math.min((stage + 1) / 10f, 1) : 0f;

		double range = Math.min(this.range.get(data), SpellEngine.getSettings().getGlobalRadius());
		for (Player player : location.getNearbyPlayers(range))
			player.sendBlockDamage(location, progress, --sourceId);

		return null;
	}

}
