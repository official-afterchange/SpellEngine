package me.afterchange.spellengine.spells.passive;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.entity.Entity;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.spells.targeted.PainSpell;
import me.afterchange.spellengine.events.ParticleProjectileHitEvent;
import me.afterchange.spellengine.util.trackers.ParticleProjectileTracker;
import org.bukkit.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The bodyhit trigger on damage and spell target events: part, direction, source and the activation data.
 * MockBukkit neither fires damage events from {@code damage()} nor implements {@code getBodyYaw()}: the events are
 * called by hand and the triggers use {@code relative-to: head} (the yaw of the location).
 */
class BodyHitListenerTest extends SpellEngineTestBase {

	private final List<SpellData> activations = new ArrayList<>();

	private PlayerMock player;

	/** Records the passive's activations. Called after loading: a reload unregisters the plugin's listeners. */
	private void listen() {
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onCasted(SpellCastedEvent event) {
				if (event.getSpell() instanceof PassiveSpell) activations.add(event.getSpellData());
			}
		}, plugin);
	}

	/** A melee hit, as the server calls it. */
	private static void hit(Entity damaged, Entity damager) {
		DamageSource source = DamageSource.builder(DamageType.MOB_ATTACK).withCausingEntity(damager).withDirectEntity(damager).build();
		new EntityDamageByEntityEvent(damager, damaged, DamageCause.ENTITY_ATTACK, source, 1).callEvent();
	}

	private void load(String trigger) {
		loadSpells("""
			test-hit:
			    spell-class: ".PassiveSpell"
			    triggers:
			%s
			    spells: [test-sub]
			test-sub:
			    spell-class: ".buff.DummySpell"
			""".formatted(trigger.indent(4).stripTrailing()));

		PassiveSpell passive = spell("test-hit", PassiveSpell.class);
		assertFalse(passive.getPassiveListeners().isEmpty(), "the trigger is registered");
		listen();

		player = addCaster();
		player.teleport(new Location(player.getWorld(), 0.5, 64, 0.5, 0, 0));   // facing south
		SpellEngine.services().getSpellbook(player).addSpell(passive);
	}

	/** A zombie at (x, z) from the player, looking at the player's chest. */
	private Zombie zombieAt(double x, double z) {
		Location location = player.getLocation().add(x, 0, z);
		Zombie zombie = (Zombie) player.getWorld().spawnEntity(location, EntityType.ZOMBIE);
		Location eyes = zombie.getEyeLocation();
		Location chest = player.getLocation().add(0, 1.1, 0);
		location.setDirection(chest.toVector().subtract(eyes.toVector()));
		zombie.teleport(location);
		return zombie;
	}

	@Test
	void meleeFromTheFrontHitsTheTorso() {
		load("""
			- trigger: bodyhit
			  mode: take
			  relative-to: head
			""");

		Zombie zombie = zombieAt(0, 2);
		hit(player, zombie);

		assertEquals(1, activations.size());
		SpellData data = activations.getFirst();
		assertEquals(player, data.caster());
		assertEquals(zombie, data.target());
		assertArrayEquals(new String[] {"torso", "front", "melee"}, data.args());
		assertNotNull(data.location(), "the impact point is passed as the location");
	}

	@Test
	void meleeFromBehindIsFromTheBack() {
		load("""
			- trigger: bodyhit
			  mode: take
			  relative-to: head
			  directions: [back]
			""");

		hit(player, zombieAt(0, 2));
		assertTrue(activations.isEmpty(), "a front hit does not pass directions: [back]");

		hit(player, zombieAt(0, -2));
		assertEquals(1, activations.size());
		assertEquals("back", activations.getFirst().args()[1]);
	}

	@Test
	void sideHitIsOnTheArm() {
		load("""
			- trigger: bodyhit
			  mode: take
			  relative-to: head
			  parts: [arms]
			""");

		hit(player, zombieAt(2, 0));   // east = the player's left when facing south

		assertEquals(1, activations.size());
		assertArrayEquals(new String[] {"left-arm", "left", "melee"}, activations.getFirst().args());
	}

	@Test
	void giveModeActivatesForTheAttacker() {
		load("""
			- trigger: bodyhit
			  mode: give
			  relative-to: head
			""");

		Zombie zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation().add(0, 0, 2), EntityType.ZOMBIE);
		hit(zombie, player);

		assertEquals(1, activations.size());
		assertEquals(player, activations.getFirst().caster());
		assertEquals(zombie, activations.getFirst().target());
	}

	@Test
	void sourcesFilterMelee() {
		load("""
			- trigger: bodyhit
			  mode: take
			  relative-to: head
			  sources: [projectile, spell]
			""");

		hit(player, zombieAt(0, 2));
		assertTrue(activations.isEmpty());
	}

	@Test
	void spellTargetingTriggersOnceEvenWithItsDamage() {
		loadSpells("""
			test-hit:
			    spell-class: ".PassiveSpell"
			    triggers:
			        - trigger: bodyhit
			          mode: take
			          relative-to: head
			    spells: [test-sub]
			test-sub:
			    spell-class: ".buff.DummySpell"
			test-pain:
			    spell-class: ".targeted.PainSpell"
			    damage: 1
			""");

		listen();
		player = addCaster();
		player.teleport(new Location(player.getWorld(), 0.5, 64, 0.5, 0, 0));
		SpellEngine.services().getSpellbook(player).addSpell(spell("test-hit", PassiveSpell.class));

		PlayerMock attacker = addCaster();
		attacker.teleport(new Location(player.getWorld(), 0.5, 64, 3.5, 180, 0));   // in front, facing north

		// As in a real cast: the spell targets the player, then deals its damage in the same tick.
		Spell pain = spell("test-pain", Spell.class);
		assertTrue(new SpellTargetEvent(pain, new SpellData(attacker, player)).callEvent());
		((PainSpell) pain).castAtEntity(new SpellData(attacker, player));
		hit(player, attacker);   // the damage event of the spell's damage

		assertEquals(1, activations.size(), "the target event and the damage of the same hit trigger once");
		assertEquals("spell", activations.getFirst().args()[2]);
		assertEquals("front", activations.getFirst().args()[1]);
	}

	@Test
	void particleProjectileUsesItsImpactNotTheCaster() {
		loadSpells("""
			test-hit:
			    spell-class: ".PassiveSpell"
			    triggers:
			        - trigger: bodyhit
			          mode: take
			          relative-to: head
			    spells: [test-sub]
			test-sub:
			    spell-class: ".buff.DummySpell"
			test-pain:
			    spell-class: ".targeted.PainSpell"
			    damage: 1
			""");

		listen();
		player = addCaster();
		player.teleport(new Location(player.getWorld(), 0.5, 64, 0.5, 0, 0));   // facing south
		SpellEngine.services().getSpellbook(player).addSpell(spell("test-hit", PassiveSpell.class));

		// The caster stands in front of the player, but the (curved) projectile comes from behind, at head height.
		PlayerMock attacker = addCaster();
		attacker.teleport(new Location(player.getWorld(), 0.5, 64, 3.5, 180, 0));

		Spell pain = spell("test-pain", Spell.class);
		ParticleProjectileTracker tracker = new ParticleProjectileTracker(new SpellData(attacker));
		tracker.setCurrentLocation(new Location(player.getWorld(), 0.5, 65.6, 0.3));
		tracker.setCurrentVelocity(new Vector(0, 0, 1));

		assertTrue(new ParticleProjectileHitEvent(attacker, player, tracker, pain, 1f).callEvent());
		assertTrue(new SpellTargetEvent(pain, new SpellData(attacker, player)).callEvent());

		assertEquals(1, activations.size());
		assertArrayEquals(new String[] {"head", "back", "spell"}, activations.getFirst().args());
		assertEquals(0.2, activations.getFirst().location().getZ(), 1.0E-6, "impact on the back face of the box");
	}

	@Test
	void invalidPartRejectsTheTrigger() {
		loadSpells("""
			test-hit:
			    spell-class: ".PassiveSpell"
			    triggers:
			        - trigger: bodyhit
			          mode: take
			          parts: [tail]
			    spells: [test-sub]
			test-sub:
			    spell-class: ".buff.DummySpell"
			""");

		assertTrue(spell("test-hit", PassiveSpell.class).getPassiveListeners().isEmpty());
	}

}
