package me.afterchange.spellengine.util.recipes.wrapper;

import org.bukkit.Bukkit;
import org.bukkit.inventory.BrewingRecipe;

import org.jetbrains.annotations.NotNull;

public class PotionRecipe extends CustomRecipe {

	@NotNull
	private final BrewingRecipe recipe;

	public PotionRecipe(@NotNull BrewingRecipe recipe) {
		super(recipe.getKey());
		this.recipe = recipe;
	}

	@Override
	public void add() {
		Bukkit.addRecipe(recipe);
	}

	@Override
	public void remove() {
		Bukkit.removeRecipe(getKey());
	}

}
