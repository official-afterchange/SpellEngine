package me.afterchange.spellengine;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Cooldowns per caster, charges, server-cooldown and shared-cooldowns.
 */
class SpellCooldownsTest extends SpellEngineTestBase {

	@Test
	void aCooldownIsPerCaster() {
		loadSpells("""
			test-cd:
			    spell-class: ".buff.DummySpell"
			    cooldown: 10
			""");
		Spell spell = spell("test-cd", Spell.class);
		PlayerMock first = server.addPlayer();
		PlayerMock second = server.addPlayer();

		spell.setCooldown(first, new SpellData(first));

		assertTrue(spell.onCooldown(first));
		assertFalse(spell.onCooldown(second));
		assertTrue(spell.getCooldown(first) > 9);

		spell.setCooldown(first, 0);
		assertFalse(spell.onCooldown(first), "a cooldown of 0 clears it");
	}

	@Test
	void chargesAreUsedBeforeTheCooldown() {
		loadSpells("""
			test-charges:
			    spell-class: ".buff.DummySpell"
			    cooldown: 10
			    charges: 2
			""");
		Spell spell = spell("test-charges", Spell.class);
		PlayerMock caster = server.addPlayer();

		spell.setCooldown(caster, new SpellData(caster));
		assertFalse(spell.onCooldown(caster), "one charge left");
		assertEquals(1, spell.getCharges(caster));

		spell.setCooldown(caster, new SpellData(caster));
		assertTrue(spell.onCooldown(caster), "no charge left");
		assertEquals(2, spell.getCharges(caster));
	}

	@Test
	void aServerCooldownAppliesToEveryone() {
		loadSpells("""
			test-server-cd:
			    spell-class: ".buff.DummySpell"
			    server-cooldown: 10
			""");
		Spell spell = spell("test-server-cd", Spell.class);
		PlayerMock first = server.addPlayer();
		PlayerMock second = server.addPlayer();

		spell.setCooldown(first, new SpellData(first));

		assertTrue(spell.onCooldown(second));
	}

	@Test
	void aSharedCooldownStartsOnTheOtherSpell() {
		loadSpells("""
			test-main:
			    spell-class: ".buff.DummySpell"
			    cooldown: 10
			    shared-cooldowns:
			        - test-other 5
			test-other:
			    spell-class: ".buff.DummySpell"
			""");
		Spell main = spell("test-main", Spell.class);
		Spell other = spell("test-other", Spell.class);
		PlayerMock caster = server.addPlayer();

		main.setCooldown(caster, new SpellData(caster));

		assertTrue(other.onCooldown(caster));
		assertTrue(other.getCooldown(caster) <= 5);
	}

}
