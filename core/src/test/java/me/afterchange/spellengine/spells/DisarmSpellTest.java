package me.afterchange.spellengine.spells;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.targeted.DisarmSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@code DisarmSpell} with {@code dont-drop}: the item taken from the target's hand always comes back, even when the
 * spell is unloaded or the target leaves before the end.
 */
class DisarmSpellTest extends SpellEngineTestBase {

	private PlayerMock caster;
	private PlayerMock target;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-disarm:
			    spell-class: ".targeted.DisarmSpell"
			    dont-drop: true
			    disarm-duration: 40
			""");
		caster = addCaster();
		target = server.addPlayer();
		target.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
	}

	private void disarm() {
		spell("test-disarm", DisarmSpell.class).castAtEntity(new SpellData(caster, target, 1f));
		assertEquals(Material.AIR, target.getInventory().getItemInMainHand().getType());
	}

	@Test
	void theItemComesBackAtTheEnd() {
		disarm();

		server.getScheduler().performTicks(39);
		assertEquals(Material.AIR, target.getInventory().getItemInMainHand().getType());

		server.getScheduler().performTicks(1);
		assertEquals(Material.DIAMOND_SWORD, target.getInventory().getItemInMainHand().getType());
	}

	@Test
	void theItemComesBackWhenSpellEngineReloads() {
		disarm();

		reload();

		assertEquals(Material.DIAMOND_SWORD, target.getInventory().getItemInMainHand().getType());
	}

	@Test
	void theItemComesBackBeforeTheTargetLeaves() {
		disarm();

		target.disconnect();

		assertEquals(Material.DIAMOND_SWORD, target.getInventory().getItemInMainHand().getType());
	}

	@Test
	void theItemComesBackOnlyOnce() {
		disarm();
		reload();
		target.getInventory().setItemInMainHand(null);

		server.getScheduler().performTicks(60);

		assertFalse(target.getInventory().contains(Material.DIAMOND_SWORD), "not given a second time by the old task");
	}

}
