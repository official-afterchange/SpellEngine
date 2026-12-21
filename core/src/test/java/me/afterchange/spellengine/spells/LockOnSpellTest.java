package me.afterchange.spellengine.spells;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.util.managers.LockOnManager;
import me.afterchange.spellengine.spells.targeted.LockOnSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@code .targeted.LockOnSpell}: which target it locks, how the other spells aim at it, and when the lock breaks.
 */
class LockOnSpellTest extends SpellEngineTestBase {

	private Fighter caster;
	private World world;

	// Ahead of the caster, and a little to the side (about 14 degrees).
	private Zombie ahead;
	private Zombie aside;

	private final List<String> casts = new ArrayList<>();
	private final Map<String, LivingEntity> targets = new HashMap<>();
	private final Set<UUID> refused = new HashSet<>();

	/**
	 * MockBukkit has no line of sight: this player sees everything but the hidden entities. Without volatile code,
	 * the camera is turned with setRotation, which this player records.
	 */
	private static class Fighter extends PlayerMock {

		final Set<UUID> hidden = new HashSet<>();
		final List<float[]> rotations = new ArrayList<>();

		Fighter(ServerMock server) {
			super(server, "fighter");
		}

		@Override
		public boolean hasLineOfSight(@NotNull Entity other) {
			return !hidden.contains(other.getUniqueId());
		}

