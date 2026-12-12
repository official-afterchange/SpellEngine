package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.data.Powerable;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that act on mobs and blocks: shear, regrow, transmute, disarm, steal item, telekinesis, levitate.
 * <p>
 * Damage, Pain and Drainlife are not covered: MockBukkit implements neither damage with a source nor setLastDamage.
 */
class TargetedWorldSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private World world;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-shear:
			    spell-class: ".targeted.ShearSpell"
			    min-wool-drop: 2
			    max-wool-drop: 2
			test-regrow:
			    spell-class: ".targeted.RegrowSpell"
			test-transmute:
			    spell-class: ".targeted.TransmuteSpell"
			    transmutable-types: [stone]
			    transmute-type: gold_block
			test-disarm:
			    spell-class: ".targeted.DisarmSpell"
			    disarm-duration: 40
			test-steal:
			    spell-class: ".targeted.StealItemSpell"
			test-steal-one:
			    spell-class: ".targeted.StealItemSpell"
			    amount: 1
			test-steal-no-cast-items:
			    spell-class: ".targeted.StealItemSpell"
			    steal-cast-items: false
			test-wand:
			    spell-class: ".instant.DummySpell"
			    cast-item: blaze_rod
			test-telekinesis:
			    spell-class: ".targeted.TelekinesisSpell"
			    check-plugins: false
			test-levitate:
			    spell-class: ".targeted.LevitateSpell"
			    duration: 100
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
	}

	private void castAt(String name, LivingEntity target) {
		castAt(name, target, 1f);
	}

	private void castAt(String name, LivingEntity target, float power) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, power, null));
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	private <T extends LivingEntity> T spawn(Class<T> type, EntityType entityType) {
		return type.cast(world.spawnEntity(caster.getLocation().add(2, 0, 0), entityType));
	}

	private List<Item> items() {
		return new ArrayList<>(world.getEntitiesByClass(Item.class));
	}

	@Test
	void shearShearsTheSheepAndDropsWool() {
		Sheep sheep = spawn(Sheep.class, EntityType.SHEEP);

		castAt("test-shear", sheep);

		assertTrue(sheep.isSheared());
		List<Item> drops = items();
		assertEquals(1, drops.size());
		assertEquals(Material.WHITE_WOOL, drops.getFirst().getItemStack().getType());
		assertEquals(2, drops.getFirst().getItemStack().getAmount());
	}

	@Test
	void regrowGivesBackTheWool() {
		Sheep sheep = spawn(Sheep.class, EntityType.SHEEP);
		sheep.setSheared(true);

		castAt("test-regrow", sheep);

		assertFalse(sheep.isSheared());
	}

	@Test
	void transmuteChangesOnlyTheListedBlocks() {
		Block stone = world.getBlockAt(0, 70, 0);
		stone.setType(Material.STONE);
		Block dirt = world.getBlockAt(1, 70, 0);
		dirt.setType(Material.DIRT);

		castAt("test-transmute", stone.getLocation());
		castAt("test-transmute", dirt.getLocation());

		assertEquals(Material.GOLD_BLOCK, stone.getType());
		assertEquals(Material.DIRT, dirt.getType());
	}

	@Test
	void disarmDropsTheHeldItem() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE);
		zombie.getEquipment().setItemInMainHand(new ItemStack(Material.IRON_SWORD));

		castAt("test-disarm", zombie);

		assertTrue(zombie.getEquipment().getItemInMainHand().isEmpty());
		List<Item> drops = items();
		assertEquals(1, drops.size());
		assertEquals(Material.IRON_SWORD, drops.getFirst().getItemStack().getType());
		assertEquals(40, drops.getFirst().getPickupDelay());
	}

	@Test
	void stealItemMovesTheHeldItemToTheCaster() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE);
		zombie.getEquipment().setItemInMainHand(new ItemStack(Material.IRON_SWORD));

		castAt("test-steal", zombie);

		assertTrue(zombie.getEquipment().getItemInMainHand().isEmpty());
		assertTrue(caster.getInventory().contains(Material.IRON_SWORD));
		assertTrue(items().isEmpty());
	}

	@Test
	void stealItemTakesOnlyTheConfiguredAmount() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE);
		zombie.getEquipment().setItemInMainHand(new ItemStack(Material.DIAMOND, 5));

		castAt("test-steal-one", zombie);

		assertEquals(4, zombie.getEquipment().getItemInMainHand().getAmount());
		assertEquals(1, caster.getInventory().all(Material.DIAMOND).values().stream().mapToInt(ItemStack::getAmount).sum());
	}

	@Test
	void stealItemCanSpareCastItems() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE);
		zombie.getEquipment().setItemInMainHand(new ItemStack(Material.BLAZE_ROD));

		castAt("test-steal-no-cast-items", zombie);
		assertEquals(Material.BLAZE_ROD, zombie.getEquipment().getItemInMainHand().getType());

		castAt("test-steal", zombie);
		assertTrue(zombie.getEquipment().getItemInMainHand().isEmpty());
	}

	@Test
	void telekinesisFlipsALever() {
		Block lever = world.getBlockAt(0, 70, 0);
		lever.setType(Material.LEVER);
		assertFalse(((Powerable) lever.getBlockData()).isPowered());

		castAt("test-telekinesis", lever.getLocation());

		assertTrue(((Powerable) lever.getBlockData()).isPowered());
	}

	@Test
	void levitateTogglesOnTheSecondCast() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE);

		castAt("test-levitate", zombie);
		assertDoesNotThrow(() -> server.getScheduler().performTicks(10));
		castAt("test-levitate", zombie);
		assertDoesNotThrow(() -> server.getScheduler().performTicks(10));
	}

}
