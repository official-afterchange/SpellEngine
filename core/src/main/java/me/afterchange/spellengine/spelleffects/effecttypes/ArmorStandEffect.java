package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.entity.EntityData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.entity.MobUtil;

@Name("armorstand")
public class ArmorStandEffect extends EntityEffect {

	public static final String ENTITY_TAG = "MS_ARMOR_STAND";

	private EntityData entityData;

	private ConfigData<Boolean> gravity;
	private ConfigData<Boolean> disableSlots;

	private ItemStack headItem;
	private ItemStack offhandItem;
	private ItemStack mainhandItem;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		ConfigurationSection section = config.getConfigurationSection("armorstand");
		if (section == null) return;

		entityData = new EntityData(section);

		duration = ConfigDataUtil.getInteger(section, "duration", 0);

		gravity = ConfigDataUtil.getBoolean(section, "gravity", false);
		disableSlots = ConfigDataUtil.getBoolean(section, "disable-slots", true);

		MagicItem item = MagicItems.getMagicItemFromString(section.getString("head"));
		if (item != null) headItem = item.getItemStack();

		item = MagicItems.getMagicItemFromString(section.getString("mainhand"));
		if (item != null) mainhandItem = item.getItemStack();

		item = MagicItems.getMagicItemFromString(section.getString("offhand"));
		if (item != null) offhandItem = item.getItemStack();
	}

	@Override
	protected Entity playEntityEffectLocation(Location location, SpellData data) {
		return entityData.spawn(location, data, ArmorStand.class, stand -> {
			stand.setSilent(true);

			stand.setGravity(gravity.get(data));
			if (disableSlots.get(data)) stand.setDisabledSlots(EquipmentSlot.values());

			stand.setItem(EquipmentSlot.HEAD, headItem);
			stand.setItem(EquipmentSlot.HAND, mainhandItem);
			stand.setItem(EquipmentSlot.OFF_HAND, offhandItem);
		}, stand -> {
			postSpawn(stand);
			MobUtil.forEachPassenger(stand, this::postSpawn);
		});
	}

	private void postSpawn(Entity entity) {
		entity.setPersistent(false);
		entity.addScoreboardTag(ENTITY_TAG);
	}

}
