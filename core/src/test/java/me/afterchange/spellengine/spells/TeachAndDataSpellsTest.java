package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TeachSpell cast by a player, and DataSpell, which stores a value read from its target.
 */
class TeachAndDataSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;

	@BeforeEach
	void setUp() {
		loadSpells("""
			variables:
			    air:
			        type: playerstring
			test-food:
			    spell-class: ".instant.FoodSpell"
			test-teach:
			    spell-class: ".command.TeachSpell"
			test-data:
			    spell-class: ".targeted.DataSpell"
			    variable-name: air
			    data-element: air
			""");

		caster = addCaster();
		SpellEngine.services().getSpellbook(caster).addSpell(spell("test-food", Spell.class));
	}

	@Test
	void teachTeachesASpellToTheNamedPlayer() {
		PlayerMock bob = server.addPlayer("Bob");
		PlayerMock bobby = server.addPlayer("Bobby");
		Spell food = spell("test-food", Spell.class);

		spell("test-teach", Spell.class).hardCast(new SpellData(caster, 1f, new String[] {"Bo", "test-food"}));
		assertFalse(SpellEngine.services().getSpellbook(bob).hasSpell(food, false), "Bo matches Bob and Bobby");
		assertFalse(SpellEngine.services().getSpellbook(bobby).hasSpell(food, false));

		spell("test-teach", Spell.class).hardCast(new SpellData(caster, 1f, new String[] {"Bob", "test-food"}));
		assertTrue(SpellEngine.services().getSpellbook(bob).hasSpell(food, false));
	}

	@Test
	void dataStoresAValueReadFromTheTarget() {
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation().add(2, 0, 0), EntityType.ZOMBIE);
		zombie.setRemainingAir(123);

		((TargetedEntitySpell) spell("test-data", Spell.class)).castAtEntity(new SpellData(caster, zombie, 1f, null));

		assertEquals("123", SpellEngine.services().getVariableManager().getStringValue("air", caster));
	}

}
