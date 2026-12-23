package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.Collection;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Bukkit;
import org.bukkit.Fluid;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.bukkit.util.VoxelShape;

import io.papermc.paper.block.fluid.FluidData;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.block.BlockMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bugs left by the audit of 3.0.0, each reproduced before its fix.
 */
class ConfirmedBugsTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private PlayerMock target;
	private World other;

	/** What MockBukkit does not implement: damage from a source and healing. */
	private static class TestPlayer extends PlayerMock {

		private TestPlayer(ServerMock server, String name) {
			super(server, name);
		}

		@Override
		@SuppressWarnings("removal")
		public void damage(double amount, DamageSource source) {
			EntityDamageEvent event = new EntityDamageEvent(this, DamageCause.CUSTOM, source, amount);
			if (event.callEvent()) setHealth(Math.max(0, getHealth() - event.getDamage()));
		}

		@Override
		public void heal(double amount, EntityRegainHealthEvent.RegainReason reason) {
			setHealth(Math.min(20, getHealth() + amount));
		}

	}

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-give:
			    spell-class: ".buff.InvisibilitySpell"
			    cancel-on-give-damage: true
			test-give-take:
			    spell-class: ".buff.InvisibilitySpell"
			    cancel-on-give-damage: true
			    cancel-on-take-damage: true
			test-menu:
			    spell-class: ".PlayerMenuSpell"
			    radius: 10
			test-mark:
			    spell-class: ".instant.MarkSpell"
			test-recall:
			    spell-class: ".instant.RecallSpell"
			    mark-spell: test-mark
			    max-range: 50
			    str-too-far: "Too far"
			test-server-cooldown:
			    spell-class: ".instant.DummySpell"
			    server-cooldown: 100
			test-modify:
			    spell-class: ".targeted.ModifyCooldownSpell"
			    seconds: 1
			    spells: [test-server-cooldown]
			test-haste:
			    spell-class: ".buff.HasteSpell"
			test-drain:
			    spell-class: ".targeted.DrainlifeSpell"
			    show-spell-effect: false
			test-drain-hunger:
			    spell-class: ".targeted.DrainlifeSpell"
			    show-spell-effect: false
			    take-type: hunger
			test-gift:
			    spell-class: ".targeted.DrainlifeSpell"
			    show-spell-effect: false
			    take-type: hunger
			    take-amt: 0
			test-fluid:
			    spell-class: ".instant.DummySpell"
			    los-fluid-collision-mode: always
			""");
		caster = new TestPlayer(server, "caster");
		target = new TestPlayer(server, "target");
		server.addPlayer(caster);
		server.addPlayer(target);
		caster.setOp(true);
		other = server.addSimpleWorld("other");
	}

	private void castAt(String name, LivingEntity entity) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, entity));
	}

	@SuppressWarnings("removal")
	private boolean buffLeftAfterDamage(String name, Entity damager, LivingEntity damaged) {
		BuffSpell buff = spell(name, BuffSpell.class);
		buff.castAtEntity(new SpellData(caster, caster));
		assertTrue(buff.isActive(caster));

		DamageSource source = DamageSource.builder(DamageType.GENERIC).build();
		new EntityDamageByEntityEvent(damager, damaged, DamageCause.ENTITY_ATTACK, source, 2).callEvent();
		return buff.isActive(caster);
	}

	@Test
	void givingDamageCancelsTheBuff() {
		Arrow arrow = caster.getWorld().spawn(caster.getLocation(), Arrow.class);
		arrow.setShooter(caster);

		assertFalse(buffLeftAfterDamage("test-give", caster, target));
		assertFalse(buffLeftAfterDamage("test-give", arrow, target), "with an arrow");
		assertFalse(buffLeftAfterDamage("test-give-take", caster, target), "with cancel-on-take-damage");
		assertFalse(buffLeftAfterDamage("test-give-take", target, caster), "taking damage");
		assertTrue(buffLeftAfterDamage("test-give", target, caster), "taking damage without cancel-on-take-damage");
	}

	@Test
	void theMenuLeavesOutThePlayersOfOtherWorlds() {
		castAt("test-menu", caster);
		assertNotNull(caster.getOpenInventory().getTopInventory().getItem(0));

		target.teleport(new Location(other, 0, 70, 0));
		castAt("test-menu", caster);
		assertNull(caster.getOpenInventory().getTopInventory().getItem(0));
	}

	@Test
	void aMarkInAnotherWorldIsOutOfRange() {
		spell("test-mark", Spell.class).cast(new SpellData(caster));
		caster.teleport(new Location(other, 0, 70, 0));
		while (caster.nextMessage() != null) ;

		spell("test-recall", Spell.class).cast(new SpellData(caster));
		String message = caster.nextMessage();
		assertTrue(message != null && message.contains("Too far"), message);
	}

	@Test
	void onlyACastStartsTheServerCooldown() {
		Spell spell = spell("test-server-cooldown", Spell.class);

		spell.setCooldown(caster, 0, false);
		castAt("test-modify", caster);
		assertFalse(spell.onCooldown(target), "resetting or changing a cooldown starts nothing");

		spell.setCooldown(caster, new SpellData(caster));
		assertTrue(spell.onCooldown(target));

		spell.setCooldown(target, 0, false);
		assertTrue(spell.onCooldown(target), "the reset of one player leaves the server cooldown");

		spell.clearCooldowns();
		assertFalse(spell.onCooldown(target), "the reset of everyone ends it");
	}

	private PotionEffect speed() {
		return caster.getPotionEffect(PotionEffectType.SPEED);
	}

	@Test
	void hasteLeavesTheSpeedOfOthers() {
		castAt("test-haste", caster);
		caster.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 6000, 1));

		new PlayerToggleSneakEvent(caster, true).callEvent();
		assertEquals(1, speed().getAmplifier(), "sneaking without a boost");

		new PlayerToggleSprintEvent(caster, true).callEvent();
		assertEquals(3, speed().getAmplifier(), "boosted");

		server.getScheduler().performTicks(100);
		new PlayerToggleSprintEvent(caster, false).callEvent();
		assertEquals(1, speed().getAmplifier());
		assertEquals(5900, speed().getDuration(), 2, "with the time it has left");

		spell("test-haste", BuffSpell.class).turnOff(caster);
		assertEquals(1, speed().getAmplifier(), "after the buff");
	}

	@Test
	void hasteTakesItsOwnSpeedBack() {
		castAt("test-haste", caster);
		new PlayerToggleSprintEvent(caster, true).callEvent();
		assertNotNull(speed());
		new PlayerToggleSprintEvent(caster, false).callEvent();
		assertNull(speed());

		new PlayerToggleSprintEvent(caster, true).callEvent();
		spell("test-haste", BuffSpell.class).turnOff(caster);
		assertNull(speed());
	}

	private double healthAfterDrain(String name, LivingEntity entity) {
		caster.setHealth(10);
		castAt(name, entity);
		return caster.getHealth();
	}

	@Test
	void drainlifeGivesOnlyWhatWasTaken() {
		assertEquals(12, healthAfterDrain("test-drain", target));
		assertEquals(12, healthAfterDrain("test-drain-hunger", target));

		target.setFoodLevel(0);
		assertEquals(10, healthAfterDrain("test-drain-hunger", target), "no hunger left to take");
		assertEquals(12, healthAfterDrain("test-gift", target), "nothing was asked for");
		assertEquals(10, healthAfterDrain("test-drain-hunger", caster.getWorld().spawn(caster.getLocation(), Zombie.class)), "mobs have no hunger");

		Bukkit.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onDamage(EntityDamageEvent event) {
				event.setCancelled(true);
			}
		}, plugin);
		assertEquals(10, healthAfterDrain("test-drain", target), "the damage was cancelled");
	}

	@Test
	void aFluidOnlyBlocksUnderItsSurface() {
		WorldMock world = new WorldMock(Material.STONE, 3) {
			@Override
			public BlockMock getBlockAt(int x, int y, int z) {
				return new BlockMock(Material.WATER, new Location(this, x, y, z)) {
					@Override
					public VoxelShape getCollisionShape() {
						return new VoxelShape() {
							@Override
							public Collection<BoundingBox> getBoundingBoxes() {
								return List.of();
							}

							@Override
							public boolean overlaps(BoundingBox other) {
								return false;
							}
						};
					}
				};
			}

			@Override
			public FluidData getFluidData(int x, int y, int z) {
				return new FluidData() {
					@Override
					public Fluid getFluidType() {
						return Fluid.WATER;
					}

					@Override
					public FluidData clone() {
						return this;
					}

					@Override
					public Vector computeFlowDirection(Location location) {
						return new Vector();
					}

					@Override
					public int getLevel() {
						return 8;
					}

					@Override
					public float computeHeight(Location location) {
						return 0.875f;
					}

					@Override
					public boolean isSource() {
						return true;
					}
				};
			}
		};
		world.setName("fluid");
		server.addWorld(world);

		Predicate<Location> transparent = spell("test-fluid", Spell.class).isTransparent(new SpellData(caster));
		assertFalse(transparent.test(new Location(world, 0.5, 70.5, 0.5)), "in the water");
		assertTrue(transparent.test(new Location(world, 0.5, 70.95, 0.5)), "above its surface");
	}

}
