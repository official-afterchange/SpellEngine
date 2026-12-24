package me.afterchange.spellengine.placeholders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The values given to PlaceholderAPI.
 */
class SpellPlaceholdersTest extends SpellEngineTestBase {

	private PlayerMock player;

	@BeforeEach
	void loadTestSpells() {
		loadSpells("""
			variables:
			    test_points:
			        type: player
			        default: 2.345
			    test_title:
			        type: playerstring
			        default-value: Novice
			    test_total:
			        type: global
			        default: 7
			test_cd:
			    spell-class: ".buff.DummySpell"
			    name: "<red>Test Cooldown"
			    cooldown: 10
			test_charges:
			    spell-class: ".buff.DummySpell"
			    cooldown: 10
			    charges: 3
			test_buff:
			    spell-class: ".buff.DummySpell"
			    duration: 60
			""");
		player = server.addPlayer();
	}

	private String get(String params) {
		return SpellPlaceholders.resolve(player, params);
	}

	@Test
	void mana() {
		var mana = SpellEngine.services().getManaHandler();
		mana.setMaxMana(player, 200);
		mana.setMana(player, 50, ManaChangeReason.OTHER);

		assertEquals("50", get("mana"));
		assertEquals("200", get("mana_max"));
		assertEquals("25", get("mana_percent"));
		assertEquals(String.valueOf(mana.getRegenAmount(player)), get("mana_regen"));
	}

	@Test
	void cooldowns() {
		assertEquals("0", get("cooldown_test_cd"));

		Spell spell = spell("test_cd", Spell.class);
		spell.setCooldown(player, 9.5f);

		assertTrue(get("cooldown_test_cd").matches("9\\.[45]"), get("cooldown_test_cd"));
		assertEquals("10", get("cooldown_test_cd,0"), "rounded up");
		assertTrue(get("cooldown_test_cd,3").matches("9\\.\\d{3}"));
	}

	@Test
	void charges() {
		Spell spell = spell("test_charges", Spell.class);
		assertEquals("3", get("charges_test_charges"));

		spell.setCooldown(player, new SpellData(player));

		assertEquals("2", get("charges_test_charges"));
		assertEquals("3", get("charges_max_test_charges"));
		assertEquals("0", get("cooldown_test_charges"), "still has charges");
	}

	@Test
	void selectedSpell() {
		assertEquals("", get("selected_spell"));
		assertEquals("", get("selected_spell_cooldown"));

		Spell spell = spell("test_cd", Spell.class);
		ItemStack item = new ItemStack(Material.STICK);
		var spellbook = SpellEngine.services().getSpellbook(player);
		spellbook.removeAllSpells();
		spellbook.addSpell(spell, new CastItem(item));
		player.getInventory().setItemInMainHand(item);
		spellbook.nextSpell(item);

		assertEquals("Test Cooldown", get("selected_spell"), "without the tags");
		assertEquals("0", get("selected_spell_cooldown"));
		spell.setCooldown(player, 5);
		assertEquals("5", get("selected_spell_cooldown,0"));
	}

	@Test
	void knownSpells() {
		Spell spell = spell("test_cd", Spell.class);
		var spellbook = SpellEngine.services().getSpellbook(player);
		spellbook.removeAllSpells();
		assertEquals("no", get("has_spell_test_cd"));

		spellbook.addSpell(spell);
		assertEquals("yes", get("has_spell_test_cd"));
	}

	@Test
	void buffs() {
		assertEquals("no", get("buff_active_test_buff"));
		assertEquals("0", get("buff_time_test_buff"));

		spell("test_buff", Spell.class).cast(new SpellData(player));

		assertEquals("yes", get("buff_active_test_buff"));
		assertEquals("60", get("buff_time_test_buff,0"));
	}

	@Test
	void variables() {
		assertEquals("2.345", get("variable_test_points"));
		assertEquals("2.35", get("variable_test_points,2"));
		assertEquals("Novice", get("variable_test_title"));
		assertEquals("7", get("variable_test_total,0"));
	}

	@Test
	void withoutPlayer() {
		assertEquals("7", SpellPlaceholders.resolve(null, "variable_test_total,0"));
		assertEquals("", SpellPlaceholders.resolve(null, "variable_test_points"));
		assertEquals("", SpellPlaceholders.resolve(null, "mana"));
	}

	@Test
	void mistakesAreLeftAsWritten() {
		assertNull(get("nothing"));
		assertNull(get("cooldown_no_such_spell"));
		assertNull(get("cooldown_test_cd,x"));
		assertNull(get("cooldown_test_cd,12"));
		assertNull(get("variable_no_such_variable"));
	}

	@Test
	void emptyWhileNotLoaded() {
		plugin.unload();
		assertEquals("", get("mana"));
		plugin.load();
	}

}
