package me.afterchange.spellengine.util.config;

import org.bukkit.configuration.file.YamlConfiguration;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

class ConfigDataUtilTest {

	private static YamlConfiguration config(String yaml) throws Exception {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString(yaml);
		return config;
	}

	@Test
	void readsConstants() throws Exception {
		YamlConfiguration config = config("int: 5\ndouble: 2.5\nbool: true\nstring: hello");
		assertEquals(5, ConfigDataUtil.getInteger(config, "int", 0).get(SpellData.NULL));
		assertEquals(2.5, ConfigDataUtil.getDouble(config, "double", 0).get(SpellData.NULL));
		assertTrue(ConfigDataUtil.getBoolean(config, "bool", false).get(SpellData.NULL));
		assertEquals("hello", ConfigDataUtil.getString(config, "string", "").get(SpellData.NULL));
	}

	@Test
	void usesDefaultsWhenMissing() throws Exception {
		YamlConfiguration config = config("other: 1");
		assertEquals(7, ConfigDataUtil.getInteger(config, "int", 7).get(SpellData.NULL));
		assertEquals(1.5, ConfigDataUtil.getDouble(config, "double", 1.5).get(SpellData.NULL));
		assertFalse(ConfigDataUtil.getBoolean(config, "bool", false).get(SpellData.NULL));
	}

	@Test
	void fallsBackToDefaultForWrongTypes() throws Exception {
		YamlConfiguration config = config("int: [1, 2]\nbool: {a: 1}");
		assertEquals(3, ConfigDataUtil.getInteger(config, "int", 3).get(SpellData.NULL));
		assertTrue(ConfigDataUtil.getBoolean(config, "bool", true).get(SpellData.NULL));
	}

}
