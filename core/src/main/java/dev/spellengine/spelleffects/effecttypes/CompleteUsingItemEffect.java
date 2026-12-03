package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.ConfigurationSection;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;
import dev.spellengine.spelleffects.SpellEffect;

@Name("completeusingitem")
public class CompleteUsingItemEffect extends SpellEffect {


	@Override
	protected void loadFromConfig(ConfigurationSection config) {

	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		if (entity instanceof LivingEntity livingEntity)
			livingEntity.completeUsingActiveItem();

		return null;
	}

}
