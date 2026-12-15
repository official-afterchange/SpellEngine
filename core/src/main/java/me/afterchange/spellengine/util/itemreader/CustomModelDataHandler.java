package me.afterchange.spellengine.util.itemreader;

import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.item.ItemUtil;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import static me.afterchange.spellengine.util.magicitems.MagicItemData.MagicItemAttribute.CUSTOM_MODEL_DATA;

public class CustomModelDataHandler {

	private static final String CONFIG_NAME = CUSTOM_MODEL_DATA.toString();

	public static void process(ConfigurationSection config, ItemMeta meta, MagicItemData data) {
		if (!config.isInt(CONFIG_NAME)) return;

		int customModelData = config.getInt(CONFIG_NAME);

		ItemUtil.setCustomModelData(meta, customModelData);
		data.setAttribute(CUSTOM_MODEL_DATA, customModelData);
	}

	public static void processItemMeta(ItemMeta meta, MagicItemData data) {
		if (data.hasAttribute(CUSTOM_MODEL_DATA)) ItemUtil.setCustomModelData(meta, (int) data.getAttribute(CUSTOM_MODEL_DATA));
	}

	public static void processMagicItemData(ItemMeta meta, MagicItemData data) {
		if (ItemUtil.hasCustomModelData(meta)) data.setAttribute(CUSTOM_MODEL_DATA, ItemUtil.getCustomModelData(meta));
	}

}
