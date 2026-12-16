package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.WeatherType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.enchantments.Enchantment;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.instant.MarkSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Instant spells: what each does to the world, the caster and the entities around.
 * <p>
 * Not covered here: ConjureBookSpell and GateSpell, which MockBukkit cannot run (BookMeta.title, Block.isPassable).
 */
class InstantSpellsTest extends SpellEngineTestBase {

	private static final int Y = 100;

	private PlayerMock caster;
	private World world;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			variables:
			    chosen_spell:
			        type: playerstring
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			test-confusion:
			    spell-class: ".instant.ConfusionSpell"
			    radius: 10
			test-roar:
			    spell-class: ".instant.RoarSpell"
			    radius: 10
			test-time:
			    spell-class: ".instant.TimeSpell"
			    time: 6000
			test-time-add:
			    spell-class: ".instant.TimeSpell"
			    time: 1000
			    add-time: true
			test-player-time:
			    spell-class: ".instant.TimeSpell"
			    time: 13000
			    set-player-time: true
			test-weather:
			    spell-class: ".instant.WeatherSpell"
			    rain: "true"
			    thunder: "true"
			test-player-weather:
			    spell-class: ".instant.WeatherSpell"
			    player-weather: downfall
			test-enchant:
			    spell-class: ".instant.EnchantSpell"
			    enchantments: [sharpness 3]
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			test-cast-at-mark:
			    spell-class: ".instant.CastAtMarkSpell"
			    mark-spell: mark
			    spell: test-mark-2
			    cooldown: 5
			test-mark-2:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			test-mark-entity:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			    mark-entities: true
			    range: 10
			test-variable-cast:
			    spell-class: ".instant.VariableCastSpell"
			    variable-name: chosen_spell
			test-magnet:
			    spell-class: ".instant.MagnetSpell"
			    radius: 10
			    teleport-items: false
			test-repair:
			    spell-class: ".instant.RepairSpell"
			    repair-amount: 50
			test-unconjure:
			    spell-class: ".instant.UnconjureSpell"
			    items: [diamond]
			test-velocity:
			    spell-class: ".instant.VelocitySpell"
			    speed: 20
			test-velocity-no-up:
			    spell-class: ".instant.VelocitySpell"
			    speed: 20
			    blocked-directions: [up]
			test-velocity-no-up-slow:
			    spell-class: ".instant.VelocitySpell"
			    speed: 20
			    blocked-directions: [up]
			    keep-speed: false
			test-steed:
			    spell-class: ".instant.SteedSpell"
			    type: horse
			test-wall:
			    spell-class: ".targeted.WallSpell"
			    wall-types: [stone]
			    wall-width: 3
			    wall-height: 2
			    wall-duration: 2
			    y-offset: 0
			    check-plugins: false
			test-forcepush:
			    spell-class: ".instant.ForcepushSpell"
			    radius: 5
			test-dowse:
			    spell-class: ".instant.DowseSpell"
			    block-type: gold_block
			    radius: 5
			    rotate-player: false
			""");

		caster = addCaster();
		caster.setFoodLevel(0);
		world = caster.getWorld();
		world.loadChunk(0, 0);
		spot = new Location(world, 0.5, Y, 0.5);
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 4; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		caster.teleport(spot);
	}

	private void cast(String name, String... args) {
		spell(name, Spell.class).hardCast(new SpellData(caster, 1f, args));
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	private List<String> messages() {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = caster.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

	private Zombie zombie(double dx) {
		return (Zombie) world.spawnEntity(spot.clone().add(dx, 0, 0), EntityType.ZOMBIE);
	}

	@Test
	void confusionMakesMobsTargetEachOther() {
		Zombie first = zombie(2);
		Zombie second = zombie(-2);

		cast("test-confusion");

		assertTrue(first.getTarget() == second || first.getTarget() == null && second.getTarget() == first);
		assertNotNull(second.getTarget());
		assertNotEquals(caster, first.getTarget());
	}

	@Test
	void roarMakesMobsTargetTheCaster() {
		Zombie zombie = zombie(3);

		cast("test-roar");

		assertEquals(caster, zombie.getTarget());
	}

	@Test
	void timeSetsOrAddsTheWorldTime() {
		cast("test-time");
		assertEquals(6000, world.getTime());

		cast("test-time-add");
		assertEquals(7000, world.getTime());
	}

	@Test
	void playerTimeOnlyChangesTheCastersTime() {
		world.setTime(1000);

		cast("test-player-time");

		assertEquals(1000, world.getTime());
		assertTrue(caster.isPlayerTimeRelative());
		// The offset is 13000 (MockBukkit swaps getPlayerTime and getPlayerTimeOffset).
		assertTrue(caster.getPlayerTimeOffset() == 13000 || caster.getPlayerTime() == 13000);
	}

	@Test
	void weatherStartsAStorm() {
		cast("test-weather");

		assertTrue(world.hasStorm());
		assertTrue(world.isThundering());
	}

	@Test
	void playerWeatherOnlyChangesTheCastersWeather() {
		cast("test-player-weather");

		assertEquals(WeatherType.DOWNFALL, caster.getPlayerWeather());
		assertFalse(world.hasStorm());
	}

	@Test
	void enchantEnchantsTheHeldItem() {
		caster.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));

		cast("test-enchant");

		assertEquals(3, caster.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.SHARPNESS));
	}

	@Test
	void anEntityMarkFollowsTheEntity() {
		Zombie zombie = (Zombie) world.spawnEntity(spot.clone().add(0, 0, 3), EntityType.ZOMBIE);
		MarkSpell mark = spell("test-mark-entity", MarkSpell.class);

		// cast() finds the entity by ray tracing, which MockBukkit does not implement.
		mark.markEntity(new SpellData(caster, zombie, 1f, null));
		assertEquals(zombie.getUniqueId(), mark.getEntityMarks().get(caster.getUniqueId()));

		zombie.teleport(spot.clone().add(4, 0, 4));
		Location followed = mark.getEffectiveMark(caster);
		assertEquals(4.5, followed.getX(), 0.001);
		assertEquals(4.5, followed.getZ(), 0.001);

		zombie.remove();
		Location lastSeen = mark.getEffectiveMark(caster);
		assertEquals(4.5, lastSeen.getX(), 0.001, "stays where the entity was last seen");

		castAt("test-mark-entity", spot);
		assertFalse(mark.getEntityMarks().containsKey(caster.getUniqueId()), "a location mark replaces it");
	}

	@Test
	void castAtMarkCastsItsSpellAtTheMark() {
		cast("test-cast-at-mark");
		assertEquals(List.of("You do not have a mark specified"), messages());
		assertEquals(0, spell("test-cast-at-mark", Spell.class).getCooldown(caster), "nothing was cast");

		cast("mark");
		caster.teleport(spot.clone().add(5, 0, 0));
		cast("test-cast-at-mark");

		Location copied = spell("test-mark-2", me.afterchange.spellengine.spells.instant.MarkSpell.class).getEffectiveMark(caster);
		assertNotNull(copied);
		assertEquals(spot.getX(), copied.getX(), 0.001);
	}

	@Test
	void variableCastCastsTheSpellNamedInTheVariable() {
		cast("test-variable-cast");
		assertEquals(0, caster.getFoodLevel());

		SpellEngine.services().getVariableManager().set("chosen_spell", caster.getName(), "test-food");
		cast("test-variable-cast");
		assertEquals(2, caster.getFoodLevel());
	}

	@Test
	void magnetPullsNearbyItems() {
		Item item = world.dropItem(spot.clone().add(4, 0, 0), new ItemStack(Material.DIAMOND));
		item.setPickupDelay(0);

		// Without a caster: MockBukkit does not implement Item.canPlayerPickup.
		((TargetedLocationSpell) spell("test-magnet", Spell.class)).castAtLocation(SpellData.NULL.location(spot));

		assertTrue(item.getVelocity().getX() < 0, "pulled towards the caster: " + item.getVelocity());
	}

	@Test
	void repairRepairsTheHeldItem() {
		ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
		sword.editMeta(Damageable.class, meta -> meta.setDamage(100));
		caster.getInventory().setItemInMainHand(sword);

		cast("test-repair");

		assertEquals(50, ((Damageable) caster.getInventory().getItemInMainHand().getItemMeta()).getDamage());
	}

	@Test
	void repairSaysWhenThereIsNothingToRepair() {
		caster.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
		cast("test-repair");

		caster.getInventory().setItemInMainHand(new ItemStack(Material.STONE));
		cast("test-repair");

		assertEquals(List.of("Nothing to repair.", "Nothing to repair."), messages());
	}

	@Test
	void unconjureRemovesTheListedItems() {
		caster.getInventory().addItem(new ItemStack(Material.DIAMOND, 5), new ItemStack(Material.STONE, 3));

		cast("test-unconjure");

		assertFalse(caster.getInventory().contains(Material.DIAMOND));
		assertTrue(caster.getInventory().contains(Material.STONE, 3));
	}

	@Test
	void velocityBlockedDirectionKeepsTheSpeed() {
		caster.setRotation(0, -45);

		cast("test-velocity-no-up");

		assertEquals(0, caster.getVelocity().getY(), 1e-6);
		assertEquals(2, caster.getVelocity().length(), 1e-6);
	}

	@Test
	void velocityBlockedDirectionWithoutKeepSpeedSlowsDown() {
		caster.setRotation(0, -45);

		cast("test-velocity-no-up-slow");

		assertEquals(0, caster.getVelocity().getY(), 1e-6);
		assertEquals(2 * Math.cos(Math.toRadians(45)), caster.getVelocity().length(), 1e-6);
	}

	@Test
	void velocityLaunchesTheCaster() {
		cast("test-velocity");

		assertTrue(caster.getVelocity().length() > 0);
	}

	@Test
	void steedMountsTheCasterOnATamedHorse() {
		cast("test-steed");

		assertInstanceOf(Horse.class, caster.getVehicle());
		Horse horse = (Horse) caster.getVehicle();
		assertTrue(horse.isTamed());
		assertEquals(caster, horse.getOwner());

		cast("test-steed");
		assertEquals(List.of("You are already mounted!"), messages());
	}

	@Test
	void wallIsBuiltThenRemoved() {
		Location target = spot.clone().add(0, 0, 3);
		target.setDirection(new org.bukkit.util.Vector(0, 0, 1));

		castAt("test-wall", target);
		assertEquals(Material.STONE, world.getBlockAt(0, Y, 3).getType());
		assertEquals(Material.STONE, world.getBlockAt(1, Y + 1, 3).getType());

		server.getScheduler().performTicks(2 * 20 + 1);
		assertEquals(Material.AIR, world.getBlockAt(0, Y, 3).getType());
	}

	@Test
	void forcepushPushesNearbyMobsAway() {
		Zombie zombie = zombie(2);
		Skeleton far = (Skeleton) world.spawnEntity(spot.clone().add(20, 0, 0), EntityType.SKELETON);

		cast("test-forcepush");

		assertTrue(zombie.getVelocity().getX() > 0, "pushed away: " + zombie.getVelocity());
		assertEquals(0, far.getVelocity().length(), 0.001);
	}

	@Test
	void dowsePointsTheCompassToTheNearestBlock() {
		cast("test-dowse");
		assertEquals(List.of("No dowsing target found."), messages());

		world.getBlockAt(3, Y, 0).setType(Material.GOLD_BLOCK);
		cast("test-dowse");

		assertEquals(3, caster.getCompassTarget().getBlockX());
	}

}
