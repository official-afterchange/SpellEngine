package me.afterchange.spellengine.util.item;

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
			if (!SpellEngine.services().getSettings().ignoreCastItemNames()) {
				if (SpellEngine.services().getSettings().ignoreCastItemNameColors())
					name = PlainTextComponentSerializer.plainText().serializeOrNull(meta.displayName());
				else
					name = LegacyComponentSerializer.legacySection().serializeOrNull(meta.displayName());
			}
			if (!SpellEngine.services().getSettings().ignoreCastItemAmount()) amount = item.getAmount();
			if (!SpellEngine.services().getSettings().ignoreCastItemDurability(type) && type.getMaxDurability() > 0) durability = DurabilityHandler.getDurability(meta);
			if (!SpellEngine.services().getSettings().ignoreCastItemCustomModelData()) customModelData = ItemUtil.getCustomModelData(meta);
			if (!SpellEngine.services().getSettings().ignoreCastItemItemModel()) itemModel = meta.getItemModel();
			if (!SpellEngine.services().getSettings().ignoreCastItemBreakability()) unbreakable = meta.isUnbreakable();
			if (!SpellEngine.services().getSettings().ignoreCastItemColor()) color = LeatherArmorHandler.getColor(meta);
			if (!SpellEngine.services().getSettings().ignoreCastItemPotionType()) potionType = PotionHandler.getPotionType(meta);
			if (!SpellEngine.services().getSettings().ignoreCastItemTitle()) title = LegacyComponentSerializer.legacySection().serializeOrNull(WrittenBookHandler.getTitle(meta));
			if (!SpellEngine.services().getSettings().ignoreCastItemAuthor()) author = LegacyComponentSerializer.legacySection().serializeOrNull(WrittenBookHandler.getAuthor(meta));
			if (!SpellEngine.services().getSettings().ignoreCastItemEnchants()) enchants = meta.getEnchants();
			if (!SpellEngine.services().getSettings().ignoreCastItemLore() && meta.hasLore()) {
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
				if (!SpellEngine.services().getSettings().ignoreCastItemNames() && data.hasAttribute(NAME)) {
					if (SpellEngine.services().getSettings().ignoreCastItemNameColors())
						name = PlainTextComponentSerializer.plainText().serialize((Component) data.getAttribute(NAME));
					else
						name = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(NAME));
				}

				if (!SpellEngine.services().getSettings().ignoreCastItemAmount() && data.hasAttribute(AMOUNT))
					amount = (int) data.getAttribute(AMOUNT);

				if (!SpellEngine.services().getSettings().ignoreCastItemDurability(type) && type.getMaxDurability() > 0 && data.hasAttribute(DURABILITY))
					durability = (int) data.getAttribute(DURABILITY);

				if (!SpellEngine.services().getSettings().ignoreCastItemCustomModelData() && data.hasAttribute(CUSTOM_MODEL_DATA))
					customModelData = (int) data.getAttribute(CUSTOM_MODEL_DATA);

				if (!SpellEngine.services().getSettings().ignoreCastItemItemModel() && data.hasAttribute(ITEM_MODEL))
					itemModel = (NamespacedKey) data.getAttribute(ITEM_MODEL);

				if (!SpellEngine.services().getSettings().ignoreCastItemBreakability() && data.hasAttribute(UNBREAKABLE))
					unbreakable = (boolean) data.getAttribute(UNBREAKABLE);

				if (!SpellEngine.services().getSettings().ignoreCastItemColor() && data.hasAttribute(COLOR))
					color = (Color) data.getAttribute(COLOR);

				if (!SpellEngine.services().getSettings().ignoreCastItemPotionType() && data.hasAttribute(POTION_TYPE))
					potionType = (PotionType) data.getAttribute(POTION_TYPE);

				if (!SpellEngine.services().getSettings().ignoreCastItemTitle() && data.hasAttribute(TITLE))
					title = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(TITLE));

				if (!SpellEngine.services().getSettings().ignoreCastItemAuthor() && data.hasAttribute(AUTHOR))
					author = LegacyComponentSerializer.legacySection().serialize((Component) data.getAttribute(AUTHOR));

				if (!SpellEngine.services().getSettings().ignoreCastItemEnchants() && data.hasAttribute(ENCHANTS))
					enchants = data.getEnchants();

				if (!SpellEngine.services().getSettings().ignoreCastItemLore() && data.hasAttribute(LORE)) {
					List<Component> itemLore = data.getLore();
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
			&& (SpellEngine.services().getSettings().ignoreCastItemDurability(type) || durability == i.durability)
			&& (SpellEngine.services().getSettings().ignoreCastItemAmount() || amount == i.amount)
			&& (SpellEngine.services().getSettings().ignoreCastItemNames() || Objects.equals(name, i.name))
			&& (SpellEngine.services().getSettings().ignoreCastItemCustomModelData() || customModelData == i.customModelData)
			&& (SpellEngine.services().getSettings().ignoreCastItemItemModel() || Objects.equals(itemModel, i.itemModel))
			&& (SpellEngine.services().getSettings().ignoreCastItemBreakability() || unbreakable == i.unbreakable)
			&& (SpellEngine.services().getSettings().ignoreCastItemColor() || Objects.equals(color, i.color))
			&& (SpellEngine.services().getSettings().ignoreCastItemPotionType() || Objects.equals(potionType, i.potionType))
			&& (SpellEngine.services().getSettings().ignoreCastItemTitle() || Objects.equals(title, i.title))
			&& (SpellEngine.services().getSettings().ignoreCastItemAuthor() || Objects.equals(author, i.author))
			&& (SpellEngine.services().getSettings().ignoreCastItemEnchants() || Objects.equals(enchants, i.enchants))
			&& (SpellEngine.services().getSettings().ignoreCastItemLore() || Objects.equals(lore, i.lore));
	}

	@Override
	public int hashCode() {
		return Objects.hash(type, name, amount, durability, customModelData, itemModel, unbreakable, color, potionType, title, author, enchants, lore);
	}

	@Override
	public String toString() {
		if (type == null) return "";

		JsonObject castItem = new JsonObject();

		if (!SpellEngine.services().getSettings().ignoreCastItemNames() && name != null)
			castItem.addProperty("name", name);

		if (!SpellEngine.services().getSettings().ignoreCastItemAmount())
			castItem.addProperty("amount", amount);

		if (!SpellEngine.services().getSettings().ignoreCastItemDurability(type) && type.getMaxDurability() > 0)
			castItem.addProperty("durability", durability);

		if (!SpellEngine.services().getSettings().ignoreCastItemCustomModelData())
			castItem.addProperty("custommodeldata", customModelData);

		if (!SpellEngine.services().getSettings().ignoreCastItemItemModel() && itemModel != null)
			castItem.addProperty("itemmodel", itemModel.asString());

		if (!SpellEngine.services().getSettings().ignoreCastItemBreakability())
			castItem.addProperty("unbreakable", unbreakable);

		if (!SpellEngine.services().getSettings().ignoreCastItemColor() && color != null)
			castItem.addProperty("color", Integer.toHexString(color.asRGB()));

		if (!SpellEngine.services().getSettings().ignoreCastItemPotionType() && potionType != null) {
			String potionDataString = potionType.getKey().getKey();
			castItem.addProperty("potiondata", potionDataString);
		}

		if (!SpellEngine.services().getSettings().ignoreCastItemTitle() && title != null)
			castItem.addProperty("title", title);

		if (!SpellEngine.services().getSettings().ignoreCastItemAuthor() && author != null)
			castItem.addProperty("author", author);

		if (!SpellEngine.services().getSettings().ignoreCastItemEnchants() && enchants != null) {
			JsonObject enchantsObject = new JsonObject();
			for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet())
				enchantsObject.addProperty(entry.getKey().getKey().getKey(), entry.getValue());

			castItem.add("enchants", enchantsObject);
		}

		if (!SpellEngine.services().getSettings().ignoreCastItemLore() && lore != null) {
			JsonArray loreArray = new JsonArray(lore.size());
			for (String line : lore) loreArray.add(line);

			castItem.add("lore", loreArray);
		}

		return type.getKey().getKey() + castItem;
	}

}
