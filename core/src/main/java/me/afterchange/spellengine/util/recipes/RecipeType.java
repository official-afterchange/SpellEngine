package me.afterchange.spellengine.util.recipes;

import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.recipes.types.*;
import me.afterchange.spellengine.util.recipes.wrapper.CustomRecipe;

public enum RecipeType {

	FURNACE(new CookingRecipeFactory.Furnace()),
	SMOKING(new CookingRecipeFactory.Smoking()),
	CAMPFIRE(new CookingRecipeFactory.Campfire()),
	BLASTING(new CookingRecipeFactory.Blasting()),
	STONECUTTING(new StonecuttingRecipeFactory()),
	SMITHING(new SmithingRecipeFactory()),
	SHAPELESS(new ShapelessRecipeFactory()),
	SHAPED(new ShapedRecipeFactory()),
	POTION(new PotionRecipeFactory()),

	;

	private final RecipeFactory<? extends CustomRecipe> factory;

	RecipeType(RecipeFactory<? extends CustomRecipe> factory) {
		this.factory = factory;
	}

	public CustomRecipe create(ConfigurationSection config) {
		return factory.create(config);
	}

}
