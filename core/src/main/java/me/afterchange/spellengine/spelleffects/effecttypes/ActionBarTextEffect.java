package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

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
		if (broadcast.get(data)) PlayerUtil.forEachPlayerOnline(p -> send(p, data));
		else if (entity instanceof Player p) send(p, data);
		return null;
	}

	private void send(Player player, SpellData data) {
		player.sendActionBar(ComponentUtil.getMiniMessage(message, player, data));
	}

}
