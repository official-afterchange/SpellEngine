package me.afterchange.spellengine.spelleffects;

import java.util.Map;
import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.effecttypes.LightEffect;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@code light} effect: a fake light block shown to nearby players for a few ticks, then taken away.
 */
class LightEffectTest extends SpellEngineTestBase {

	/**
	 * A player that remembers the last fake block sent at each location.
	 */
	static class RecordingPlayer extends PlayerMock {

		final Map<Location, BlockData> blocks = new HashMap<>();

		RecordingPlayer(ServerMock server, String name) {
			super(server, name);
		}

		@Override
		public void sendBlockChange(Location location, BlockData data) {
			blocks.put(location.toBlockLocation(), data);
		}

		/** The light level shown at the location, or -1 if the player sees no light block there. */
		int light(Location location) {
			BlockData data = blocks.get(location.toBlockLocation());
			return data != null && data.getMaterial() == Material.LIGHT ? ((Levelled) data).getLevel() : -1;
		}

	}

	private World world;
	private RecordingPlayer near;
	private RecordingPlayer far;
	private Location spot;

	@BeforeEach
	void setUp() {
		world = server.addSimpleWorld("light");
		spot = new Location(world, 0, 100, 0);

		near = new RecordingPlayer(server, "near");
		far = new RecordingPlayer(server, "far");
		server.addPlayer(near);
		server.addPlayer(far);
		near.teleport(new Location(world, 5, 100, 0));
		far.teleport(new Location(world, 100, 100, 0));
	}

	private LightEffect light(String yaml) throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);

		LightEffect effect = new LightEffect();
		effect.loadFromConfiguration(config);
		return effect;
	}

	@Test
	void nearbyPlayersSeeTheLightUntilItEnds() throws InvalidConfigurationException {
		light("""
			effect: light
			level: 12
			duration: 10
			view-distance: 20
			""").playEffect(spot, SpellData.NULL);

		assertEquals(12, near.light(spot));
		assertEquals(-1, far.light(spot), "out of view-distance");

		server.getScheduler().performTicks(9);
		assertEquals(12, near.light(spot));

		server.getScheduler().performTicks(1);
		assertEquals(Material.AIR, near.blocks.get(spot.toBlockLocation()).getMaterial(), "the real block is sent back");
		assertEquals(Material.AIR, world.getBlockAt(spot).getType(), "nothing is placed in the world");
	}

	@Test
	void noLightInsideABlock() throws InvalidConfigurationException {
		world.getBlockAt(spot).setType(Material.STONE);
		light("effect: light").playEffect(spot, SpellData.NULL);

		assertEquals(-1, near.light(spot));
	}

	@Test
	void anOlderLightDoesNotTakeAwayANewerOne() throws InvalidConfigurationException {
		LightEffect effect = light("""
			effect: light
			duration: 10
			""");
		effect.playEffect(spot, SpellData.NULL);
		server.getScheduler().performTicks(5);
		effect.playEffect(spot, SpellData.NULL);

		// The first light would end now: the second one, 5 ticks younger, stays.
		server.getScheduler().performTicks(5);
		assertEquals(15, near.light(spot));

		server.getScheduler().performTicks(5);
		assertEquals(-1, near.light(spot));
	}

	@Test
	void turningOffTakesTheLightsAway() throws InvalidConfigurationException {
		LightEffect effect = light("""
			effect: light
			duration: 100
			""");
		effect.playEffect(spot, SpellData.NULL);
		assertEquals(15, near.light(spot));

		// On unload: the task that would take it away is cancelled.
		effect.turnOff();
		assertEquals(Material.AIR, near.blocks.get(spot.toBlockLocation()).getMaterial(), "the real block is sent back");
	}

}
