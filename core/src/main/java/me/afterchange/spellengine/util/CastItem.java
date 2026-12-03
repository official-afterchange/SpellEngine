package me.afterchange.spellengine.util;

import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.util.itemreader.PotionHandler;
import me.afterchange.spellengine.util.itemreader.DurabilityHandler;
import me.afterchange.spellengine.util.itemreader.WrittenBookHandler;
import me.afterchange.spellengine.util.itemreader.LeatherArmorHandler;

import static me.afterchange.spellengine.util.magicitems.MagicItemData.MagicItemAttribute.*;

public class CastItem {

	private Material type = null;
	private String name = null;

	private int amount = 0;
	private int durability = -1;
	private int customModelData = 0;
	private boolean unbreakable = false;

	private NamespacedKey itemModel = null;

	private Color color = null;
	private PotionType potionType = null;
	private String title = null;
	private String author = null;

	private Map<Enchantment, Integer> enchants = null;
	private List<String> lore = null;

	public CastItem() {

	}

	public CastItem(ItemStack item) {
		if (item == null) throw new NullPointerException("itemStack");
		ItemMeta meta = item.getItemMeta();

		type = item.getType();
		if (isTypeValid()) {
			if (!SpellEngine.ignoreCastItemNames()) {
				if (SpellEngine.ignoreCastItemNameColors())
					name = PlainTextComponentSerializer.plainText().serializeOrNull(meta.displayName());
				else
					name = LegacyComponentSerializer.legacySection().serializeOrNull(meta.displayName());
			}
			if (!SpellEngine.ignoreCastItemAmount()) amount = item.getAmount();
			if (!SpellEngine.ignoreCastItemDurability(type) && type.getMaxDurability() > 0) durability = DurabilityHandler.getDurability(meta);
			if (!SpellEngine.ignoreCastItemCustomModelData()) customModelData = ItemUtil.getCustomModelData(meta);
			if (!SpellEngine.ignoreCastItemItemModel()) itemModel = meta.getItemModel();
			if (!SpellEngine.ignoreCastItemBreakability()) unbreakable = meta.isUnbreakable();
			if (!SpellEngine.ignoreCastItemColor()) color = LeatherArmorHandler.getColor(meta);
			if (!SpellEngine.ignoreCastItemPotionType()) potionType = PotionHandler.getPotionType(meta);
			if (!SpellEngine.ignoreCastItemTitle()) title = LegacyComponentSerializer.legacySection().serializeOrNull(WrittenBookHandler.getTitle(meta));
			if (!SpellEngine.ignoreCastItemAuthor()) author = LegacyComponentSerializer.legacySection().serializeOrNull(WrittenBookHandler.getAuthor(meta));
			if (!SpellEngine.ignoreCastItemEnchants()) enchants = meta.getEnchants();
			if (!SpellEngine.ignoreCastItemLore() && meta.hasLore()) {
				List<Component> itemLore = meta.lore();
				lore = itemLore.stream().map(LegacyComponentSerializer.legacySection()::serialize).collect(Collectors.toList());
			}
		}
	}

	public CastItem(String string) {
		MagicItemData data = MagicItems.getMagicItemDataFromString(string);
		if (data != null) {
			type = (Material) data.getAttribute(TYPE);
			if (isTypeValid()) {
				if (!SpellEngine.ignoreCastItemNames() && data.hasAttribute(NAME)) {
					if (SpellEngine.ignoreCastItemNameColors())
						name = PlainTextComponentSerializer.plainText().serialize((Component) data.getAttribute(NAME));
					else
						name = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(NAME));
				}

				if (!SpellEngine.ignoreCastItemAmount() && data.hasAttribute(AMOUNT))
					amount = (int) data.getAttribute(AMOUNT);

				if (!SpellEngine.ignoreCastItemDurability(type) && type.getMaxDurability() > 0 && data.hasAttribute(DURABILITY))
					durability = (int) data.getAttribute(DURABILITY);

				if (!SpellEngine.ignoreCastItemCustomModelData() && data.hasAttribute(CUSTOM_MODEL_DATA))
					customModelData = (int) data.getAttribute(CUSTOM_MODEL_DATA);

				if (!SpellEngine.ignoreCastItemItemModel() && data.hasAttribute(ITEM_MODEL))
					itemModel = (NamespacedKey) data.getAttribute(ITEM_MODEL);

				if (!SpellEngine.ignoreCastItemBreakability() && data.hasAttribute(UNBREAKABLE))
					unbreakable = (boolean) data.getAttribute(UNBREAKABLE);

				if (!SpellEngine.ignoreCastItemColor() && data.hasAttribute(COLOR))
					color = (Color) data.getAttribute(COLOR);

				if (!SpellEngine.ignoreCastItemPotionType() && data.hasAttribute(POTION_TYPE))
					potionType = (PotionType) data.getAttribute(POTION_TYPE);

				if (!SpellEngine.ignoreCastItemTitle() && data.hasAttribute(TITLE))
					title = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(TITLE));

				if (!SpellEngine.ignoreCastItemAuthor() && data.hasAttribute(AUTHOR))
					author = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(AUTHOR));

