package me.afterchange.spellengine.util.recipes;

import java.util.Collection;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.BrewingRecipe;
import org.bukkit.potion.PotionType;
import org.bukkit.potion.PotionBrewer;
import org.bukkit.potion.PotionEffect;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.ServerMock;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

class CustomRecipesTest extends SpellEngineTestBase {

	/**
	 * Potion recipes go through PotionBrewer (Paper 26.2 has no BrewingRecipe), which MockBukkit does not implement.
	 * Its default methods turn potion mixes into brewing recipes, as on Paper 26.3.
	 */
	@Override
	protected ServerMock createServer() {
		PotionBrewer brewer = new PotionBrewer() {
			@Override
			public void resetPotionMixes() {
				throw new UnsupportedOperationException();
			}

			@Override
			public Collection<PotionEffect> getEffects(PotionType type, boolean upgraded, boolean extended) {
				throw new UnsupportedOperationException();
			}
		};

		return new ServerMock() {
			@Override
			public PotionBrewer getPotionBrewer() {
				return brewer;
			}
		};
	}

	private final CustomRecipes recipes = new CustomRecipes();

	@AfterEach
	void clear() {
		recipes.clearRecipes();
	}

	@Test
	void potionRecipeIsRegisteredAsABrewingRecipe() throws InvalidConfigurationException {
		load("""
			test-potion:
			    type: potion
			    result: gold_ingot
			    input: iron_ingot
			    ingredient: redstone
			""");

		Recipe recipe = Bukkit.getRecipe(key("test-potion"));
		BrewingRecipe brewing = assertInstanceOf(BrewingRecipe.class, recipe);
		assertEquals(Material.GOLD_INGOT, brewing.getResult().getType());
		assertTrue(brewing.getInput().test(new ItemStack(Material.IRON_INGOT)));
		assertTrue(brewing.getIngredient().test(new ItemStack(Material.REDSTONE)));

		recipes.clearRecipes();
		assertNull(Bukkit.getRecipe(key("test-potion")));
	}

	@Test
	void shapedRecipeIsRegistered() throws InvalidConfigurationException {
		load("""
			test-shaped:
			    type: shaped
			    result: diamond
			    quantity: 2
			    shape: ["xx", "xx"]
			    ingredients:
			        x: coal
			""");

		ShapedRecipe shaped = assertInstanceOf(ShapedRecipe.class, Bukkit.getRecipe(key("test-shaped")));
		assertEquals(Material.DIAMOND, shaped.getResult().getType());
		assertEquals(2, shaped.getResult().getAmount());
	}

	@Test
	void invalidRecipesAreSkipped() throws InvalidConfigurationException {
		load("""
			test-no-type:
			    result: diamond
			test-bad-result:
			    type: potion
			    result: not_an_item
			    input: iron_ingot
			    ingredient: redstone
			""");

		assertTrue(recipes.getRecipes().isEmpty());
	}

	private void load(String yaml) throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);
		recipes.load(config);
	}

	private static NamespacedKey key(String name) {
		return new NamespacedKey(SpellEngine.getInstance(), name);
	}

}
