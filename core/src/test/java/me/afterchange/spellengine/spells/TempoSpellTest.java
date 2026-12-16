package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.attribute.Attribute;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.attribute.AttributeInstanceMock;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.targeted.TempoSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@code TempoSpell}: movement, same-height jumps and attack speed slowed down or sped up for a while, then back
 * to normal.
 */
class TempoSpellTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private PlayerMock target;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-slow:
			    spell-class: ".targeted.TempoSpell"
			    duration: 20
			    speed-multiplier: 0.4
			    jump-multiplier: 0.5
			test-fast:
			    spell-class: ".targeted.TempoSpell"
			    duration: 20
			    speed-multiplier: 2
			    jump-multiplier: 1.5
			test-no-jump:
			    spell-class: ".targeted.TempoSpell"
			    duration: 20
			    speed-multiplier: 1
			    jump-multiplier: 0
			test-slow-attacks:
			    spell-class: ".targeted.TempoSpell"
			    duration: 20
			    speed-multiplier: 1
			    jump-multiplier: 1
			    attack-speed-multiplier: 0.5
			test-fast-attacks:
			    spell-class: ".targeted.TempoSpell"
			    duration: 20
			    speed-multiplier: 1
			    jump-multiplier: 1
			    attack-speed-multiplier: 2
			""");
		caster = addCaster();
		target = new JumpingPlayer(server);
		server.addPlayer(target);
	}

	/**
	 * MockBukkit's players only have health and movement speed: this one also jumps, falls and attacks, with vanilla
	 * values.
	 */
	private static class JumpingPlayer extends PlayerMock {

		JumpingPlayer(ServerMock server) {
			super(server, "target");
			attributes.put(Attribute.JUMP_STRENGTH, new AttributeInstanceMock(Attribute.JUMP_STRENGTH, 0.42));
			attributes.put(Attribute.GRAVITY, new AttributeInstanceMock(Attribute.GRAVITY, 0.08));
			attributes.put(Attribute.ATTACK_SPEED, new AttributeInstanceMock(Attribute.ATTACK_SPEED, 4));
		}

	}

	private double value(Attribute attribute) {
		return target.getAttribute(attribute).getValue();
	}

	private double base(Attribute attribute) {
		return target.getAttribute(attribute).getBaseValue();
	}

	@Test
	void slowsDownThenEnds() {
		TempoSpell slow = spell("test-slow", TempoSpell.class);
		slow.castAtEntity(new SpellData(caster, target, 1f));

		assertTrue(slow.isChanged(target));
		assertEquals(base(Attribute.MOVEMENT_SPEED) * 0.4, value(Attribute.MOVEMENT_SPEED), 1e-9);
		assertEquals(base(Attribute.JUMP_STRENGTH) * 0.5, value(Attribute.JUMP_STRENGTH), 1e-9);
		// Same height: gravity times the square of the jump multiplier.
		assertEquals(base(Attribute.GRAVITY) * 0.25, value(Attribute.GRAVITY), 1e-9);

		server.getScheduler().performTicks(20);
		assertFalse(slow.isChanged(target));
		assertEquals(base(Attribute.MOVEMENT_SPEED), value(Attribute.MOVEMENT_SPEED), 1e-9);
		assertEquals(base(Attribute.JUMP_STRENGTH), value(Attribute.JUMP_STRENGTH), 1e-9);
		assertEquals(base(Attribute.GRAVITY), value(Attribute.GRAVITY), 1e-9);
	}

	@Test
	void speedsUp() {
		spell("test-fast", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.MOVEMENT_SPEED) * 2, value(Attribute.MOVEMENT_SPEED), 1e-9);
		assertEquals(base(Attribute.JUMP_STRENGTH) * 1.5, value(Attribute.JUMP_STRENGTH), 1e-9);
		assertEquals(base(Attribute.GRAVITY) * 2.25, value(Attribute.GRAVITY), 1e-9);
	}

	@Test
	void noJumpKeepsGravity() {
		spell("test-no-jump", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(0, value(Attribute.JUMP_STRENGTH), 1e-9);
		assertEquals(base(Attribute.GRAVITY), value(Attribute.GRAVITY), 1e-9, "the target would float");
	}

	@Test
	void attackSpeedIsUnchangedByDefault() {
		spell("test-slow", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.ATTACK_SPEED), value(Attribute.ATTACK_SPEED), 1e-9);
	}

	@Test
	void slowsDownAttacksThenEnds() {
		TempoSpell slow = spell("test-slow-attacks", TempoSpell.class);
		slow.castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.ATTACK_SPEED) * 0.5, value(Attribute.ATTACK_SPEED), 1e-9);
		assertEquals(base(Attribute.MOVEMENT_SPEED), value(Attribute.MOVEMENT_SPEED), 1e-9);

		server.getScheduler().performTicks(20);
		assertFalse(slow.isChanged(target));
		assertEquals(base(Attribute.ATTACK_SPEED), value(Attribute.ATTACK_SPEED), 1e-9);
	}

	@Test
	void speedsUpAttacks() {
		spell("test-fast-attacks", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.ATTACK_SPEED) * 2, value(Attribute.ATTACK_SPEED), 1e-9);
	}

	@Test
	void castingAgainReplacesInsteadOfStacking() {
		TempoSpell slow = spell("test-slow", TempoSpell.class);
		slow.castAtEntity(new SpellData(caster, target, 1f));
		server.getScheduler().performTicks(10);
		slow.castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.MOVEMENT_SPEED) * 0.4, value(Attribute.MOVEMENT_SPEED), 1e-9);

		// Starts over: still active when the first cast would have ended.
		server.getScheduler().performTicks(15);
		assertTrue(slow.isChanged(target));
	}

	@Test
	void differentTempoSpellsMultiply() {
		spell("test-slow", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));
		spell("test-fast", TempoSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		assertEquals(base(Attribute.MOVEMENT_SPEED) * 0.4 * 2, value(Attribute.MOVEMENT_SPEED), 1e-9);
	}

	@Test
	void quittingEndsIt() {
		TempoSpell slow = spell("test-slow", TempoSpell.class);
		slow.castAtEntity(new SpellData(caster, target, 1f));

		target.disconnect();
		assertFalse(slow.isChanged(target));
		assertEquals(base(Attribute.MOVEMENT_SPEED), value(Attribute.MOVEMENT_SPEED), 1e-9);
	}

}
