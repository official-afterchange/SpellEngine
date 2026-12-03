package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.buff.DummySpell;

import static org.junit.jupiter.api.Assertions.*;

class BuffSpellTest extends SpellEngineTestBase {

	private PlayerMock caster;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-buff:
			    spell-class: ".buff.DummySpell"
			    duration: 2
			test-buff-uses:
			    spell-class: ".buff.DummySpell"
			    num-uses: 2
			""");

		caster = addCaster();
	}

	@Test
	void buffEndsAfterItsDuration() {
		DummySpell buff = spell("test-buff", DummySpell.class);

		assertEquals(SpellCastState.NORMAL, buff.hardCast(new SpellData(caster)).state);
		assertTrue(buff.isActiveAndNotExpired(caster));

		server.getScheduler().performTicks(39);
		assertTrue(buff.isActive(caster));

		server.getScheduler().performTicks(1);
		assertFalse(buff.isActive(caster));
	}

	@Test
	void powerScalesTheDuration() {
		DummySpell buff = spell("test-buff", DummySpell.class);

		buff.hardCast(new SpellData(caster, 2f));

		server.getScheduler().performTicks(60);
		assertTrue(buff.isActive(caster));

		server.getScheduler().performTicks(20);
		assertFalse(buff.isActive(caster));
	}

	@Test
	void castingAgainTogglesTheBuffOff() {
		DummySpell buff = spell("test-buff", DummySpell.class);

		buff.hardCast(new SpellData(caster));
		assertTrue(buff.isActive(caster));

		buff.hardCast(new SpellData(caster));
		assertFalse(buff.isActive(caster));
	}

	@Test
	void buffEndsAfterItsUses() {
		DummySpell buff = spell("test-buff-uses", DummySpell.class);

		buff.hardCast(new SpellData(caster));
		buff.addUseAndChargeCost(caster);
		assertTrue(buff.isActive(caster));

		buff.addUseAndChargeCost(caster);
		assertFalse(buff.isActive(caster));
	}

	@Test
	void reloadTurnsBuffsOff() {
		DummySpell buff = spell("test-buff", DummySpell.class);
		buff.hardCast(new SpellData(caster));
		assertTrue(buff.isActive(caster));

		reload();

		assertFalse(buff.isActive(caster));
		assertFalse(spell("test-buff", DummySpell.class).isActive(caster));
	}

}
