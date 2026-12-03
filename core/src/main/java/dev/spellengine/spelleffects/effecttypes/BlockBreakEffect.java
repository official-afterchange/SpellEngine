package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.SpellEngine;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spelleffects.SpellEffect;
import dev.spellengine.util.config.ConfigDataUtil;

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

		double range = Math.min(this.range.get(data), SpellEngine.getGlobalRadius());
		for (Player player : location.getNearbyPlayers(range))
			player.sendBlockDamage(location, progress, --sourceId);

		return null;
	}

}
