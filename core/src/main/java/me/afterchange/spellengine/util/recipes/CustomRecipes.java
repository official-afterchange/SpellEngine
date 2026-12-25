package me.afterchange.spellengine.util.recipes;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.util.recipes.wrapper.*;

/**
 * The recipes of general.yml, added to the server by a load and removed by its unload: see
 * {@link me.afterchange.spellengine.SpellEngineServices#getCustomRecipes()}.
 */
public class CustomRecipes {

	private final List<CustomRecipe> recipes = new ArrayList<>();
	private final List<NamespacedKey> autoDiscover = new ArrayList<>();

	public void load(ConfigurationSection recipesSection) {
		for (String recipeKey : recipesSection.getKeys(false)) {
			ConfigurationSection config = recipesSection.getConfigurationSection(recipeKey);
			if (config == null) {
				MagicLog.error("Recipe '" + recipeKey + "' is not a configuration section.");
				continue;
			}

			String typeName = config.getString("type", "none");
			RecipeType type = Util.enumValueSafe(RecipeType.class, typeName);
			if (type == null) {
				MagicLog.error("Recipe '%s' has an invalid 'type' defined: %s".formatted(recipeKey, typeName));
				continue;
			}

			CustomRecipe recipe = null;
			try {
				recipe = type.create(config);
			} catch (Exception e) {
				MagicLog.error("Encountered error while loading recipe '%s'.".formatted(recipeKey), e);
			}
			if (recipe == null) continue;

			recipes.add(recipe);
			if (DryRun.isRunning()) continue;
			recipe.add();

			if (!(recipe instanceof CraftingRecipe crafting) || !crafting.isAutoDiscover()) continue;
			autoDiscover.add(crafting.getKey());
		}

		if (recipes.isEmpty() || DryRun.isRunning()) return;
		Bukkit.updateRecipes();

		if (!autoDiscover.isEmpty())
			for (Player player : Bukkit.getOnlinePlayers())
				player.discoverRecipes(autoDiscover);
	}

	public void clearRecipes() {
		recipes.forEach(CustomRecipe::remove);

		if (!autoDiscover.isEmpty())
			for (Player player : Bukkit.getOnlinePlayers())
				player.undiscoverRecipes(autoDiscover);

		recipes.clear();
		autoDiscover.clear();
		Bukkit.updateRecipes();
	}

	public List<CustomRecipe> getRecipes() {
		return recipes;
	}

	public List<NamespacedKey> getAutoDiscover() {
		return autoDiscover;
	}

}
