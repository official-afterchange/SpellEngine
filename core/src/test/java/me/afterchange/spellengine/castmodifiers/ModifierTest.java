package me.afterchange.spellengine.castmodifiers;

import java.util.List;

import org.bukkit.GameMode;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Zombie;
import org.bukkit.attribute.Attribute;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.ModifierResult;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Parsing modifier strings, and checking a sample of conditions on a player.
 */
class ModifierTest extends SpellEngineTestBase {

	private PlayerMock player;

	@BeforeEach
	void setUp() {
		player = server.addPlayer("Merlin");
	}

	// Parsing

	@ParameterizedTest
	@ValueSource(strings = {
		"sneaking required",
		"sneaking require",
		"!sneaking denied",
		"on_ground required",
		"health >5 required",
		"health <50% power 2",
		"chance 50 cooldown 3",
		"gamemode creative required",
		"sneaking required $$ You must sneak!"
	})
	void validModifiersAreInitialized(String text) {
		assertTrue(modifier(text).isInitialized(), text);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"",
		"sneaking",
		"nosuchcondition required",
		"sneaking nosuchaction",
		"health required",
		"health 5 required",
		"health >abc required",
		"sneaking power",
		"sneaking power (("
	})
	void invalidModifiersAreNotInitialized(String text) {
		assertFalse(modifier(text).isInitialized(), text);
	}

	@Test
	void failureMessageFollowsTheDoubleDollar() {
		assertEquals("You must sneak!", modifier("sneaking required $$ You must sneak!").getStrModifierFailed());
		assertNull(modifier("sneaking required").getStrModifierFailed());
	}

	@Test
	void modifierSetSkipsInvalidModifiers() {
		ModifierSet set = new ModifierSet(List.of("sneaking required", "nosuchcondition required"));

		player.setSneaking(true);
		assertTrue(set.check(player));
		player.setSneaking(false);
		assertFalse(set.check(player));
	}

	// Checks

	@Test
	void negationInvertsTheCondition() {
		Modifier sneaking = modifier("sneaking required");
		Modifier notSneaking = modifier("!sneaking required");

		player.setSneaking(true);
		assertTrue(sneaking.check(player));
		assertFalse(notSneaking.check(player));

		player.setSneaking(false);
		assertFalse(sneaking.check(player));
		assertTrue(notSneaking.check(player));
	}

	@Test
	void healthComparesWithEachOperator() {
		player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		player.setHealth(10);

		assertTrue(modifier("health >5 required").check(player));
		assertFalse(modifier("health >10 required").check(player));
		assertTrue(modifier("health <11 required").check(player));
		assertTrue(modifier("health =10 required").check(player));
		assertTrue(modifier("health =50% required").check(player));
		assertFalse(modifier("health >50% required").check(player));
	}

	@Test
	void foodLevel() {
		player.setFoodLevel(6);

		assertTrue(modifier("food <10 required").check(player));
		assertFalse(modifier("food >10 required").check(player));
	}

	@Test
	void experienceLevel() {
		player.setLevel(5);

		assertTrue(modifier("level >4 required").check(player));
		assertFalse(modifier("level <5 required").check(player));
	}

	@Test
	void gameMode() {
		player.setGameMode(GameMode.CREATIVE);

		assertTrue(modifier("gamemode creative required").check(player));
		assertFalse(modifier("gamemode survival required").check(player));
	}

	@Test
	void flying() {
		player.setAllowFlight(true);
		player.setFlying(true);
		assertTrue(modifier("flying required").check(player));

		player.setFlying(false);
		assertFalse(modifier("flying required").check(player));
	}

	@Test
	void permission() {
		assertFalse(modifier("permission test.magic required").check(player));

		player.addAttachment(plugin, "test.magic", true);
		assertTrue(modifier("permission test.magic required").check(player));
	}

	@Test
	void chanceAtTheBounds() {
		for (int i = 0; i < 20; i++) {
			assertTrue(modifier("chance 100 required").check(player));
			assertFalse(modifier("chance 0 required").check(player));
		}
	}

	@Test
	void name() {
		assertTrue(modifier("name Merlin required").check(player));
		assertFalse(modifier("name Morgana required").check(player));
	}

	@Test
	void world() {
		String world = player.getWorld().getName();

		assertTrue(modifier("world " + world + " required").check(player));
		assertFalse(modifier("world not_" + world + " required").check(player));
	}

	@Test
	void entityTypeOfTheTarget() {
		Zombie zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
		Modifier targetIsZombie = modifier("entitytype zombie required");

		assertTrue(targetIsZombie.check(player, zombie));
		assertFalse(targetIsZombie.check(zombie, player));
	}

	// Actions

	@Test
	void powerMultipliesOnlyWhenTheConditionPasses() {
		Modifier power = modifier("sneaking power 2.5");
		SpellData data = new SpellData(player, 2f, null);

		player.setSneaking(true);
		ModifierResult passed = power.apply(player, data);
		assertTrue(passed.check());
		assertEquals(5f, passed.data().power(), 0.0001);

		player.setSneaking(false);
		ModifierResult failed = power.apply(player, data);
		assertTrue(failed.check(), "a power modifier never stops the cast");
		assertEquals(2f, failed.data().power(), 0.0001);
	}

	@Test
	void requiredModifierRefusesTheCast() {
		loadSpells("""
			test-sneak-only:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    modifiers:
			        - sneaking required
			""");
		PlayerMock caster = addCaster();
		Spell spell = spell("test-sneak-only", Spell.class);

		caster.setSneaking(false);
		assertNotEquals(SpellCastState.NORMAL, spell.hardCast(new SpellData(caster)).state);

		caster.setSneaking(true);
		assertEquals(SpellCastState.NORMAL, spell.hardCast(new SpellData(caster)).state);
	}

	private static Modifier modifier(String text) {
		Modifier modifier = new Modifier();
		modifier.process(text);
		return modifier;
	}

}
