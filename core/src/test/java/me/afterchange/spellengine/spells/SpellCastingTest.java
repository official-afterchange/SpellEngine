package me.afterchange.spellengine.spells;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellCastResult;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The cast pipeline shared by every spell: costs, cooldowns and refusals.
 */
class SpellCastingTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private ManaHandler mana;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-mana-cost:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    cost: [mana 30]
			test-item-cost:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    cost: [diamond 2]
			test-cooldown:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    cooldown: 60
			""");

		caster = addCaster();
		mana = SpellEngine.services().getManaHandler();
		assertNotNull(mana, "the default configuration enables the mana system");
		mana.createManaBar(caster);
	}

	@Test
	void manaCostIsPaid() {
		mana.setMana(caster, 100, ManaChangeReason.OTHER);

		SpellCastResult result = cast("test-mana-cost");

		assertEquals(SpellCastState.NORMAL, result.state);
		assertEquals(70, mana.getMana(caster));
	}

	@Test
	void notEnoughManaRefusesTheCast() {
		mana.setMana(caster, 10, ManaChangeReason.OTHER);

		SpellCastResult result = cast("test-mana-cost");

		assertEquals(SpellCastState.MISSING_REAGENTS, result.state);
		assertEquals(10, mana.getMana(caster));
	}

	@Test
	void itemCostIsTakenFromTheInventory() {
		caster.getInventory().addItem(new ItemStack(Material.DIAMOND, 3));

		SpellCastResult result = cast("test-item-cost");

		assertEquals(SpellCastState.NORMAL, result.state);
		assertTrue(caster.getInventory().contains(Material.DIAMOND, 1));
		assertFalse(caster.getInventory().contains(Material.DIAMOND, 2));
	}

	@Test
	void missingItemsRefuseTheCastAndKeepTheInventory() {
		caster.getInventory().addItem(new ItemStack(Material.DIAMOND, 1));

		SpellCastResult result = cast("test-item-cost");

		assertEquals(SpellCastState.MISSING_REAGENTS, result.state);
		assertTrue(caster.getInventory().contains(Material.DIAMOND, 1));
	}

	@Test
	void cooldownRefusesTheNextCast() {
		Spell spell = spell("test-cooldown", Spell.class);

		assertEquals(SpellCastState.NORMAL, cast("test-cooldown").state);
		assertTrue(spell.onCooldown(caster));
		assertEquals(SpellCastState.ON_COOLDOWN, cast("test-cooldown").state);

		spell.setCooldown(caster, 0);
		assertFalse(spell.onCooldown(caster));
		assertEquals(SpellCastState.NORMAL, cast("test-cooldown").state);
	}

	@Test
	void castPermissionIsRequired() {
		PlayerMock player = server.addPlayer();
		player.addAttachment(plugin, "spellengine.cast.test-cooldown", false);

		assertEquals(SpellCastState.CANT_CAST, spell("test-cooldown", Spell.class).hardCast(new SpellData(player)).state);
	}

	private SpellCastResult cast(String spellName) {
		return spell(spellName, Spell.class).hardCast(new SpellData(caster));
	}

}
