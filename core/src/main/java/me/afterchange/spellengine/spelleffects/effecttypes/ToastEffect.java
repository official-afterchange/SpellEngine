package me.afterchange.spellengine.spelleffects.effecttypes;

import net.kyori.adventure.text.Component;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.magicitems.MagicItems;

import io.papermc.paper.advancement.AdvancementDisplay.Frame;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.util.text.ComponentUtil;

@Name("toast")
public class ToastEffect extends SpellEffect {

	private String text;
	private ItemStack icon;
	private ConfigData<Frame> frame;
	private ConfigData<Boolean> broadcast;
	private ConfigData<Boolean> useViewerAsTarget;
	private ConfigData<Boolean> useViewerAsDefault;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		text = config.getString("text", "");
		frame = ConfigDataUtil.getEnum(config, "frame", Frame.class, Frame.TASK);

		String magicItemString = config.getString("icon", "paper");
		MagicItem magicItem = MagicItems.getMagicItemFromString(magicItemString);
		if (magicItem != null) {
			ItemStack item = magicItem.getItemStack();
			icon = item.isEmpty() ? null : item;
		}
		if (icon == null) SpellEngine.error("Invalid toast effect icon specified: '" + magicItemString + "'");

		broadcast = ConfigDataUtil.getBoolean(config, "broadcast", false);
		useViewerAsTarget = ConfigDataUtil.getBoolean(config, "use-viewer-as-target", false);
		useViewerAsDefault = ConfigDataUtil.getBoolean(config, "use-viewer-as-default", true);
	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (icon == null) return null;

		if (broadcast.get(data)) PlayerUtil.forEachPlayerOnline(player -> send(player, data));
		else if (entity instanceof Player player) send(player, data);

		return null;
	}

	private void send(Player player, SpellData data) {
		if (useViewerAsTarget.get(data)) data = data.target(player);
		if (useViewerAsDefault.get(data)) data = data.recipient(player);

		Component textComponent = ComponentUtil.getMiniMessage(text, data.recipient(), data);
		SpellEngine.getVolatileCodeHandler().sendToastEffect(player, icon, frame.get(data), textComponent);
	}

}
