package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.entity.EntityShootBowEvent;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.instant.MarkSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spells of the root package that cast other spells or act on the caster.
 */
class RootSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			    helper-spell: true
			test-food-cooldown:
			    spell-class: ".instant.FoodSpell"
			    food: 5
			    cooldown: 60
			    helper-spell: true
			mark:
			    spell-class: ".instant.MarkSpell"
			test-location:
			    spell-class: ".LocationSpell"
			    location: "world,10,64,20"
			    spell: mark
			test-permission:
			    spell-class: ".PermissionSpell"
			    duration: 20
			    permission-nodes: [test.node]
			test-offhand:
			    spell-class: ".OffhandCooldownSpell"
			    item: stone
			    spell: test-food-cooldown
			test-random:
			    spell-class: ".RandomSpell"
			    spells: [test-food 1, test-food-cooldown 1]
			test-multi:
			    spell-class: ".MultiSpell"
			    spells: [test-food, DELAY 10, test-food]
			test-targeted-multi:
			    spell-class: ".TargetedMultiSpell"
			    require-entity-target: true
			    spells: [test-heal]
			test-heal:
			    spell-class: ".targeted.HealSpell"
			    heal-amount: 4
			    helper-spell: true
			test-bow:
			    spell-class: ".BowSpell"
			    bow-name: "Fire Bow"
			    spell: test-food
			""");

		caster = addCaster();
		caster.setFoodLevel(0);
	}

	private void cast(String name) {
		spell(name, Spell.class).hardCast(new SpellData(caster));
	}

	@Test
	void locationCastsItsSpellAtTheLocation() {
		cast("test-location");

		Location mark = spell("mark", MarkSpell.class).getEffectiveMark(caster);
		assertNotNull(mark);
		assertEquals(10, mark.getX(), 0.001);
		assertEquals(64, mark.getY(), 0.001);
		assertEquals(20, mark.getZ(), 0.001);
	}

	@Test
	void permissionIsGivenForItsDuration() {
		caster.setOp(false);
		assertFalse(caster.hasPermission("test.node"));

		cast("test-permission");
		assertTrue(caster.hasPermission("test.node"));

		server.getScheduler().performTicks(21);
		assertFalse(caster.hasPermission("test.node"));
	}

	@Test
	void offhandCooldownShowsTheCooldownAsAStack() {
		cast("test-offhand");
		cast("test-food-cooldown");

		server.getScheduler().performTicks(20);

		ItemStack offhand = caster.getInventory().getItemInOffHand();
		assertEquals(Material.STONE, offhand.getType());
		assertTrue(offhand.getAmount() >= 58 && offhand.getAmount() <= 60, "seconds left: " + offhand.getAmount());
	}

	@Test
	void randomSkipsSpellsOnCooldown() {
		cast("test-food-cooldown");
		assertEquals(5, caster.getFoodLevel());

		for (int i = 0; i < 5; i++) cast("test-random");

		assertEquals(5 + 5 * 2, caster.getFoodLevel(), "only test-food can be chosen, every time");
	}

	@Test
	void multiCastsItsSpellsWithDelays() {
		cast("test-multi");
		assertEquals(2, caster.getFoodLevel());

		server.getScheduler().performTicks(10);
		assertEquals(4, caster.getFoodLevel());
	}

	@Test
	void targetedMultiCastsItsSpellsAtTheTarget() {
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.ZOMBIE);
		zombie.setHealth(10);

		((TargetedEntitySpell) spell("test-targeted-multi", Spell.class)).castAtEntity(new SpellData(caster, zombie, 1f, null));

		assertEquals(14, zombie.getHealth(), 0.001);
	}

	@Test
	void bowCastsItsSpellWhenTheNamedBowShoots() {
		SpellEngine.services().getSpellbook(caster).addSpell(spell("test-bow", Spell.class));
		ItemStack plainBow = new ItemStack(Material.BOW);
		ItemStack fireBow = new ItemStack(Material.BOW);
		// As a magic item names it: not italic.
		fireBow.editMeta(meta -> meta.displayName(Component.text("Fire Bow").decoration(TextDecoration.ITALIC, false)));

		EntityShootBowEvent plainShot = shoot(plainBow);
		assertEquals(0, caster.getFoodLevel(), "other bows do nothing");
		assertFalse(plainShot.isCancelled());

		EntityShootBowEvent fireShot = shoot(fireBow);
		assertEquals(2, caster.getFoodLevel());
		assertTrue(fireShot.isCancelled(), "cancel-shot is on by default");
	}

	private EntityShootBowEvent shoot(ItemStack bow) {
		Arrow arrow = caster.getWorld().spawn(caster.getEyeLocation(), Arrow.class);
		EntityShootBowEvent event = new EntityShootBowEvent(caster, bow, new ItemStack(Material.ARROW), arrow, 1f);
		event.callEvent();
		return event;
	}

}
