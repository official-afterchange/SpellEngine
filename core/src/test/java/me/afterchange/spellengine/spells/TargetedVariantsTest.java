package me.afterchange.spellengine.spells;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.NotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import io.papermc.paper.entity.TeleportFlag;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.magicitems.MagicItemData;
import me.afterchange.spellengine.util.magicitems.MagicItemDataParser;

import static org.junit.jupiter.api.Assertions.*;
import static me.afterchange.spellengine.util.magicitems.MagicItemData.MagicItemAttribute.*;

/**
 * The targeted variants of MarkSpell and RecallSpell, WallSpell moved to the targeted package, and other fixes of the
 * same clean-up.
 * <p>
 * cast() finds the entity by ray tracing, which MockBukkit does not implement: the targeted spells are cast at an
 * entity, as a sub-spell would.
 */
class TargetedVariantsTest extends SpellEngineTestBase {

	private World world;
	private PlayerMock caster;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			mark:
			    spell-class: ".instant.MarkSpell"
			    permanent-marks: false
			test-targeted-mark:
			    spell-class: ".targeted.MarkSpell"
			    permanent-marks: false
			test-recall-to-targeted-mark:
			    spell-class: ".instant.RecallSpell"
			    mark-spell: test-targeted-mark
			test-targeted-recall:
			    spell-class: ".targeted.RecallSpell"
			    mark-spell: mark
			test-old-wall:
			    spell-class: ".instant.WallSpell"
			test-wall:
			    spell-class: ".targeted.WallSpell"
			""");
		world = server.addSimpleWorld("variants");
		spot = new Location(world, 0.5, 100, 0.5);
		caster = addCaster();
		caster.teleport(spot);
	}

	@Test
	void theTargetedMarkMarksTheEntityItIsCastAt() {
		Zombie zombie = (Zombie) world.spawnEntity(spot.clone().add(0, 0, 3), EntityType.ZOMBIE);
		var mark = spell("test-targeted-mark", me.afterchange.spellengine.spells.targeted.MarkSpell.class);

		mark.castAtEntity(new SpellData(caster, zombie, 1f, null));
		assertEquals(zombie.getUniqueId(), mark.getEntityMarks().get(caster.getUniqueId()));

		zombie.teleport(spot.clone().add(5, 0, 0));
		assertEquals(5.5, mark.getEffectiveMark(caster).getX(), 0.001, "the mark follows the entity");
	}

	@Test
	void theTargetedMarkIsAMarkSpellForTheOtherSpells() {
		var recall = spell("test-recall-to-targeted-mark", me.afterchange.spellengine.spells.instant.RecallSpell.class);
		assertSame(spell("test-targeted-mark", me.afterchange.spellengine.spells.targeted.MarkSpell.class), recall.getMarkSpell());
	}

	@Test
	void theTargetedRecallBringsTheTargetToTheCastersMark() {
		var mark = spell("mark", me.afterchange.spellengine.spells.instant.MarkSpell.class);
		Location markSpot = spot.clone().add(10, 0, 10);
		mark.castAtLocation(new SpellData(caster, markSpot, 1f, null));

		PlayerMock target = new TeleportingPlayer(server);
		server.addPlayer(target);
		target.teleport(spot.clone().add(0, 0, 3));
		spell("test-targeted-recall", me.afterchange.spellengine.spells.targeted.RecallSpell.class)
			.castAtEntity(new SpellData(caster, target, 1f, null));
		server.getScheduler().performOneTick();

		assertEquals(markSpot.getX(), target.getLocation().getX(), 0.001);
		assertEquals(markSpot.getZ(), target.getLocation().getZ(), 0.001);
		assertEquals(spot.getX(), caster.getLocation().getX(), 0.001, "the caster stays where they are");
	}

	/**
	 * MockBukkit does not implement teleportAsync, which RecallSpell uses: this player teleports at once.
	 */
	private static class TeleportingPlayer extends PlayerMock {

		TeleportingPlayer(ServerMock server) {
			super(server, "target");
		}

		@Override
		public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location location, @NotNull TeleportCause cause, @NotNull TeleportFlag... flags) {
			return CompletableFuture.completedFuture(teleport(location, cause));
		}

	}

	@Test
	void theOldInstantWallStillWorksAsTheTargetedOne() {
		assertInstanceOf(me.afterchange.spellengine.spells.targeted.WallSpell.class,
			spell("test-old-wall", me.afterchange.spellengine.spells.targeted.WallSpell.class));
		assertNotNull(spell("test-wall", me.afterchange.spellengine.spells.targeted.WallSpell.class));
	}

	@Test
	void blockDataInAMagicItemIsNotReadAsADurability() {
		MagicItemData data = assertDoesNotThrow(() -> MagicItemDataParser.parseMagicItemData("oak_stairs{block-data:\"[facing=north]\"}"));
		assertNotNull(data);
		assertTrue(data.hasAttribute(BLOCK_DATA));
		assertFalse(data.hasAttribute(DURABILITY), "block-data used to fall through into durability");
		assertEquals(Material.OAK_STAIRS, ((org.bukkit.block.data.BlockData) data.getAttribute(BLOCK_DATA)).getMaterial());
	}

}
