package me.afterchange.spellengine.spells;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

import io.papermc.paper.event.player.PlayerArmSwingEvent;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.command.SpellBarSpell;

import static org.junit.jupiter.api.Assertions.*;

class SpellBarSpellTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private SpellBarSpell bar;
	private Spell food;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			test-bar:
			    spell-class: ".command.SpellBarSpell"
			test-swap-bar:
			    spell-class: ".command.SpellBarSpell"
			    toggle-with-swap-hands: true
			""");

		caster = addCaster();
		caster.setFoodLevel(0);
		bar = spell("test-bar", SpellBarSpell.class);
		food = spell("test-food", Spell.class);

		Spellbook spellbook = SpellEngine.getSpellbook(caster);
		spellbook.addSpell(bar);
		spellbook.addSpell(food);
		spellbook.addSpell(spell("test-swap-bar", Spell.class));
	}

	private void rightClickWith(ItemStack item) {
		new PlayerInteractEvent(caster, Action.RIGHT_CLICK_AIR, item, null, BlockFace.SELF).callEvent();
	}

	private void enableBar() {
		caster.getInventory().setItemInMainHand(bar.getToggleItem());
		rightClickWith(bar.getToggleItem());
		assertTrue(SpellBarSpell.isActive(caster));
	}

	private void click(InventoryView view, int slot) {
		new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, slot, ClickType.LEFT, InventoryAction.PICKUP_ALL).callEvent();
	}

	@Test
	void theToggleItemEnablesTheBarOnTheFirstSlot() {
		caster.getInventory().setHeldItemSlot(4);
		enableBar();

		assertEquals(0, caster.getInventory().getHeldItemSlot());
	}

	@Test
	void aLeftClickCastsTheHeldSpell() {
		bar.setAssignedSpell(caster, 2, food);
		enableBar();

		caster.getInventory().setHeldItemSlot(2);
		new PlayerInteractEvent(caster, Action.LEFT_CLICK_AIR, null, null, BlockFace.SELF).callEvent();

		assertEquals(2, caster.getFoodLevel());
	}

	@Test
	void theHiddenItemsCannotBeUsed() {
		enableBar();
		caster.getInventory().setHeldItemSlot(3);

		PlayerInteractEvent event = new PlayerInteractEvent(caster, Action.RIGHT_CLICK_AIR, new ItemStack(Material.BOW), null, BlockFace.SELF);
		event.callEvent();

		assertEquals(Event.Result.DENY, event.useItemInHand());
	}

	@Test
	void aClickOnTheToggleSlotRestoresTheHotbar() {
		caster.getInventory().setHeldItemSlot(6);
		enableBar();

		// Past the toggle debounce.
		server.getScheduler().performTicks(5);

		new PlayerArmSwingEvent(caster, EquipmentSlot.HAND).callEvent();

		assertFalse(SpellBarSpell.isActive(caster));
		assertEquals(6, caster.getInventory().getHeldItemSlot());
	}

	@Test
	void unknownSpellsAreNotCast() {
		bar.setAssignedSpell(caster, 1, food);
		SpellEngine.getSpellbook(caster).removeSpell(food);

		assertNull(bar.getAssignedSpell(caster, 1));
	}

	@Test
	void swapHandsTogglesWhenEnabled() {
		new PlayerSwapHandItemsEvent(caster, new ItemStack(Material.AIR), new ItemStack(Material.AIR)).callEvent();

		assertTrue(SpellBarSpell.isActive(caster));
	}

	@Test
	void assignmentsAreSavedPerPlayer() {
		bar.setAssignedSpell(caster, 3, food);
		assertTrue(new File(plugin.getDataFolder(), "spellbar/" + caster.getUniqueId() + ".yml").exists());

		reload();
		bar = spell("test-bar", SpellBarSpell.class);

		assertEquals("test-food", bar.getAssignedSpell(caster, 3).getInternalName());
	}

	@Test
	void theMenuAssignsTheSelectedSpell() {
		bar.hardCast(new SpellData(caster));
		InventoryView view = caster.getOpenInventory();

		int foodIndex = -1;
		for (int slot = 0; slot < 36; slot++) {
			ItemStack item = view.getTopInventory().getItem(slot);
			if (item != null && item.getType() == Material.REDSTONE && item.getItemMeta().hasItemName()
				&& PlainTextComponentSerializer.plainText().serialize(item.getItemMeta().itemName()).equals("test-food")) foodIndex = slot;
		}
		assertNotEquals(-1, foodIndex);

		click(view, foodIndex);
		click(view, 45 + 4);

		assertEquals(food, bar.getAssignedSpell(caster, 4));
	}

}