				if (!SpellEngine.ignoreCastItemEnchants() && data.hasAttribute(ENCHANTS))
					enchants = (Map<Enchantment, Integer>) data.getAttribute(ENCHANTS);

				if (!SpellEngine.ignoreCastItemLore() && data.hasAttribute(LORE)) {
					List<Component> itemLore = (List<Component>) data.getAttribute(LORE);
					lore = itemLore.stream().map(LegacyComponentSerializer.legacySection()::serialize).collect(Collectors.toList());
				}
			}
		}
	}

	public boolean isTypeValid() {
		return type != null && !type.isAir();
	}

	public Material getType() {
		return type;
	}

	@Override
	public boolean equals(Object o) {
		if (o instanceof CastItem item) return equalsCastItem(item);
		if (o instanceof ItemStack item) return equalsCastItem(new CastItem(item));
		return false;
	}

	public boolean equalsCastItem(CastItem i) {
		if (i == null) return false;

		return type == i.type
			&& (SpellEngine.ignoreCastItemDurability(type) || durability == i.durability)
			&& (SpellEngine.ignoreCastItemAmount() || amount == i.amount)
			&& (SpellEngine.ignoreCastItemNames() || Objects.equals(name, i.name))
			&& (SpellEngine.ignoreCastItemCustomModelData() || customModelData == i.customModelData)
			&& (SpellEngine.ignoreCastItemItemModel() || Objects.equals(itemModel, i.itemModel))
			&& (SpellEngine.ignoreCastItemBreakability() || unbreakable == i.unbreakable)
			&& (SpellEngine.ignoreCastItemColor() || Objects.equals(color, i.color))
			&& (SpellEngine.ignoreCastItemPotionType() || Objects.equals(potionType, i.potionType))
			&& (SpellEngine.ignoreCastItemTitle() || Objects.equals(title, i.title))
			&& (SpellEngine.ignoreCastItemAuthor() || Objects.equals(author, i.author))
			&& (SpellEngine.ignoreCastItemEnchants() || Objects.equals(enchants, i.enchants))
			&& (SpellEngine.ignoreCastItemLore() || Objects.equals(lore, i.lore));
	}

	@Override
	public int hashCode() {
		return Objects.hash(type, name, amount, durability, customModelData, itemModel, unbreakable, color, potionType, title, author, enchants, lore);
	}

	@Override
	public String toString() {
		if (type == null) return "";

		JsonObject castItem = new JsonObject();

		if (!SpellEngine.ignoreCastItemNames() && name != null)
			castItem.addProperty("name", name);

		if (!SpellEngine.ignoreCastItemAmount())
			castItem.addProperty("amount", amount);

		if (!SpellEngine.ignoreCastItemDurability(type) && type.getMaxDurability() > 0)
			castItem.addProperty("durability", durability);

		if (!SpellEngine.ignoreCastItemCustomModelData())
			castItem.addProperty("custommodeldata", customModelData);

		if (!SpellEngine.ignoreCastItemItemModel() && itemModel != null)
			castItem.addProperty("itemmodel", itemModel.asString());

		if (!SpellEngine.ignoreCastItemBreakability())
			castItem.addProperty("unbreakable", unbreakable);

		if (!SpellEngine.ignoreCastItemColor() && color != null)
			castItem.addProperty("color", Integer.toHexString(color.asRGB()));

		if (!SpellEngine.ignoreCastItemPotionType() && potionType != null) {
			String potionDataString = potionType.getKey().getKey();
			castItem.addProperty("potiondata", potionDataString);
		}

		if (!SpellEngine.ignoreCastItemTitle() && title != null)
			castItem.addProperty("title", title);

		if (!SpellEngine.ignoreCastItemAuthor() && author != null)
			castItem.addProperty("author", author);

		if (!SpellEngine.ignoreCastItemEnchants() && enchants != null) {
			JsonObject enchantsObject = new JsonObject();
			for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet())
				enchantsObject.addProperty(entry.getKey().getKey().getKey(), entry.getValue());

			castItem.add("enchants", enchantsObject);
		}

		if (!SpellEngine.ignoreCastItemLore() && lore != null) {
			JsonArray loreArray = new JsonArray(lore.size());
			for (String line : lore) loreArray.add(line);

			castItem.add("lore", loreArray);
		}

		return type.getKey().getKey() + castItem;
	}

}
