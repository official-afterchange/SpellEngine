package me.afterchange.spellengine.worldguard;

import java.io.InputStream;

import org.junit.jupiter.api.Test;

import org.bukkit.plugin.PluginDescriptionFile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reads plugin.yml as the server does: it refuses to load the addon when the file is not valid.
 */
class PluginDescriptionTest {

	@Test
	void theServerCanReadPluginYml() throws Exception {
		try (InputStream stream = SpellEngineWorldGuard.class.getResourceAsStream("/plugin.yml")) {
			assertNotNull(stream);

			PluginDescriptionFile description = new PluginDescriptionFile(stream);
			assertEquals("SpellEngineWorldGuard", description.getName());
			assertTrue(description.getDepend().contains("SpellEngine"));
			assertTrue(description.getDepend().contains("WorldGuard"));
		}
	}

}
