package me.afterchange.spellengine.util;

import org.bukkit.Material;
import org.bukkit.Particle;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The snowball particle, removed in Minecraft 26.4, is shown as the item particle of a snowball on every version.
 */
class ParticleUtilTest extends SpellEngineTestBase {

	@ParameterizedTest
	@ValueSource(strings = {"snowball", "snowballpoof", "snowshovel", "snow_shovel", "item_snowball", "minecraft:item_snowball", "SNOWBALL"})
	void snowballNamesGiveTheItemParticleWithASnowball(String name) {
		assertEquals(Particle.ITEM, ParticleUtil.getParticle(name));
		assertEquals(Material.SNOWBALL, ParticleUtil.getDefaultMaterial(name));
	}

	@ParameterizedTest
	@ValueSource(strings = {"item", "item_crack", "flame"})
	void otherParticlesHaveNoDefaultMaterial(String name) {
		assertNull(ParticleUtil.getDefaultMaterial(name));
	}

}
