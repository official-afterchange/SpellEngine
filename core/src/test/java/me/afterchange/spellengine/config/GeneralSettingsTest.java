package me.afterchange.spellengine.config;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;

import org.bukkit.Material;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The options of general.yml are read into one object, replaced by each reload.
 */
class GeneralSettingsTest extends SpellEngineTestBase {

	@Test
	void defaultsMatchTheDefaultConfiguration() {
		GeneralSettings loaded = SpellEngine.services().getSettings();
		GeneralSettings defaults = GeneralSettings.DEFAULTS;

		assertEquals(defaults.getGlobalRadius(), loaded.getGlobalRadius());
		assertEquals(defaults.getGlobalCooldown(), loaded.getGlobalCooldown());
		assertEquals(defaults.canCastWithLeftClick(), loaded.canCastWithLeftClick());
		assertEquals(defaults.getErrorLogLimit(), loaded.getErrorLogLimit());
		assertTrue(defaults.getTransparentBlocks().contains(Material.AIR));
	}

	@Test
	void reloadReadsTheNewValues() throws IOException {
		GeneralSettings before = SpellEngine.services().getSettings();

		File general = new File(plugin.getDataFolder(), "general.yml");
		String yaml = Files.readString(general.toPath());
		assertTrue(yaml.contains("global-radius: 500"));
		Files.writeString(general.toPath(), yaml.replace("global-radius: 500", "global-radius: 42"));
		reload();

		assertNotSame(before, SpellEngine.services().getSettings());
		assertEquals(42, SpellEngine.services().getSettings().getGlobalRadius());
	}

}
