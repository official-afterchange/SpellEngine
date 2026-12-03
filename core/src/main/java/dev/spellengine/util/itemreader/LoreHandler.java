package dev.spellengine.util.itemreader;

import java.util.List;
import java.util.ArrayList;

import net.kyori.adventure.text.Component;

import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Util;
import dev.spellengine.util.magicitems.MagicItemData;
import static dev.spellengine.util.magicitems.MagicItemData.MagicItemAttribute.LORE;

public class LoreHandler {

	private static final String CONFIG_NAME = LORE.toString();

	public static void process(ConfigurationSection config, ItemMeta meta, MagicItemData data) {
		if (!config.contains(CONFIG_NAME)) return;

		List<Component> lore = new ArrayList<>();
		if (config.isList(CONFIG_NAME)) {
			for (String line : config.getStringList(CONFIG_NAME))
				lore.add(Util.getItemMiniMessage(line));
		} else if (config.isString(CONFIG_NAME)) {
			lore.add(Util.getItemMiniMessage(config.getString(CONFIG_NAME)));
		}
		if (lore.isEmpty()) return;

		meta.lore(lore);
		data.setAttribute(LORE, meta.lore());
	}

	public static void processItemMeta(ItemMeta meta, MagicItemData data) {
		if (!data.hasAttribute(LORE)) return;
		meta.lore((List<Component>) data.getAttribute(LORE));
	}
	
}
