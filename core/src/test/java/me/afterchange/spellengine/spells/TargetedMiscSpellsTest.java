package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.attribute.Attribute;
import org.bukkit.util.Vector;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.instant.MarkSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Other targeted spells: attributes, block scans, geysers, orbits, projectile control, held casts.
 * <p>
 * Not covered, as MockBukkit does not implement what they use: Tree, Volley, HomingProjectile, MobGoalEdit, Riptide,
 * Structure, Build, Vines, Rewind, Lightning, Capture, Pulser, Totem, Summon, Blink, Grip, Shadowstep, Teleport, Entomb,
 * Damage, Pain and Drainlife.
 */
class TargetedMiscSpellsTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private PlayerMock caster;
	private World world;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-heal:
			    spell-class: ".targeted.HealSpell"
			    heal-amount: 2
			    helper-spell: true
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			test-entity-edit:
			    spell-class: ".targeted.EntityEditSpell"
			    toggle: true
			    attributes:
			    - generic_movement_speed 1 add_number
			test-area-scan:
			    spell-class: ".targeted.AreaScanSpell"
			    radius: 3
			    point-blank: true
			    blocks: [gold_block]
			    spell: mark
			test-geyser:
			    spell-class: ".targeted.GeyserSpell"
			    velocity: 10
			    geyser-height: 0
			    check-plugins: false
			test-orbit:
			    spell-class: ".targeted.OrbitSpell"
			    max-duration: 1
			test-projectile-modify:
			    spell-class: ".targeted.ProjectileModifySpell"
			    stop: true
			    point-blank: true
			test-hold-right:
			    spell-class: ".targeted.HoldRightSpell"
			    spell: test-heal
			test-explode:
			    spell-class: ".targeted.ExplodeSpell"
			    explosion-size: 2
			    simulate-tnt: false
			test-fireball:
			    spell-class: ".targeted.FireballSpell"
			test-homing-missile:
			    spell-class: ".targeted.HomingMissileSpell"
			    max-duration: 1
			test-homing-projectile:
			    spell-class: ".targeted.HomingProjectileSpell"
			test-volley:
			    spell-class: ".targeted.VolleySpell"
			    arrows: 3
			test-mob-goal:
			    spell-class: ".targeted.MobGoalEditSpell"
			    remove-all: true
			test-resource-pack:
			    spell-class: ".targeted.ResourcePackSpell"
			    url: "https://example.com/pack.zip"
			test-riptide:
			    spell-class: ".targeted.RiptideSpell"
			test-structure:
			    spell-class: ".targeted.StructureSpell"
			    structure-key: "minecraft:nothing_here"
			test-tree:
			    spell-class: ".targeted.TreeSpell"
			test-close-dialog:
			    spell-class: ".targeted.CloseDialogSpell"
			test-pathfind:
			    spell-class: ".targeted.PathfindToSpell"
			test-skin:
			    spell-class: ".targeted.SkinSpell"
			    texture: "abc"
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 3; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		spot = new Location(world, 0.5, Y, 0.5);
		caster.teleport(spot);
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	private Zombie zombie() {
		Zombie zombie = (Zombie) world.spawnEntity(spot.clone().add(2, 0, 0), EntityType.ZOMBIE);
		zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		zombie.setHealth(10);
		return zombie;
	}

	@Test
	void entityEditTogglesItsAttributeModifiers() {
		Zombie zombie = zombie();
		double base = zombie.getAttribute(Attribute.MOVEMENT_SPEED).getValue();

		castAt("test-entity-edit", zombie);
		assertEquals(base + 1, zombie.getAttribute(Attribute.MOVEMENT_SPEED).getValue(), 0.001);

		castAt("test-entity-edit", zombie);
		assertEquals(base, zombie.getAttribute(Attribute.MOVEMENT_SPEED).getValue(), 0.001, "toggled off");
	}

	@Test
	void areaScanCastsItsSpellOnTheMatchingBlocks() {
		world.getBlockAt(2, Y, 1).setType(Material.GOLD_BLOCK);

		spell("test-area-scan", Spell.class).hardCast(new SpellData(caster));

		Location mark = spell("mark", MarkSpell.class).getEffectiveMark(caster);
		assertNotNull(mark);
		assertEquals(2, mark.getBlockX());
		assertEquals(1, mark.getBlockZ());
	}

	@Test
	void geyserLaunchesTheTargetUp() {
		Zombie zombie = zombie();

		castAt("test-geyser", zombie);

		assertTrue(zombie.getVelocity().getY() > 0);
	}

	@Test
	void orbitRunsForItsDuration() {
		Zombie zombie = zombie();

		castAt("test-orbit", zombie);

		assertDoesNotThrow(() -> server.getScheduler().performTicks(30));
	}

	@Test
	void projectileModifyLeavesVanillaProjectilesAlone() {
		// It changes SpellEngine's particle projectiles, not vanilla ones.
		Arrow arrow = world.spawn(spot.clone().add(1, 1, 0), Arrow.class);
		arrow.setVelocity(new Vector(1, 0, 0));

		spell("test-projectile-modify", Spell.class).hardCast(new SpellData(caster));

		assertEquals(1, arrow.getVelocity().length(), 0.001);
	}

	@Test
	void holdRightCastsItsSpellOnTheTarget() {
		Zombie zombie = zombie();

		castAt("test-hold-right", zombie);

		assertEquals(12, zombie.getHealth(), 0.001);
	}


	@Test
	void otherTargetedSpellsCastWithoutErrors() {
		Zombie zombie = zombie();
		PlayerMock target = server.addPlayer();
		Location location = spot.clone().add(2, 0, 0);

		for (String name : java.util.List.of("test-explode")) {
			assertDoesNotThrow(() -> ((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null)), name);
		}
		for (String name : java.util.List.of("test-homing-missile")) {
			assertDoesNotThrow(() -> castAt(name, zombie), name);
		}
		for (String name : java.util.List.of("test-resource-pack", "test-close-dialog", "test-skin")) {
			assertDoesNotThrow(() -> castAt(name, target), name);
		}
		for (String name : java.util.List.of("test-fireball")) {
			assertDoesNotThrow(() -> spell(name, Spell.class).hardCast(new SpellData(caster)), name);
		}
		assertDoesNotThrow(() -> server.getScheduler().performTicks(40));
	}


	@Test
	void pathfindWithoutAPositionDoesNothing() {
		Zombie zombie = zombie();

		assertDoesNotThrow(() -> castAt("test-pathfind", zombie));
	}

}
