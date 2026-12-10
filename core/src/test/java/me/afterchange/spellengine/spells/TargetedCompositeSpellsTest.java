package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.attribute.Attribute;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.targeted.DotSpell;
import me.afterchange.spellengine.spells.targeted.LoopSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that cast other spells on several targets or over time: area effect, chain, loop, dot.
 */
class TargetedCompositeSpellsTest extends SpellEngineTestBase {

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
			    can-target: [nonplayers]
			test-area:
			    spell-class: ".targeted.AreaEffectSpell"
			    horizontal-radius: 5
			    vertical-radius: 3
			    can-target: [nonplayers]
			    spells: [test-heal]
			test-area-limited:
			    spell-class: ".targeted.AreaEffectSpell"
			    horizontal-radius: 5
			    vertical-radius: 3
			    max-targets: 1
			    can-target: [nonplayers]
			    spells: [test-heal]
			test-chain:
			    spell-class: ".targeted.ChainSpell"
			    bounces: 3
			    interval: 0
			    bounce-range: 5
			    can-target: [nonplayers]
			    spell: test-heal
			test-loop:
			    spell-class: ".targeted.LoopSpell"
			    iterations: 3
			    interval: 5
			    spells: [test-heal]
			test-dot:
			    spell-class: ".targeted.DotSpell"
			    delay: 1
			    interval: 5
			    duration: 10
			    damage: 2
			    ignore-armor: true
			    check-plugins: false
			""");

		caster = addCaster();
		world = caster.getWorld();
		spot = caster.getLocation();
	}

	private Zombie zombie(double dx) {
		Zombie zombie = (Zombie) world.spawnEntity(spot.clone().add(dx, 0, 0), EntityType.ZOMBIE);
		zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
		zombie.setHealth(10);
		return zombie;
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	@Test
	void areaEffectCastsOnEveryTargetInItsRadius() {
		Zombie near = zombie(2);
		Zombie other = zombie(-3);
		Zombie far = zombie(20);

		assertEquals(SpellCastState.NORMAL, spell("test-area", Spell.class).hardCast(new SpellData(caster)).state);

		assertEquals(12, near.getHealth(), 0.001);
		assertEquals(12, other.getHealth(), 0.001);
		assertEquals(10, far.getHealth(), 0.001, "outside the radius");
		assertEquals(20, caster.getHealth(), 0.001, "players are not mobs");
	}

	@Test
	void areaEffectStopsAtMaxTargets() {
		Zombie first = zombie(2);
		Zombie second = zombie(-3);

		spell("test-area-limited", Spell.class).hardCast(new SpellData(caster));

		assertEquals(22, first.getHealth() + second.getHealth(), 0.001, "only one healed");
	}

	@Test
	void chainBouncesToNearbyTargets() {
		// bounces is the number of targets, the first one included.
		Zombie first = zombie(2);
		Zombie second = zombie(5);
		Zombie third = zombie(8);
		Zombie tooFar = zombie(20);

		castAt("test-chain", first);
		server.getScheduler().performTicks(5);

		assertEquals(12, first.getHealth(), 0.001);
		assertEquals(12, second.getHealth(), 0.001);
		assertEquals(12, third.getHealth(), 0.001);
		assertEquals(10, tooFar.getHealth(), 0.001);
	}

	@Test
	void loopCastsItsSpellsForItsIterations() {
		Zombie zombie = zombie(2);

		castAt("test-loop", zombie);
		server.getScheduler().performTicks(30);

		assertEquals(16, zombie.getHealth(), 0.001);
		assertFalse(spell("test-loop", LoopSpell.class).isActive(zombie));
	}

	@Test
	void dotDamagesOverItsDuration() {
		Zombie zombie = zombie(2);
		DotSpell dot = spell("test-dot", DotSpell.class);

		castAt("test-dot", zombie);
		assertTrue(dot.isActive(zombie));
		server.getScheduler().performTicks(15);

		assertTrue(zombie.getHealth() < 10, "damaged: " + zombie.getHealth());
		assertFalse(dot.isActive(zombie), "ended");
	}

}
