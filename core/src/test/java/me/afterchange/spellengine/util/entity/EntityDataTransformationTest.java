package me.afterchange.spellengine.util.entity;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.entity.EntityData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@code transformation} of display entities in entity data.
 */
class EntityDataTransformationTest extends SpellEngineTestBase {

	private BlockDisplay spawn(String yaml) throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);

		World world = server.addSimpleWorld("display");
		return (BlockDisplay) new EntityData(config).spawn(new Location(world, 0, 64, 0));
	}

	@Test
	void partsLeftOutKeepTheirNeutralValue() throws InvalidConfigurationException {
		BlockDisplay display = spawn("""
			entity: block_display
			block: black_concrete
			transformation:
			  scale: "0.2,0.2,0.2"
			""");

		Transformation transformation = display.getTransformation();
		assertEquals(new Vector3f(0.2f, 0.2f, 0.2f), transformation.getScale());
		assertEquals(new Vector3f(), transformation.getTranslation());
		assertTrue(new Quaternionf().equals(transformation.getLeftRotation(), 1e-6f));
		assertTrue(new Quaternionf().equals(transformation.getRightRotation(), 1e-6f));
	}

	@Test
	void completeTransformationIsApplied() throws InvalidConfigurationException {
		BlockDisplay display = spawn("""
			entity: block_display
			block: black_concrete
			transformation:
			  translation: "1,2,3"
			  scale: "2,2,2"
			  left-rotation: "0,0,0,1"
			  right-rotation: "0,0,0,1"
			""");

		Transformation transformation = display.getTransformation();
		assertEquals(new Vector3f(1, 2, 3), transformation.getTranslation());
		assertEquals(new Vector3f(2, 2, 2), transformation.getScale());
	}

	@Test
	void invalidPartStillIgnoresTheTransformation() throws InvalidConfigurationException {
		BlockDisplay display = spawn("""
			entity: block_display
			block: black_concrete
			transformation:
			  scale: "not a vector"
			""");

		assertEquals(new Vector3f(1, 1, 1), display.getTransformation().getScale());
	}

}
