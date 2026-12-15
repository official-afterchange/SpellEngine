package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;

@Name("startusingitem")
public class StartUsingItemEffect extends SpellEffect {

	private ConfigData<HandType> hand;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		hand = ConfigDataUtil.getEnum(config, "hand", HandType.class, HandType.MAINHAND);
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (entity instanceof LivingEntity livingEntity)
			livingEntity.startUsingItem(hand.get(data).slot);

		return null;
	}

	private enum HandType {

		MAINHAND(EquipmentSlot.HAND),
		OFFHAND(EquipmentSlot.OFF_HAND);

		private final EquipmentSlot slot;

		HandType(EquipmentSlot slot) {
			this.slot = slot;
		}
	}

}
