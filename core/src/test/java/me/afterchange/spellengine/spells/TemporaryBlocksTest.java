package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.buff.MinionSpell;
import me.afterchange.spellengine.spells.targeted.LevitateSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What a spell adds for a while gives nothing, leaves nothing behind, and takes nothing of the players with it.
 */
class TemporaryBlocksTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private PlayerMock caster;
	private World world;
	private Block spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-carpet:
			    spell-class: ".targeted.CarpetSpell"
			    block: red_carpet
			    radius: 0
			    remove-on-touch: false
			    check-plugins: false
			test-bomb:
			    spell-class: ".targeted.BombSpell"
			    block: gold_block
			    check-plugins: false
			test-minion:
			    spell-class: ".buff.MinionSpell"
			    mob-chances: [zombie 100]
			test-levitate:
			    spell-class: ".targeted.LevitateSpell"
			    duration: 2000
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 3; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		spot = world.getBlockAt(0, Y, 0);
	}

	private void place(String spell) {
		((TargetedLocationSpell) spell(spell, Spell.class)).castAtLocation(new SpellData(caster).location(spot.getLocation()));
	}

	private BlockBreakEvent breakSpot() {
		BlockBreakEvent event = new BlockBreakEvent(spot, caster);
		event.callEvent();
		spot.setType(Material.AIR);
		return event;
	}

	@ParameterizedTest
	@CsvSource({"test-carpet, RED_CARPET", "test-bomb, GOLD_BLOCK"})
	void aTemporaryBlockDropsNothing(String spell, Material material) {
		place(spell);
		assertEquals(material, spot.getType());

		assertFalse(breakSpot().isDropItems());
	}

	@ParameterizedTest
	@CsvSource({"test-carpet, CHEST", "test-carpet, RED_CARPET", "test-bomb, CHEST", "test-bomb, GOLD_BLOCK"})
	void theBlockPlacedInsteadStaysAndDrops(String spell, Material material) {
		place(spell);
		breakSpot();
		spot.setType(material);

		BlockBreakEvent event = new BlockBreakEvent(spot, caster);
		reload();
		assertEquals(material, spot.getType(), "the reload only removes the block of the spell");

		event.callEvent();
		assertTrue(event.isDropItems());
	}

	@ParameterizedTest
	@CsvSource({"test-carpet", "test-bomb"})
	void theTemporaryBlockLeavesWithTheSpell(String spell) {
		place(spell);
		reload();
		assertEquals(Material.AIR, spot.getType());
	}

	@ParameterizedTest
	@CsvSource({"test-carpet", "test-bomb"})
	void aPistonDoesNotMoveATemporaryBlock(String spell) {
		Block piston = world.getBlockAt(-1, Y, 0);
		assertTrue(new BlockPistonExtendEvent(piston, new ArrayList<>(List.of(spot)), BlockFace.EAST).callEvent());

		place(spell);
		assertFalse(new BlockPistonExtendEvent(piston, new ArrayList<>(List.of(spot)), BlockFace.EAST).callEvent());
	}

	@Test
	void theMinionOfAnOfflinePlayerLeavesWithTheSpell() {
		MinionSpell spell = spell("test-minion", MinionSpell.class);
		assertEquals(PostCastAction.HANDLE_NORMALLY, spell.castAtEntity(new SpellData(caster, caster)).action());
		Mob minion = spell.getMinions().get(caster.getUniqueId());
		assertFalse(minion.isPersistent());

		caster.disconnect();
		reload();
		assertFalse(minion.isValid());
	}

	@Test
	void levitationEndsWhenTheCasterLeaves() {
		Zombie target = (Zombie) world.spawnEntity(new Location(world, 0.5, Y, 2.5), EntityType.ZOMBIE);
		var spell = spell("test-levitate", LevitateSpell.class);
		assertEquals(PostCastAction.HANDLE_NORMALLY, spell.castAtEntity(new SpellData(caster, target)).action());
		assertTrue(spell.isLevitating(caster));

		caster.disconnect();
		assertFalse(spell.isLevitating(caster));
	}

}
