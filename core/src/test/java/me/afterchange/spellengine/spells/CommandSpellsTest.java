package me.afterchange.spellengine.spells;

import java.io.File;
import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.player.PlayerInteractEvent;

import io.papermc.paper.event.player.PlayerArmSwingEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Command spells: bind, unbind, help, tome, imbue, keybind, spellbook and item serialization.
 */
class CommandSpellsTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private Spell food;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			    food: 2
			    description: "Feeds you"
			    str-cost: "nothing"
			test-helper:
			    spell-class: ".instant.FoodSpell"
			    helper-spell: true
			test-bind:
			    spell-class: ".command.BindSpell"
			test-unbind:
			    spell-class: ".command.UnbindSpell"
			test-help:
			    spell-class: ".command.HelpSpell"
			test-tome:
			    spell-class: ".command.TomeSpell"
			test-imbue:
			    spell-class: ".command.ImbueSpell"
			    allowed-items: [stick]
			    default-uses: 1
			test-keybind:
			    spell-class: ".command.KeybindSpell"
			test-spellbook:
			    spell-class: ".command.SpellbookSpell"
			test-serialize:
			    spell-class: ".command.ItemSerializeSpell"
			    file-name: test-items
			""");

		caster = addCaster();
		caster.setFoodLevel(0);
		food = spell("test-food", Spell.class);
		SpellEngine.services().getSpellbook(caster).addSpell(food);
	}

	private void cast(String name, String... args) {
		cast(caster, name, args);
	}

	private void cast(PlayerMock player, String name, String... args) {
		spell(name, Spell.class).hardCast(new SpellData(player, 1f, args));
	}

	private List<String> messages(PlayerMock player) {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = player.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

	private void hold(Material material) {
		caster.getInventory().setItemInMainHand(new ItemStack(material));
	}

	@Test
	void bindBindsAKnownSpellToTheHeldItem() {
		hold(Material.STICK);
		cast("test-bind", "test-food");

		Spellbook spellbook = SpellEngine.services().getSpellbook(caster);
		assertTrue(spellbook.getItemSpells().get(new CastItem(new ItemStack(Material.STICK))).contains(food));
	}

	@Test
	void bindRefusesUnknownHelperSpellsAndEmptyHands() {
		hold(Material.STICK);
		cast("test-bind", "nothing");
		cast("test-bind", "test-helper");
		hold(Material.AIR);
		cast("test-bind", "test-food");

		assertEquals(List.of(
			"You do not know a spell by that name.",
			"You do not know a spell by that name.",
			"That spell cannot be bound to that item."
		), messages(caster));
	}

	@Test
	void unbindRemovesTheBinding() {
		hold(Material.STICK);
		cast("test-bind", "test-food");
		CastItem stick = new CastItem(new ItemStack(Material.STICK));

		cast("test-unbind", "test-food");

		List<Spell> bound = SpellEngine.services().getSpellbook(caster).getItemSpells().get(stick);
		assertTrue(bound == null || !bound.contains(food));
	}

	@Test
	void unbindAllClearsTheItem() {
		hold(Material.STICK);
		cast("test-bind", "test-food");
		messages(caster);

		cast("test-unbind", "*");

		List<Spell> bound = SpellEngine.services().getSpellbook(caster).getItemSpells().get(new CastItem(new ItemStack(Material.STICK)));
		assertTrue(bound == null || bound.isEmpty());
		assertEquals(List.of("All spells from your item were cleared."), messages(caster));
	}

	@Test
	void helpDescribesAKnownSpell() {
		cast("test-help", "test-food");

		assertEquals(List.of("test-food - Feeds you", "Cost: nothing"), messages(caster));
	}

	@Test
	void helpRefusesUnknownSpells() {
		cast("test-help", "nothing");

		assertEquals(List.of("You do not know a spell by that name."), messages(caster));
	}

	@Test
	void aTomeTeachesItsSpellToItsReader() {
		hold(Material.WRITTEN_BOOK);
		cast("test-tome", "test-food");
		ItemStack tome = caster.getInventory().getItemInMainHand();

		PlayerMock reader = addCaster();
		reader.getInventory().setItemInMainHand(tome);
		new PlayerInteractEvent(reader, Action.RIGHT_CLICK_AIR, tome, null, BlockFace.SELF).callEvent();

		assertTrue(SpellEngine.services().getSpellbook(reader).hasSpell(food));
	}

	@Test
	void tomeNeedsABook() {
		hold(Material.STICK);
		cast("test-tome", "test-food");

		assertEquals(List.of("You must be holding a written book."), messages(caster));
	}

	@Test
	void anImbuedItemCastsItsSpellOnClick() {
		hold(Material.STICK);
		cast("test-imbue", "test-food");
		ItemStack wand = caster.getInventory().getItemInMainHand();

		new PlayerInteractEvent(caster, Action.LEFT_CLICK_AIR, wand, null, BlockFace.SELF).callEvent();

		assertEquals(2, caster.getFoodLevel());
	}

	@Test
	void imbueRefusesOtherItems() {
		hold(Material.DIAMOND);
		cast("test-imbue", "test-food");

		assertEquals(List.of("You can't imbue that item."), messages(caster));
	}

	@Test
	void aKeybindCastsItsSpellOnSwing() {
		caster.getInventory().setHeldItemSlot(3);
		hold(Material.AIR);
		cast("test-keybind", "test-food");

		new PlayerArmSwingEvent(caster, EquipmentSlot.HAND).callEvent();

		assertEquals(2, caster.getFoodLevel());
	}

	@Test
	void spellbookNeedsAKnownSpell() {
		cast("test-spellbook");
		cast("test-spellbook", "nothing");
		cast("test-spellbook", "test-helper");

		assertEquals(List.of(
			"Usage: /cast spellbook <spell> [uses]",
			"You do not know a spell by that name.",
			"You can't create a spellbook with that spell."
		), messages(caster));
	}

	@Test
	void itemSerializeSavesTheHeldItem() {
		hold(Material.DIAMOND);
		cast("test-serialize");
		server.getScheduler().waitAsyncTasksFinished();
		server.getScheduler().performOneTick();

		assertEquals(List.of("Saved 1 item(s) to test-items.yml."), messages(caster));
		assertTrue(findFile(plugin.getDataFolder(), "test-items.yml"));
	}

	private static boolean findFile(File folder, String name) {
		File[] files = folder.listFiles();
		if (files == null) return false;
		for (File file : files) {
			if (file.isDirectory() && findFile(file, name)) return true;
			if (file.getName().equals(name)) return true;
		}
		return false;
	}

	@Test
	void itemSerializeNeedsAnItem() {
		hold(Material.AIR);
		cast("test-serialize");

		assertEquals(List.of("You must be holding an item in your hand."), messages(caster));
	}

}
