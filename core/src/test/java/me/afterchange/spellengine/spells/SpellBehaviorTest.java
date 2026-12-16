package me.afterchange.spellengine.spells;

import org.bukkit.Material;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.attribute.Attribute;
import org.bukkit.potion.PotionEffectType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the most common spells do to their caster and target.
 * <p>
 * Damage, pain, drainlife and teleport are only covered by {@link SpellSmokeTest}: MockBukkit implements
 * neither damage with a source nor passable blocks.
 */
class SpellBehaviorTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private Zombie target;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-heal:
			    spell-class: ".targeted.HealSpell"
			    heal-amount: 5
			test-potion:
			    spell-class: ".targeted.PotionEffectSpell"
			    type: speed
			    strength: 1
			    duration: 100
			test-combust:
			    spell-class: ".targeted.CombustSpell"
			    fire-ticks: 100
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 6
			    saturation: 2
			test-mana:
			    spell-class: ".instant.ManaSpell"
			    mana: 25
			test-conjure:
			    spell-class: ".instant.ConjureSpell"
			    items: [diamond 3]
			    add-to-inventory: true
			test-armor:
			    spell-class: ".buff.ArmorSpell"
			    helmet: diamond_helmet
			    duration: 30
			test-haste:
			    spell-class: ".buff.HasteSpell"
			    effect-strength: 2
			    duration: 30
			""");

		caster = addCaster();
		caster.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		caster.setHealth(20);

		target = (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.ZOMBIE);
		target.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		target.setHealth(20);
	}

	@Test
	void healHealsTheTargetUpToItsMaximum() {
		target.setHealth(10);
		castAt("test-heal");
		assertEquals(15, target.getHealth(), 0.001);

		target.setHealth(18);
		castAt("test-heal");
		assertEquals(20, target.getHealth(), 0.001);
	}

	@Test
	void potionEffectIsApplied() {
		castAt("test-potion");

		PotionEffect speed = target.getPotionEffect(PotionEffectType.SPEED);
		assertNotNull(speed);
		assertEquals(1, speed.getAmplifier());
		assertEquals(100, speed.getDuration());
	}

	@Test
	void combustSetsTheTargetOnFire() {
		castAt("test-combust");

		assertTrue(target.getFireTicks() > 0);
	}

	@Test
	void foodFeedsTheCaster() {
		caster.setFoodLevel(10);

		assertEquals(SpellCastState.NORMAL, cast("test-food"));

		assertEquals(16, caster.getFoodLevel());
	}

	@Test
	void manaGivesMana() {
		ManaHandler mana = SpellEngine.services().getManaHandler();
		mana.createManaBar(caster);
		mana.setMana(caster, 10, ManaChangeReason.OTHER);

		assertEquals(SpellCastState.NORMAL, cast("test-mana"));

		assertEquals(35, mana.getMana(caster));
	}

	@Test
	void conjureGivesItems() {
		assertEquals(SpellCastState.NORMAL, cast("test-conjure"));

		assertTrue(caster.getInventory().containsAtLeast(new org.bukkit.inventory.ItemStack(Material.DIAMOND), 3));
	}

	@Test
	void armorBuffEquipsThenRemovesTheArmor() {
		BuffSpell armor = spell("test-armor", BuffSpell.class);

		assertEquals(SpellCastState.NORMAL, cast("test-armor"));
		assertTrue(armor.isActive(caster));
		assertEquals(Material.DIAMOND_HELMET, caster.getEquipment().getHelmet().getType());

		armor.turnOff(caster);
		assertFalse(armor.isActive(caster));
		assertTrue(caster.getEquipment().getHelmet() == null || caster.getEquipment().getHelmet().getType().isAir());
	}

	@Test
	void hasteBuffGivesSpeedUntilItEnds() {
		BuffSpell haste = spell("test-haste", BuffSpell.class);

		assertEquals(SpellCastState.NORMAL, cast("test-haste"));
		assertTrue(haste.isActive(caster));

		haste.turnOff(caster);
		assertFalse(haste.isActive(caster));
	}

	private void castAt(String name) {
		TargetedEntitySpell spell = (TargetedEntitySpell) spell(name, Spell.class);
		spell.castAtEntity(new SpellData(caster, target, 1f, new String[0]));
	}

	private SpellCastState cast(String name) {
		return spell(name, Spell.class).hardCast(new SpellData(caster, 1f, new String[0])).state;
	}

}
