package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.instant.MarkSpell;
import me.afterchange.spellengine.util.managers.VariableManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that store data, parse variables, move a location or tie entities together.
 */
class TargetedDataSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private VariableManager variables;

	@BeforeEach
	void setUp() {
		loadSpells("""
			variables:
			    loc_world:
			        type: playerstring
			    loc_x:
			        type: player
			    loc_y:
			        type: player
			    score:
			        type: playerstring
			    text:
			        type: playerstring
			    result:
			        type: playerstring
			    first:
			        type: player
			    second:
			        type: player
			    diff:
			        type: player
			test-save-location:
			    spell-class: ".targeted.SaveLocationSpell"
			    variable-world: loc_world
			    variable-x: loc_x
			    variable-y: loc_y
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			test-offset:
			    spell-class: ".targeted.OffsetLocationSpell"
			    absolute-offset: "0,5,0"
			    spell: mark
			test-score:
			    spell-class: ".targeted.ScoreboardDataSpell"
			    variable-name: score
			    objective-name: kills
			test-parse:
			    spell-class: ".targeted.ParseSpell"
			    operation: normal
			    variable-to-parse: text
			    expected-value: "yes"
			    parse-to-variable: result
			    parse-to: "accepted"
			test-parse-difference:
			    spell-class: ".targeted.ParseSpell"
			    operation: difference
			    first-variable: first
			    second-variable: second
			    parse-to-variable: diff
			test-parse-regex:
			    spell-class: ".targeted.ParseSpell"
			    operation: regex
			    variable-to-parse: text
			    expected-value: "[0-9]+"
			    parse-to-variable: result
			test-discover:
			    spell-class: ".targeted.DiscoverRecipeSpell"
			    recipe: "minecraft:test_recipe"
			test-mount:
			    spell-class: ".targeted.MountSpell"
			test-mount-reverse:
			    spell-class: ".targeted.MountSpell"
			    reverse: true
			    duration: 10
			test-magic-bond:
			    spell-class: ".targeted.MagicBondSpell"
			    duration: 20
			""");

		caster = addCaster();
		variables = SpellEngine.services().getVariableManager();
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	@Test
	void saveLocationStoresTheLocationInVariables() {
		Location location = new Location(caster.getWorld(), 12, 70, -3);

		castAt("test-save-location", location);

		assertEquals(caster.getWorld().getName(), variables.getStringValue("loc_world", caster));
		assertEquals(12, variables.getValue("loc_x", caster), 0.001);
		assertEquals(70, variables.getValue("loc_y", caster), 0.001);
	}

	@Test
	void offsetLocationCastsItsSpellAtTheOffsetLocation() {
		castAt("test-offset", new Location(caster.getWorld(), 1, 64, 1));

		Location mark = spell("mark", MarkSpell.class).getEffectiveMark(caster);
		assertNotNull(mark);
		assertEquals(69, mark.getY(), 0.001);
	}

	@Test
	void scoreboardDataCopiesTheTargetsScore() {
		Objective kills = Bukkit.getScoreboardManager().getMainScoreboard().registerNewObjective("kills", Criteria.DUMMY, net.kyori.adventure.text.Component.text("Kills"));
		PlayerMock target = server.addPlayer();
		kills.getScoreFor(target).setScore(7);

		castAt("test-score", target);

		assertEquals("7", variables.getStringValue("score", caster));
	}

	@Test
	void parseTranslatesAnExpectedValue() {
		variables.set("text", caster.getName(), "no");
		castAt("test-parse", caster);
		assertNotEquals("accepted", variables.getStringValue("result", caster));

		variables.set("text", caster.getName(), "YES");
		castAt("test-parse", caster);
		assertEquals("accepted", variables.getStringValue("result", caster));
	}

	@Test
	void parseComputesADifference() {
		variables.set("first", caster.getName(), 3);
		variables.set("second", caster.getName(), 10);

		castAt("test-parse-difference", caster);

		assertEquals(7, variables.getValue("diff", caster), 0.001);
	}

	@Test
	void parseExtractsWithARegex() {
		variables.set("text", caster.getName(), "level 42 reached");

		castAt("test-parse-regex", caster);

		assertEquals("42", variables.getStringValue("result", caster));
	}

	@Test
	void discoverRecipeDiscoversForTheTarget() {
		PlayerMock target = server.addPlayer();
		NamespacedKey recipe = NamespacedKey.minecraft("test_recipe");
		Bukkit.addRecipe(new org.bukkit.inventory.ShapelessRecipe(recipe, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND))
			.addIngredient(org.bukkit.Material.STONE));

		castAt("test-discover", target);

		assertTrue(target.hasDiscoveredRecipe(recipe));
		assertFalse(caster.hasDiscoveredRecipe(recipe), "not the caster");
	}

	@Test
	void mountPutsTheCasterOnTheTarget() {
		Pig pig = (Pig) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.PIG);

		castAt("test-mount", pig);

		assertEquals(pig, caster.getVehicle());
	}

	@Test
	void reverseMountCarriesTheTargetForItsDuration() {
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.ZOMBIE);

		castAt("test-mount-reverse", zombie);
		assertEquals(caster, zombie.getVehicle());

		server.getScheduler().performTicks(10);
		assertNull(zombie.getVehicle());
	}

	@Test
	void magicBondLastsItsDuration() {
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.ZOMBIE);

		castAt("test-magic-bond", zombie);

		assertDoesNotThrow(() -> server.getScheduler().performTicks(21));
	}

}
