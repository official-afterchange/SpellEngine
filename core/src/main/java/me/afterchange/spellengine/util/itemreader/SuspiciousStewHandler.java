package me.afterchange.spellengine.util.itemreader;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.potion.PotionEffect;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.configuration.ConfigurationSection;

import io.papermc.paper.potion.SuspiciousEffectEntry;

import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import static me.afterchange.spellengine.util.magicitems.MagicItemData.MagicItemAttribute.POTION_EFFECTS;

public class SuspiciousStewHandler {

	private static final String CONFIG_NAME = POTION_EFFECTS.toString();

	public static void process(ConfigurationSection config, ItemMeta meta, MagicItemData data) {
		if (!(meta instanceof SuspiciousStewMeta stewMeta)) return;
		if (!config.isList(CONFIG_NAME)) return;

		stewMeta.clearCustomEffects();

		List<String> effects = config.getStringList(CONFIG_NAME);
		List<PotionEffect> potionEffects = new ArrayList<>();
		for (String str : effects) {
			PotionEffect potionEffect = Util.buildSuspiciousStewPotionEffect(str);
			if (potionEffect == null) continue;

			stewMeta.addCustomEffect(toEntry(potionEffect), true);
			potionEffects.add(potionEffect);
		}
		if (!potionEffects.isEmpty()) data.setAttribute(POTION_EFFECTS, potionEffects);
	}

	public static void processItemMeta(ItemMeta meta, MagicItemData data) {
		if (!(meta instanceof SuspiciousStewMeta stewMeta)) return;
		if (!data.hasAttribute(POTION_EFFECTS)) return;
		stewMeta.clearCustomEffects();
		((List<PotionEffect>) data.getAttribute(POTION_EFFECTS)).forEach(potionEffect -> stewMeta.addCustomEffect(toEntry(potionEffect), true));
	}

	private static SuspiciousEffectEntry toEntry(PotionEffect effect) {
		return SuspiciousEffectEntry.create(effect.getType(), effect.getDuration());
	}

	public static void processMagicItemData(ItemMeta meta, MagicItemData data) {
		if (!(meta instanceof SuspiciousStewMeta stewMeta)) return;
		if (!stewMeta.hasCustomEffects()) return;
		List<PotionEffect> effects = stewMeta.getCustomEffects();
		if (!effects.isEmpty()) data.setAttribute(POTION_EFFECTS, effects);
	}

}
