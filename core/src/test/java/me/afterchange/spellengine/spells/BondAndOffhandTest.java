package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.events.SpellCastEvent;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bonds between casters who are bonded to each other, and the items of the offhand cooldown display.
 */
class BondAndOffhandTest extends SpellEngineTestBase {

	private PlayerMock a;
	private PlayerMock b;
	private PlayerMock c;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-dummy:
			    spell-class: ".instant.DummySpell"
			test-bond:
			    spell-class: ".targeted.MagicBondSpell"
			test-offhand:
			    spell-class: ".OffhandCooldownSpell"
			    item: stone
			    spell: test-dummy
			""");
		a = addCaster();
		b = addCaster();
		c = addCaster();
	}

	private void bond(LivingEntity caster, LivingEntity target) {
		((TargetedEntitySpell) spell("test-bond", Spell.class)).castAtEntity(new SpellData(caster, target));
	}

	private List<LivingEntity> castersOf(LivingEntity caster) {
		List<LivingEntity> casters = new ArrayList<>();
		Listener listener = new Listener() {
			@EventHandler(priority = EventPriority.LOWEST)
			public void onCast(SpellCastEvent event) {
				casters.add(event.getCaster());
				if (casters.size() > 20) event.setCancelled(true);
			}
		};
		Bukkit.getPluginManager().registerEvents(listener, plugin);
		spell("test-dummy", Spell.class).hardCast(new SpellData(caster));
		HandlerList.unregisterAll(listener);
		return casters;
	}

	@Test
	void mutualBondsCastOnceEach() {
		bond(a, b);
		bond(b, a);
		assertEquals(List.of(a, b), castersOf(a));
		assertEquals(List.of(a, b), castersOf(a), "each cast starts over");
		assertEquals(List.of(b, a), castersOf(b));
	}

	@Test
	void bondsFollowEachOther() {
		bond(a, b);
		bond(b, c);
		bond(c, a);
		assertEquals(List.of(a, b, c), castersOf(a));
	}

	@Test
	void everyTargetOfACasterCasts() {
		bond(a, b);
		bond(a, c);
		bond(b, c);
		assertEquals(3, castersOf(a).size(), "c casts once, though bonded to both");
	}

	private void display() {
		spell("test-offhand", Spell.class).cast(new SpellData(a));
		server.getScheduler().performTicks(21);
	}

	@Test
	void theDisplayLeavesTheItemOfThePlayer() {
		a.getInventory().setItemInOffHand(new ItemStack(Material.STONE, 5));
		display();
		assertEquals(new ItemStack(Material.STONE, 5), a.getInventory().getItemInOffHand(), "even one like the display");

		a.getInventory().setItemInOffHand(null);
		server.getScheduler().performTicks(21);
		assertEquals(Material.STONE, a.getInventory().getItemInOffHand().getType(), "shown once the hand is empty");
	}

	@Test
	void theDisplayCannotBeTaken() {
		display();
		ItemStack shown = a.getInventory().getItemInOffHand();
		assertFalse(new PlayerSwapHandItemsEvent(a, shown, ItemStack.empty()).callEvent());
		assertTrue(new PlayerSwapHandItemsEvent(a, new ItemStack(Material.STONE), ItemStack.empty()).callEvent());
	}

	@Test
	void theDisplayGoesWithTheSpellOrThePlayer() {
		display();
		reload();
		assertTrue(a.getInventory().getItemInOffHand().isEmpty(), "after a reload");

		display();
		a.disconnect();
		assertTrue(a.getInventory().getItemInOffHand().isEmpty(), "after a logout");
	}

}
