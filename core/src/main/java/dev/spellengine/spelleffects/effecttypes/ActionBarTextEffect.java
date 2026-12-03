package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.util.Util;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spelleffects.SpellEffect;
import dev.spellengine.util.config.ConfigDataUtil;

@Name("actionbartext")
public class ActionBarTextEffect extends SpellEffect {

	private String message;

	private ConfigData<Boolean> broadcast;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		message = config.getString("message", "");
		broadcast = ConfigDataUtil.getBoolean(config, "broadcast", false);
	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (broadcast.get(data)) Util.forEachPlayerOnline(p -> send(p, data));
		else if (entity instanceof Player p) send(p, data);
		return null;
	}

	private void send(Player player, SpellData data) {
		player.sendActionBar(Util.getMiniMessage(message, player, data));
	}

}
