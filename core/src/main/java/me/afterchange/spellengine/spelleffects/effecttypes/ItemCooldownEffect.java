package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

@Name("itemcooldown")
public class ItemCooldownEffect extends SpellEffect {

	private ConfigData<Material> item;
	private ConfigData<Integer> duration;
	private ConfigData<NamespacedKey> key;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		key = ConfigDataUtil.getNamespacedKey(config, "key", null);
		item = ConfigDataUtil.getMaterial(config, "item", Material.STONE);
		duration = ConfigDataUtil.getInteger(config, "duration", TimeUtil.TICKS_PER_SECOND);
	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (!(entity instanceof Player player)) return null;

		int duration = this.duration.get(data);

		NamespacedKey key = this.key.get(data);
		if (key == null) player.setCooldown(item.get(data), duration);
		else player.setCooldown(key, duration);

		return null;
	}

}
