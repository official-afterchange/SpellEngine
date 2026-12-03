package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;
import dev.spellengine.spelleffects.SpellEffect;

@Name("stopusingitem")
public class StopUsingItemEffect extends SpellEffect {

	@Override
	protected void loadFromConfig(ConfigurationSection config) {

	}

	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (entity instanceof LivingEntity livingEntity)
			livingEntity.clearActiveItem();

		return null;
	}

}