		@Override
		public void setRotation(float yaw, float pitch) {
			rotations.add(new float[] {yaw, pitch});
			Location location = getLocation();
			location.setYaw(yaw);
			location.setPitch(pitch);
			teleport(location);
		}

	}

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-lock:
			    spell-class: ".targeted.LockOnSpell"
			    range: 20
			    max-angle: 30
			    max-distance: 25
			    lose-sight-time: 10
			    relock-time: 40
			    relock-angle: 50
			    spell-on-lock: test-locked
			    spell-on-unlock: test-unlocked
			test-lock-short:
			    spell-class: ".targeted.LockOnSpell"
			    duration: 20
			    camera-follow: false
			test-lock-no-relock:
			    spell-class: ".targeted.LockOnSpell"
			    lose-sight-time: 0
			    relock-time: 0
			test-locked:
			    spell-class: ".targeted.DummySpell"
			test-unlocked:
			    spell-class: ".instant.DummySpell"
			test-hit:
			    spell-class: ".targeted.DummySpell"
			    range: 20
			test-hit-short:
			    spell-class: ".targeted.DummySpell"
			    # MockBukkit finds an entity in a box by its feet only: a wide ray reaches them.
			    los-ray-size: 2
			    range: 6
			    obey-los: false
			test-hit-free:
			    spell-class: ".targeted.DummySpell"
			    # MockBukkit finds an entity in a box by its feet only: a wide ray reaches them.
			    los-ray-size: 2
			    use-lock-on: false
			    obey-los: false
			test-heal:
			    spell-class: ".targeted.DummySpell"
			    # MockBukkit finds an entity in a box by its feet only: a wide ray reaches them.
			    los-ray-size: 2
			    beneficial: true
			    obey-los: false
			""");

		caster = new Fighter(server);
		server.addPlayer(caster);
		caster.setOp(true);
		world = caster.getWorld();
		// Looking along +Z.
		caster.teleport(new Location(world, 0.5, 100, 0.5, 0, 0));

		ahead = world.spawn(new Location(world, 0.5, 100, 4.5), Zombie.class);
		aside = world.spawn(new Location(world, 2.5, 100, 8.5), Zombie.class);

		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onTarget(SpellTargetEvent event) {
				if (refused.contains(event.getTarget().getUniqueId())) event.setCancelled(true);
				else targets.put(event.getSpell().getInternalName(), event.getTarget());
			}

			@EventHandler
			public void onCast(SpellCastEvent event) {
				casts.add(event.getSpell().getInternalName());
			}
		}, plugin);
	}

	private LockOnManager locks() {
		return SpellEngine.services().getLockOnManager();
	}

	private LivingEntity locked() {
		return locks().getTarget(caster);
	}

	private SpellCastState cast(String spell) {
		return spell(spell, Spell.class).hardCast(new SpellData(caster)).state;
	}

	private LivingEntity hit(String spell) {
		targets.remove(spell);
		cast(spell);
		return targets.get(spell);
	}

	private void lockOn(LivingEntity target) {
		spell("test-lock", LockOnSpell.class).castAtEntity(new SpellData(caster, target));
		assertEquals(target, locked());
	}

	// Locking

	@Test
	void locksTheTargetNearestToTheMiddleOfTheView() {
		assertEquals(SpellCastState.NORMAL, cast("test-lock"));
		assertEquals(ahead, locked());
		assertEquals(ahead, targets.get("test-locked"), "spell-on-lock is cast on the target");
	}

	@Test
	void castingAgainLocksTheNextTarget() {
		cast("test-lock");
		assertEquals(ahead, locked());

		cast("test-lock");
		assertEquals(aside, locked());

		cast("test-lock");
		assertEquals(ahead, locked(), "back to the first");
	}

	@Test
	void castingAgainWithoutAnotherTargetLetsGo() {
		aside.remove();
		cast("test-lock");
		assertEquals(ahead, locked());

		assertEquals(SpellCastState.NORMAL, cast("test-lock"));
		assertNull(locked());
		assertTrue(casts.contains("test-unlocked"), "spell-on-unlock");
	}

	@Test
	void targetsBehindOutOfSightOrRefusedAreNotLocked() {
		ahead.remove();
		aside.teleport(new Location(world, 0.5, 100, -6));
		cast("test-lock");
		assertNull(locked(), "behind the caster");

		aside.teleport(new Location(world, 12.5, 100, 4.5));
		cast("test-lock");
		assertNull(locked(), "beyond max-angle");

		aside.teleport(new Location(world, 0.5, 100, 8.5));
		caster.hidden.add(aside.getUniqueId());
		cast("test-lock");
		assertNull(locked(), "out of sight");

		caster.hidden.clear();
		refused.add(aside.getUniqueId());
		cast("test-lock");
		assertNull(locked(), "SpellTargetEvent cancelled, as the Teams addon does");

		refused.clear();
		cast("test-lock");
		assertEquals(aside, locked());
	}

	// Aiming

	@Test
	void harmfulSpellsAimAtTheLockedTarget() {
		lockOn(aside);

		assertEquals(aside, hit("test-hit"), "while the caster looks at another one");
	}

	@Test
	void beneficialSpellsAndUseLockOnFalseAimAsUsual() {
		lockOn(aside);

		assertEquals(ahead, hit("test-heal"));
		assertEquals(ahead, hit("test-hit-free"));
	}

	@Test
	void aLockedTargetOutOfRangeOrOutOfSightIsNotAimedAt() {
		lockOn(aside);
		assertEquals(ahead, hit("test-hit-short"), "out of range: the spell aims");

		caster.hidden.add(aside.getUniqueId());
		assertNotEquals(aside, hit("test-hit"), "out of sight");
	}

	@Test
	void theConditionTellsTheLockedTarget() {
		Condition condition = SpellEngine.services().getConditionManager().getConditionByName("lockedon");
		assertNotNull(condition);
		assertTrue(condition.initialize(""));
		assertFalse(condition.check(caster));

		lockOn(aside);
		assertTrue(condition.check(caster));
		assertTrue(condition.check(caster, aside));
		assertFalse(condition.check(caster, ahead));
	}

	// Camera

	@Test
	void theCameraTurnsPartOfTheWayToTheTarget() {
		lockOn(aside);
		float before = caster.getLocation().getYaw();
		float wanted = yawTo(aside);

		server.getScheduler().performOneTick();
		float after = caster.getLocation().getYaw();
		assertEquals(before + (wanted - before) * 0.35f, after, 0.1f, "camera-speed 0.35 of the angle each tick");

		server.getScheduler().performTicks(40);
		assertEquals(wanted, caster.getLocation().getYaw(), 2.1f, "within the dead zone");

		int turns = caster.rotations.size();
		server.getScheduler().performTicks(5);
		assertEquals(turns, caster.rotations.size(), "no turn in the dead zone: nothing to pull against the mouse");
	}

	@Test
	void cameraFollowFalseLeavesTheCamera() {
		spell("test-lock-short", LockOnSpell.class).castAtEntity(new SpellData(caster, aside));
		server.getScheduler().performTicks(3);

		assertEquals(aside, locked());
		assertTrue(caster.rotations.isEmpty());
	}

	@Test
	void cameraStepTakesTheShortWayAroundAndKeepsTheDeadZone() {
		Vector eye = new Vector(0, 0, 0);

		// Looking at yaw 170, the target at yaw -170: 20 degrees to the right, not 340 to the left.
		Vector behindRight = new Vector(-Math.sin(Math.toRadians(-170)), 0, Math.cos(Math.toRadians(-170)));
		float[] step = LockOnManager.cameraStep(170, 0, eye, behindRight, 1, 0);
		assertNotNull(step);
		assertEquals(20, step[0], 0.01);
		assertEquals(0, step[1], 0.01);

		assertNull(LockOnManager.cameraStep(0, 0, eye, new Vector(0.01, 0, 1), 1, 2), "inside the dead zone");
		assertArrayEquals(new float[] {0, 45}, LockOnManager.cameraStep(0, 0, eye, new Vector(0, -1, 1), 1, 0), 0.01f, "looks down");
	}

	private float yawTo(LivingEntity target) {
		Vector direction = target.getEyeLocation().toVector().subtract(caster.getEyeLocation().toVector());
		return (float) Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
	}

	// Breaking and locking again

	@Test
	void theLockBreaksWhenTheTargetDies() {
		lockOn(aside);
		aside.setHealth(0);
		server.getScheduler().performOneTick();

		assertNull(locks().getLock(caster));
		assertTrue(casts.contains("test-unlocked"));
	}

	@Test
	void aTargetBeyondMaxDistanceIsLockedAgainWhenItComesBack() {
		lockOn(aside);
		aside.teleport(new Location(world, 2.5, 100, 30));
		server.getScheduler().performOneTick();

		assertNull(locked(), "lost: spells and the camera leave it");
		assertTrue(locks().getLock(caster).isLost());
		assertFalse(casts.contains("test-unlocked"), "the lock waits for it");

		aside.teleport(new Location(world, 2.5, 100, 8.5));
		server.getScheduler().performOneTick();
		assertEquals(aside, locked(), "back in view");
	}

	@Test
	void aTargetOutOfSightIsLockedAgainWhenItIsSeen() {
		lockOn(aside);
		caster.hidden.add(aside.getUniqueId());
		server.getScheduler().performTicks(5);
		caster.hidden.clear();
		server.getScheduler().performTicks(8);
		assertEquals(aside, locked(), "seen again before lose-sight-time");

		caster.hidden.add(aside.getUniqueId());
		server.getScheduler().performTicks(10);
		assertEquals(aside, locked());
		server.getScheduler().performOneTick();
		assertNull(locked(), "lost after lose-sight-time");

		int turns = caster.rotations.size();
		server.getScheduler().performTicks(5);
		assertEquals(turns, caster.rotations.size(), "the camera does not follow a lost target");

		caster.hidden.clear();
		server.getScheduler().performOneTick();
		assertEquals(aside, locked());
	}

	@Test
	void aLostTargetIsNotLockedAgainOutOfView() {
		lockOn(aside);
		caster.hidden.add(aside.getUniqueId());
		server.getScheduler().performTicks(11);
		assertTrue(locks().getLock(caster).isLost());

		aside.teleport(new Location(world, 0.5, 100, -6));
		caster.hidden.clear();
		server.getScheduler().performTicks(5);
		assertTrue(locks().getLock(caster).isLost(), "in sight, but behind the caster: beyond relock-angle");
	}

	@Test
	void theLockEndsWhenTheTargetIsLostForRelockTime() {
		lockOn(aside);
		aside.teleport(new Location(world, 2.5, 100, 30));
		server.getScheduler().performOneTick();
		server.getScheduler().performTicks(39);
		assertNotNull(locks().getLock(caster));

		server.getScheduler().performOneTick();
		assertNull(locks().getLock(caster));
		assertTrue(casts.contains("test-unlocked"));
	}

	@Test
	void relockTimeZeroEndsTheLockAtOnce() {
		spell("test-lock-no-relock", LockOnSpell.class).castAtEntity(new SpellData(caster, aside));
		caster.hidden.add(aside.getUniqueId());
		server.getScheduler().performOneTick();

		assertNull(locks().getLock(caster));
	}

	@Test
	void castingAgainLocksALostTargetByHand() {
		aside.remove();
		lockOn(ahead);
		caster.hidden.add(ahead.getUniqueId());
		server.getScheduler().performTicks(11);
		assertNull(locked());

		caster.hidden.clear();
		caster.teleport(new Location(world, 0.5, 100, 0.5, 0, 0));
		cast("test-lock");
		assertEquals(ahead, locked());
	}

	@Test
	void theLockEndsAfterItsDuration() {
		spell("test-lock-short", LockOnSpell.class).castAtEntity(new SpellData(caster, aside));
		server.getScheduler().performTicks(19);
		assertEquals(aside, locked());

		server.getScheduler().performOneTick();
		assertNull(locked());
	}

	@Test
	void aReloadEndsTheLocks() {
		lockOn(aside);
		LockOnManager before = locks();

		reload();
		assertTrue(before.getLocks().isEmpty());
		assertNull(locked());
		assertFalse(casts.contains("test-unlocked"), "no spell-on-unlock while the spells turn off");
	}

	@Test
	void aMobCanLockOnWithoutACamera() {
		Zombie mob = world.spawn(new Location(world, 0.5, 100, 12), Zombie.class);
		// MockBukkit has no line of sight for mobs: the lock is only made here, not ticked.
		spell("test-lock", LockOnSpell.class).castAtEntity(new SpellData(mob, caster));

		assertEquals(caster, locks().getTarget(mob));
		assertFalse(locks().getLock(mob).getSettings().cameraFollow(), "only a player has a camera");
	}

}
