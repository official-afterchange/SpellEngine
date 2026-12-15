package me.afterchange.spellengine.spells;

import java.util.Map;
import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.buff.LightwalkSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Who sees the light of {@code LightwalkSpell}: the caster only, or every player within {@code view-distance}.
 */
class LightwalkSpellTest extends SpellEngineTestBase {

	/**
	 * A player that remembers the last fake block sent at each location.
	 */
	private static class RecordingPlayer extends PlayerMock {

		private final Map<Location, BlockData> blocks = new HashMap<>();

		RecordingPlayer(ServerMock server, String name) {
			super(server, name);
		}

		@Override
		public void sendBlockChange(Location location, BlockData data) {
			blocks.put(location.toBlockLocation(), data);
		}

		boolean seesLight() {
			return blocks.values().stream().anyMatch(data -> data.getMaterial() == Material.LIGHT);
		}

	}

	private RecordingPlayer caster;
	private RecordingPlayer near;
	private RecordingPlayer far;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-caster-only:
			    spell-class: ".buff.LightwalkSpell"
			test-everyone:
			    spell-class: ".buff.LightwalkSpell"
			    visible-to: everyone
			    view-distance: 20
			""");

		World world = server.addSimpleWorld("lightwalk");
		caster = add("caster", new Location(world, 0, 100, 0));
		near = add("near", new Location(world, 5, 100, 0));
		far = add("far", new Location(world, 100, 100, 0));
	}

	private RecordingPlayer add(String name, Location location) {
		RecordingPlayer player = new RecordingPlayer(server, name);
		server.addPlayer(player);
		player.setOp(true);
		player.teleport(location);
		return player;
	}

	@Test
	void byDefaultOnlyTheCasterSeesTheLight() {
		spell("test-caster-only", LightwalkSpell.class).hardCast(new SpellData(caster));

		assertTrue(caster.seesLight());
		assertFalse(near.seesLight());
	}

	@Test
	void everyoneNearbySeesTheLightUntilItIsTurnedOff() {
		LightwalkSpell spell = spell("test-everyone", LightwalkSpell.class);
		spell.hardCast(new SpellData(caster));

		assertTrue(caster.seesLight());
		assertTrue(near.seesLight());
		assertFalse(far.seesLight(), "out of view-distance");

		spell.turnOff(caster);
		assertFalse(caster.seesLight());
		assertFalse(near.seesLight(), "the real block is sent back to every viewer");
	}

}
