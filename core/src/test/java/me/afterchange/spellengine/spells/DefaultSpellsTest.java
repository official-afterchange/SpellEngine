package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.potion.PotionEffect;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryType;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellPreImpactEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spells of the default spells-regular.yml that had no test: buffs that react to events, and targeted spells.
 */
class DefaultSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-dummy:
			    spell-class: ".instant.DummySpell"
			    cooldown: 10
			test-invulnerability:
			    spell-class: ".buff.InvulnerabilitySpell"
			    duration: 30
			test-stealth:
			    spell-class: ".buff.StealthSpell"
			    duration: 30
			test-empower:
			    spell-class: ".buff.EmpowerSpell"
			    duration: 30
			    power-multiplier: 2
			    max-power-multiplier: 3
			test-spellhaste:
			    spell-class: ".buff.SpellHasteSpell"
			    duration: 30
			    cooldown-mod-amt: -50
			test-reflect:
			    spell-class: ".buff.ReflectSpell"
			    duration: 30
			    reflected-spell-power-multiplier: 0.5
			    shield-breakers: [test-breaker]
			test-harm:
			    spell-class: ".targeted.DummySpell"
			test-help:
			    spell-class: ".targeted.DummySpell"
			    beneficial: true
			test-breaker:
			    spell-class: ".targeted.DummySpell"
			test-cleanse:
			    spell-class: ".targeted.CleanseSpell"
			    remove: [fire, poison]
			test-purge:
			    spell-class: ".instant.PurgeSpell"
			    radius: 10
			    entities: [zombie]
			test-cripple:
			    spell-class: ".targeted.CrippleSpell"
			    effect-strength: 3
			    effect-duration: 100
			mark:
			    spell-class: ".instant.MarkSpell"
			test-recall:
			    spell-class: ".instant.RecallSpell"
			test-enderchest:
			    spell-class: ".instant.EnderchestSpell"
			""");

		caster = server.addPlayer("Caster");
		caster.setOp(true);
	}

	private SpellCastState cast(String name, PlayerMock player, String... args) {
		return spell(name, Spell.class).hardCast(new SpellData(player, 1f, args)).state;
	}

	private SpellCastState cast(String name, String... args) {
		return cast(name, caster, args);
	}

	private Zombie zombie(double dx) {
		return (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(dx, 0, 0), EntityType.ZOMBIE);
	}

	@Test
	void invulnerabilityCancelsDamageWhileActive() {
		assertEquals(SpellCastState.NORMAL, cast("test-invulnerability"));
		assertFalse(fall().callEvent(), "damage cancelled");

		spell("test-invulnerability", BuffSpell.class).turnOff(caster);
		assertTrue(fall().callEvent());
	}

	private EntityDamageEvent fall() {
		return new EntityDamageEvent(caster, EntityDamageEvent.DamageCause.FALL, DamageSource.builder(DamageType.FALL).build(), 4);
	}

	@Test
	void stealthStopsMobsFromTargetingThePlayer() {
		Zombie zombie = zombie(3);
		assertEquals(SpellCastState.NORMAL, cast("test-stealth"));

		assertFalse(new EntityTargetEvent(zombie, caster, EntityTargetEvent.TargetReason.CLOSEST_PLAYER).callEvent());

		spell("test-stealth", BuffSpell.class).turnOff(caster);
		assertTrue(new EntityTargetEvent(zombie, caster, EntityTargetEvent.TargetReason.CLOSEST_PLAYER).callEvent());
	}

	private List<Float> recordPower() {
		List<Float> powers = new ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler(priority = EventPriority.MONITOR)
			public void onCast(SpellCastEvent event) {
				if (event.getSpell().getInternalName().equals("test-dummy")) powers.add(event.getPower());
			}
		}, plugin);
		return powers;
	}

	@Test
	void empowerMultipliesThePowerOfTheNextSpells() {
		List<Float> powers = recordPower();

		cast("test-dummy");
		assertEquals(SpellCastState.NORMAL, cast("test-empower"));
		spell("test-dummy", Spell.class).setCooldown(caster, 0);
		cast("test-dummy");

		assertEquals(List.of(1f, 2f), powers);
	}

	@Test
	void spellHasteShortensCooldowns() {
		Spell dummy = spell("test-dummy", Spell.class);

		cast("test-dummy");
		assertEquals(10, dummy.getCooldown(caster), 0.1);

		dummy.setCooldown(caster, 0);
		assertEquals(SpellCastState.NORMAL, cast("test-spellhaste"));
		cast("test-dummy");

		assertEquals(5, dummy.getCooldown(caster), 0.1);
	}

	@Test
	void reflectSendsTargetedSpellsBackToTheirCaster() {
		PlayerMock reflector = server.addPlayer("Reflector");
		assertEquals(SpellCastState.NORMAL, cast("test-reflect", reflector));

		SpellTargetEvent event = new SpellTargetEvent(spell("test-harm", Spell.class), new SpellData(caster, 2f, null), reflector);
		assertTrue(event.callEvent());

		assertEquals(caster, event.getTarget(), "reflected to the caster");
		assertEquals(1f, event.getPower(), 0.001, "with the reflected power multiplier");
	}

	@Test
	void reflectLeavesBeneficialSpellsAlone() {
		PlayerMock reflector = server.addPlayer("Reflector");
		cast("test-reflect", reflector);

		SpellTargetEvent event = new SpellTargetEvent(spell("test-help", Spell.class), new SpellData(caster), reflector);
		assertTrue(event.callEvent());

		assertEquals(reflector, event.getTarget());
	}

	@Test
	void reflectRedirectsProjectilesOnImpact() {
		PlayerMock reflector = server.addPlayer("Reflector");
		cast("test-reflect", reflector);

		Spell harm = spell("test-harm", Spell.class);
		SpellPreImpactEvent event = new SpellPreImpactEvent(harm, harm, new SpellData(caster, reflector, 2f, null));
		assertTrue(event.callEvent());

		assertTrue(event.getRedirected());
		assertEquals(1f, event.getPower(), 0.001);
	}

	@Test
	void reflectMovesLocationSpellsNextToTheCaster() {
		PlayerMock reflector = server.addPlayer("Reflector");
		reflector.teleport(caster.getLocation().add(20, 0, 0));
		cast("test-reflect", reflector);

		Location aimed = reflector.getLocation().add(1, 0, 0);
		SpellTargetLocationEvent event = new SpellTargetLocationEvent(spell("test-harm", Spell.class), new SpellData(caster), aimed);
		assertTrue(event.callEvent());

		assertEquals(caster.getLocation().add(1, 0, 0).toVector(), event.getTargetLocation().toVector());
	}

	@Test
	void reflectIgnoresLocationsAtTheCastersFeet() {
		PlayerMock reflector = server.addPlayer("Reflector");
		reflector.teleport(caster.getLocation().add(1, 0, 0));
		cast("test-reflect", reflector);

		Location aimed = caster.getLocation();
		SpellTargetLocationEvent event = new SpellTargetLocationEvent(spell("test-harm", Spell.class), new SpellData(caster), aimed);
		assertTrue(event.callEvent());

		assertEquals(aimed.toVector(), event.getTargetLocation().toVector());
	}

	@Test
	void reflectSendsSpellDamageBackToTheCaster() {
		PlayerMock reflector = server.addPlayer("Reflector");
		cast("test-reflect", reflector);

		SpellApplyDamageEvent event = new SpellApplyDamageEvent(spell("test-harm", Spell.class), caster, reflector, 8, "");
		event.callEvent();

		assertEquals(0, event.getFinalDamage(), 0.001, "the reflector takes nothing");
		assertEquals(caster.getMaxHealth() - 4, caster.getHealth(), 0.001, "the caster takes it, with the reflected power multiplier");
	}

	@Test
	void aShieldBreakerEndsReflect() {
		PlayerMock reflector = server.addPlayer("Reflector");
		BuffSpell reflect = spell("test-reflect", BuffSpell.class);
		cast("test-reflect", reflector);

		SpellTargetEvent event = new SpellTargetEvent(spell("test-breaker", Spell.class), new SpellData(caster), reflector);
		assertTrue(event.callEvent());

		assertEquals(reflector, event.getTarget(), "not reflected");
		assertFalse(reflect.isActive(reflector));
	}

	@Test
	void cleanseRemovesFireAndPoison() {
		Zombie zombie = zombie(2);
		zombie.setFireTicks(100);
		zombie.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 0));
		zombie.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0));

		((TargetedEntitySpell) spell("test-cleanse", Spell.class)).castAtEntity(new SpellData(caster, zombie, 1f, null));

		assertEquals(0, zombie.getFireTicks());
		assertFalse(zombie.hasPotionEffect(PotionEffectType.POISON));
		assertTrue(zombie.hasPotionEffect(PotionEffectType.SPEED), "not in remove");
	}

	@Test
	void purgeKillsTheListedMobsInItsRadius() {
		Zombie near = zombie(3);
		Zombie far = zombie(30);
		Skeleton skeleton = (Skeleton) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.SKELETON);
		PlayerMock other = server.addPlayer("Other");
		other.teleport(caster.getLocation().add(1, 0, 0));

		assertEquals(SpellCastState.NORMAL, cast("test-purge"));

		assertTrue(near.isDead());
		assertFalse(far.isDead(), "outside the radius");
		assertFalse(skeleton.isDead(), "not in entities");
		assertFalse(other.isDead(), "never players");
	}

	@Test
	void cripplesSlownessScalesWithPower() {
		Zombie zombie = zombie(2);

		((TargetedEntitySpell) spell("test-cripple", Spell.class)).castAtEntity(new SpellData(caster, zombie, 2f, null));

		PotionEffect slowness = zombie.getPotionEffect(PotionEffectType.SLOWNESS);
		assertNotNull(slowness);
		assertEquals(3, slowness.getAmplifier());
		assertEquals(200, slowness.getDuration());
	}

	// Recalling itself is not tested: MockBukkit does not implement teleportAsync.

	@Test
	void recallWithoutAMarkFails() {
		cast("test-recall");

		List<String> messages = new ArrayList<>();
		String message;
		while ((message = caster.nextMessage()) != null) messages.add(plain(message));
		assertEquals(List.of("You have no mark to recall to."), messages);
	}

	@Test
	void recallToAnotherPlayersMarkNeedsASingleMatch() {
		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");
		cast("mark", bob);

		// Bo matches Bob and Bobby: no player, so no mark. Matching Bob would recall to his mark.
		cast("test-recall", "Bo");

		List<String> messages = new ArrayList<>();
		String message;
		while ((message = caster.nextMessage()) != null) messages.add(plain(message));
		assertEquals(List.of("You have no mark to recall to."), messages);
	}

	private static String plain(String message) {
		return message == null ? null : message.replaceAll("§.", "");
	}

	@Test
	void enderchestOfAnotherPlayerNeedsASingleMatch() {
		server.addPlayer("Bob");
		server.addPlayer("Bobby");

		cast("test-enderchest", "Bo");
		assertNotEquals(InventoryType.ENDER_CHEST, caster.getOpenInventory().getType());

		cast("test-enderchest", "Bob");
		assertEquals(InventoryType.ENDER_CHEST, caster.getOpenInventory().getType());
	}

}
