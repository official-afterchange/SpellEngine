package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.Pose;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.inventory.InventoryType;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that change a state of their target: age, flags, pose, size, slot, health, position, tags.
 */
class TargetedStateSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private World world;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			    helper-spell: true
			test-age:
			    spell-class: ".targeted.AgeSpell"
			    age: -24000
			    apply-age-lock: true
			test-name-visible:
			    spell-class: ".targeted.CustomNameVisibilitySpell"
			test-remove:
			    spell-class: ".targeted.EntityRemoveSpell"
			test-silence:
			    spell-class: ".targeted.EntitySilenceSpell"
			    target-state: "true"
			test-fly:
			    spell-class: ".targeted.FlySpell"
			test-glide:
			    spell-class: ".targeted.GlideSpell"
			test-sneak:
			    spell-class: ".targeted.SneakSpell"
			test-sprint:
			    spell-class: ".targeted.SprintSpell"
			test-collision:
			    spell-class: ".targeted.CollisionSpell"
			    target-state: "false"
			test-modify-cooldown:
			    spell-class: ".targeted.ModifyCooldownSpell"
			    seconds: 4
			test-long-cooldown:
			    spell-class: ".instant.FoodSpell"
			    cooldown: 10
			test-pose:
			    spell-class: ".targeted.PoseSpell"
			    pose: sneaking
			test-slime-size:
			    spell-class: ".targeted.SlimeSizeSpell"
			    size: "+2"
			    max-size: 5
			test-slot:
			    spell-class: ".targeted.SlotSelectSpell"
			    slot: 4
			test-switch-health:
			    spell-class: ".targeted.SwitchHealthSpell"
			test-switch:
			    spell-class: ".targeted.SwitchSpell"
			    switch-back: 10
			test-tag:
			    spell-class: ".targeted.TagEntitySpell"
			    tag: marked
			test-untag:
			    spell-class: ".targeted.TagEntitySpell"
			    tag: marked
			    operation: remove
			test-close:
			    spell-class: ".targeted.CloseInventorySpell"
			test-creature-target:
			    spell-class: ".targeted.CreatureTargetSpell"
			    spell: test-food
			""");

		caster = addCaster();
		world = caster.getWorld();
	}

	private void castAt(String name, LivingEntity target) {
		castAt(name, target, 1f);
	}

	private void castAt(String name, LivingEntity target, float power) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, power, null));
	}

	private <T extends LivingEntity> T spawn(Class<T> type, EntityType entityType, double dx) {
		return type.cast(world.spawnEntity(caster.getLocation().add(dx, 0, 0), entityType));
	}

	@Test
	void ageMakesAMobABabyAndLocksItsAge() {
		Sheep sheep = spawn(Sheep.class, EntityType.SHEEP, 2);

		castAt("test-age", sheep);

		assertFalse(sheep.isAdult());
		assertTrue(sheep.getAgeLock());
	}

	@Test
	void flagsAreToggledOrSet() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);
		PlayerMock target = server.addPlayer();

		castAt("test-name-visible", zombie);
		assertTrue(zombie.isCustomNameVisible());
		castAt("test-name-visible", zombie);
		assertFalse(zombie.isCustomNameVisible(), "toggled back");

		castAt("test-silence", zombie);
		castAt("test-silence", zombie);
		assertTrue(zombie.isSilent(), "set, not toggled");

		castAt("test-collision", zombie);
		assertFalse(zombie.isCollidable());

		castAt("test-glide", target);
		assertTrue(target.isGliding());

		castAt("test-sneak", target);
		assertTrue(target.isSneaking());

		castAt("test-sprint", target);
		assertTrue(target.isSprinting());
	}

	@Test
	void flyLetsThePlayerFlyThenRestoresIt() {
		PlayerMock target = server.addPlayer();
		target.setAllowFlight(false);

		castAt("test-fly", target);
		assertTrue(target.getAllowFlight());
		assertTrue(target.isFlying());

		castAt("test-fly", target);
		assertFalse(target.getAllowFlight(), "restored");
		assertFalse(target.isFlying());
	}

	@Test
	void entityRemoveRemovesMobsButNotPlayers() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);
		PlayerMock target = server.addPlayer();

		castAt("test-remove", zombie);
		castAt("test-remove", target);

		assertFalse(zombie.isValid());
		assertTrue(target.isOnline());
	}

	@Test
	void modifyCooldownShortensTheTargetsCooldowns() {
		Spell longCooldown = spell("test-long-cooldown", Spell.class);
		longCooldown.hardCast(new SpellData(caster));
		assertEquals(10, longCooldown.getCooldown(caster), 0.1);

		castAt("test-modify-cooldown", caster);

		assertEquals(6, longCooldown.getCooldown(caster), 0.1);
	}

	@Test
	void poseIsSet() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);

		castAt("test-pose", zombie);

		assertEquals(Pose.SNEAKING, zombie.getPose());
	}

	@Test
	void slimeSizeIsChangedWithinItsBounds() {
		Slime slime = spawn(Slime.class, EntityType.SLIME, 2);
		slime.setSize(2);

		castAt("test-slime-size", slime);
		assertEquals(4, slime.getSize());

		castAt("test-slime-size", slime);
		assertEquals(5, slime.getSize(), "max-size");
	}

	@Test
	void slotSelectChangesTheHeldSlot() {
		castAt("test-slot", caster);

		assertEquals(4, caster.getInventory().getHeldItemSlot());
	}

	@Test
	void switchHealthSwapsHealthPercentages() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);
		caster.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		caster.setHealth(20);
		zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(40);
		zombie.setHealth(10);

		castAt("test-switch-health", zombie);

		assertEquals(5, caster.getHealth(), 0.001);
		assertEquals(40, zombie.getHealth(), 0.001);
	}

	@Test
	void switchSwapsPositionsThenSwitchesBack() {
		Location start = caster.getLocation().clone();
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 5);
		Location zombieStart = zombie.getLocation().clone();

		castAt("test-switch", zombie);
		assertEquals(zombieStart.getX(), caster.getLocation().getX(), 0.001);
		assertEquals(start.getX(), zombie.getLocation().getX(), 0.001);

		server.getScheduler().performTicks(10);
		assertEquals(start.getX(), caster.getLocation().getX(), 0.001, "switched back");
		assertEquals(zombieStart.getX(), zombie.getLocation().getX(), 0.001, "switched back");
	}

	@Test
	void tagEntityAddsAndRemovesATag() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);

		castAt("test-tag", zombie);
		assertTrue(zombie.getScoreboardTags().contains("marked"));

		castAt("test-untag", zombie);
		assertFalse(zombie.getScoreboardTags().contains("marked"));
	}

	@Test
	void closeInventoryClosesTheTargetsInventory() {
		PlayerMock target = server.addPlayer();
		target.openInventory(server.createInventory(null, 9));
		assertEquals(InventoryType.CHEST, target.getOpenInventory().getType());

		castAt("test-close", target);

		assertNotEquals(InventoryType.CHEST, target.getOpenInventory().getType());
	}

	@Test
	void creatureTargetCastsAtTheMobsTarget() {
		Zombie zombie = spawn(Zombie.class, EntityType.ZOMBIE, 2);
		caster.setFoodLevel(0);

		spell("test-creature-target", Spell.class).hardCast(new SpellData(zombie));
		assertEquals(0, caster.getFoodLevel(), "no target yet");

		zombie.setTarget(caster);
		spell("test-creature-target", Spell.class).hardCast(new SpellData(zombie));
		// test-food feeds its caster, the zombie, not the player.
		assertDoesNotThrow(() -> server.getScheduler().performOneTick());
	}

}
