package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

@Name("broadcast")
public class BroadcastEffect extends SpellEffect {

	private String message;

	private ConfigData<Double> range;

	private ConfigData<Boolean> targeted;

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		message = config.getString("message", "");
		range = ConfigDataUtil.getDouble(config, "range", 0);
		targeted = ConfigDataUtil.getBoolean(config, "targeted", false);
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		broadcast(location, message, data);
		return null;
	}

	@Override
	public Runnable playEffectEntity(Entity entity, SpellData data) {
		if (targeted.get(data)) {
			if (entity instanceof Player player) MessageUtil.sendMessage(message, player, data);
			return null;
		}

		String msg = message;
		if (entity instanceof Player player) {
			String displayName = ComponentUtil.getStringFromComponent(player.displayName());
			msg = msg.replaceAll("%a(?!rg:)|%t(?!argetvar:)", displayName)
				.replace("%n", entity.getName());
		}
		broadcast(entity == null ? null : entity.getLocation(), msg, data);

		return null;
	}

	private void broadcast(Location location, String message, SpellData data) {
		double range = this.range.get(data);
		if (range <= 0) {
			PlayerUtil.forEachPlayerOnline(player -> MessageUtil.sendMessage(message, player, data));
			return;
		}

		if (location == null) return;

		double rangeSq = range * range;
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (!player.getWorld().equals(location.getWorld())) continue;
			if (player.getLocation().distanceSquared(location) > rangeSq) continue;

			MessageUtil.sendMessage(message, player, data);
		}
	}

}
