package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;

import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.player.PlayerInteractEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.command.TomeSpell;
import me.afterchange.spellengine.spells.targeted.DisarmSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The off hand, and what is left behind, found by the audit of 3.0.0.
 */
class OffHandAndCleanupTest extends SpellEngineTestBase {

	@Test
	void aTomeReadFromTheOffHandIsTheOneConsumed() {
		loadSpells("""
			test-tome:
			    spell-class: ".command.TomeSpell"
			    consume-book: true
			test-learned:
			    spell-class: ".instant.DummySpell"
			""");
		PlayerMock player = server.addPlayer();
		TomeSpell tomeSpell = spell("test-tome", TomeSpell.class);
		Spell learned = spell("test-learned", Spell.class);

		ItemStack tome = tomeSpell.createTome(learned, 1, null, new SpellData(player));
		player.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
		player.getInventory().setItemInOffHand(tome);

		new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, tome, null, BlockFace.SELF, EquipmentSlot.OFF_HAND).callEvent();

		assertTrue(SpellEngine.services().getSpellbook(player).hasSpell(learned));
		assertEquals(Material.DIAMOND_SWORD, player.getInventory().getItemInMainHand().getType(), "the sword in the main hand stays");
		assertTrue(player.getInventory().getItemInOffHand().isEmpty(), "the tome is consumed");
	}

	@Test
	void aDisarmedItemOnlyGoesBackToItsOwner() {
		loadSpells("""
			test-disarm:
			    spell-class: ".targeted.DisarmSpell"
			    disarm-duration: 40
			""");
		PlayerMock caster = addCaster();
		PlayerMock target = server.addPlayer();
		target.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));

		spell("test-disarm", DisarmSpell.class).castAtEntity(new SpellData(caster, target, 1f));

		Item dropped = target.getWorld().getEntitiesByClass(Item.class).iterator().next();
		assertEquals(target.getUniqueId(), dropped.getOwner(), "kept by the item: no map to lose on a reload or a chunk unload");
	}

}
