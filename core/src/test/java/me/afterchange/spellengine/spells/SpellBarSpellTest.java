package me.afterchange.spellengine.spells;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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
import me.afterchange.spellengine.SpellEngineServices;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.events.SpellBarIconEvent;
import me.afterchange.spellengine.volatilecode.HotbarOverride;
import me.afterchange.spellengine.volatilecode.VolatileCodeDisabled;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;
import me.afterchange.spellengine.events.SpellBarToggleEvent;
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
			test-held-bar:
			    spell-class: ".command.SpellBarSpell"
			    show-held-item: true
			    menu-toggle-item: false
			""");

		caster = addCaster();
		caster.setFoodLevel(0);
		bar = spell("test-bar", SpellBarSpell.class);
		food = spell("test-food", Spell.class);

		Spellbook spellbook = SpellEngine.services().getSpellbook(caster);
		spellbook.addSpell(bar);
		spellbook.addSpell(food);
		spellbook.addSpell(spell("test-swap-bar", Spell.class));
		spellbook.addSpell(spell("test-held-bar", Spell.class));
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
		SpellEngine.services().getSpellbook(caster).removeSpell(food);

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

	@Test
	void theApiOpensAndClosesTheBar() {
		caster.getInventory().setHeldItemSlot(5);

		assertTrue(bar.open(caster));
		assertTrue(bar.isOpenFor(caster));
		assertFalse(bar.open(caster));

		assertTrue(bar.close(caster));
		assertFalse(bar.isOpenFor(caster));
		assertEquals(5, caster.getInventory().getHeldItemSlot());
	}

	@Test
	void theApiToggleIsDebounced() {
		assertTrue(bar.toggle(caster));
		assertFalse(bar.toggle(caster));
		assertTrue(SpellBarSpell.isActive(caster));

		server.getScheduler().performTicks(5);

		assertTrue(bar.toggle(caster));
		assertFalse(SpellBarSpell.isActive(caster));
	}

	@Test
	void theApiNeedsTheSpell() {
		SpellEngine.services().getSpellbook(caster).removeSpell(bar);

		assertFalse(bar.open(caster));
		assertFalse(bar.toggle(caster));
		assertFalse(SpellBarSpell.isActive(caster));
	}

	@Test
	void aCancelledToggleEventKeepsTheBarAsItIs() {
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onToggle(SpellBarToggleEvent event) {
				if (event.isOpening() && event.getCause() != SpellBarToggleEvent.Cause.API) event.setCancelled(true);
			}
		}, plugin);

		caster.getInventory().setItemInMainHand(bar.getToggleItem());
		rightClickWith(bar.getToggleItem());
		assertFalse(SpellBarSpell.isActive(caster));

		bar.hardCast(new SpellData(caster, 1f, new String[] {"toggle"}));
		assertFalse(SpellBarSpell.isActive(caster));

		assertTrue(bar.open(caster));

		server.getScheduler().performTicks(5);
		new PlayerArmSwingEvent(caster, EquipmentSlot.HAND).callEvent();
		assertFalse(SpellBarSpell.isActive(caster));
	}

	@Test
	void theToggleEventTellsTheCause() {
		SpellBarToggleEvent[] last = new SpellBarToggleEvent[1];
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onToggle(SpellBarToggleEvent event) {
				last[0] = event;
			}
		}, plugin);

		new PlayerSwapHandItemsEvent(caster, new ItemStack(Material.AIR), new ItemStack(Material.AIR)).callEvent();

		assertNotNull(last[0]);
		assertTrue(last[0].isOpening());
		assertEquals(SpellBarToggleEvent.Cause.SWAP_HANDS, last[0].getCause());
		assertEquals("test-swap-bar", last[0].getSpell().getInternalName());
	}

	@Test
	void theMenuCanHideTheToggleItem() {
		SpellBarSpell heldBar = spell("test-held-bar", SpellBarSpell.class);
		heldBar.hardCast(new SpellData(caster));
		InventoryView view = caster.getOpenInventory();

		ItemStack slot = view.getTopInventory().getItem(45);
		assertFalse(heldBar.isToggleItem(slot));

		click(view, 45);
		for (ItemStack item : caster.getInventory().getContents()) assertFalse(heldBar.isToggleItem(item));
	}

	@Test
	void theIconEventTellsTheSlotTheSpellAndTheHeldItem() {
		bar.setAssignedSpell(caster, 3, food);
		java.util.List<SpellBarIconEvent> events = new java.util.ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onIcon(SpellBarIconEvent event) {
				events.add(event);
				event.setIcon(new ItemStack(Material.STICK));
			}
		}, plugin);

		caster.getInventory().setHeldItemSlot(5);
		caster.getInventory().setItem(5, new ItemStack(Material.BLAZE_ROD));
		assertTrue(bar.open(caster));

		assertEquals(1, events.size());
		SpellBarIconEvent event = events.getFirst();
		assertEquals(3, event.getSlot());
		assertEquals(food, event.getSlotSpell());
		assertEquals(bar, event.getSpell());
		assertEquals(Material.BLAZE_ROD, event.getHeldItem().getType());
		assertEquals(Material.STICK, event.getIcon().getType());
	}

	@Test
	void theDefaultSpellIconIsReadable() {
		assertEquals(Material.REDSTONE, bar.getDefaultSpellIcon().getType());
	}

	@Test
	void theHotbarOverrideFollowsTheBar() throws Exception {
		java.util.List<String> calls = new java.util.ArrayList<>();
		ItemStack[][] lastItems = new ItemStack[1][];
		HotbarOverride recorder = new HotbarOverride() {
			@Override
			public void set(org.bukkit.entity.Player player, ItemStack[] items) {
				calls.add("set");
				lastItems[0] = items;
			}

			@Override
			public void clear(org.bukkit.entity.Player player) {
				calls.add("clear");
			}
		};

		java.lang.reflect.Field field = SpellEngineServices.class.getDeclaredField("volatileCodeHandle");
		field.setAccessible(true);
		VolatileCodeHandle previous = (VolatileCodeHandle) field.get(SpellEngine.services());
		field.set(SpellEngine.services(), new VolatileCodeDisabled() {
			@Override
			public HotbarOverride getHotbarOverride() {
				return recorder;
			}
		});

		try {
			bar.setAssignedSpell(caster, 2, food);
			assertTrue(bar.open(caster));

			assertEquals("set", calls.getLast());
			assertEquals(9, lastItems[0].length);
			assertTrue(bar.isToggleItem(lastItems[0][0]));
			assertEquals(Material.REDSTONE, lastItems[0][2].getType());

			assertTrue(bar.close(caster));
			assertEquals("clear", calls.getLast());
		} finally {
			field.set(SpellEngine.services(), previous);
		}
	}

}
