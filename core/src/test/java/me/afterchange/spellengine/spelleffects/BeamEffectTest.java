package me.afterchange.spellengine.spelleffects;

import java.util.Collection;

import org.joml.Vector3f;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.effecttypes.BeamEffect;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Beams of display entities between two points.
 */
class BeamEffectTest extends SpellEngineTestBase {

	private BeamEffect beam(String yaml) throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);

		BeamEffect effect = new BeamEffect();
		effect.loadFromConfiguration(config);
		return effect;
	}

	@Test
	void beamStretchesBetweenThePointsForItsDuration() throws InvalidConfigurationException {
		BeamEffect effect = beam("""
			effect: beam
			duration: 10
			thickness: 0.2
			""");

		World world = server.addSimpleWorld("beam");
		effect.playEffect(new Location(world, 0, 64, 0), new Location(world, 0, 64, 5), SpellData.NULL);

		Collection<BlockDisplay> displays = world.getEntitiesByClass(BlockDisplay.class);
		assertEquals(1, displays.size());

		// Along +Z: the block's depth is the length of the beam, centered on the line.
		BlockDisplay display = displays.iterator().next();
		Vector3f scale = display.getTransformation().getScale();
		assertEquals(0.2f, scale.x, 1e-4f);
		assertEquals(5, scale.z, 1e-4f);
		Vector3f translation = display.getTransformation().getTranslation();
		assertEquals(-0.1f, translation.x, 1e-4f);
		assertEquals(-0.1f, translation.y, 1e-4f);

		server.getScheduler().performTicks(12);
		assertTrue(world.getEntitiesByClass(BlockDisplay.class).isEmpty());
	}

	@Test
	void strandsSpawnOneDisplayEach() throws InvalidConfigurationException {
		BeamEffect effect = beam("""
			effect: beam
			strands: 3
			strand-radius: 0.2
			""");

		World world = server.addSimpleWorld("strands");
		effect.playEffect(new Location(world, 0, 64, 0), new Location(world, 3, 64, 0), SpellData.NULL);
		assertEquals(3, world.getEntitiesByClass(BlockDisplay.class).size());

		effect.turnOff();
		assertTrue(world.getEntitiesByClass(BlockDisplay.class).isEmpty());
	}

	@Test
	void beamLongerThanTheMaxDistanceIsNotPlayed() throws InvalidConfigurationException {
		BeamEffect effect = beam("effect: beam\nmax-distance: 2");

		World world = server.addSimpleWorld("far");
		effect.playEffect(new Location(world, 0, 64, 0), new Location(world, 10, 64, 0), SpellData.NULL);
		assertTrue(world.getEntitiesByClass(BlockDisplay.class).isEmpty());
	}

}
