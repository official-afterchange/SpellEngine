package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts SpellEngine with its default configuration on a mocked server, and lets tests add their own spells.
 */
public abstract class SpellEngineTestBase {

	protected ServerMock server;
	protected SpellEngine plugin;

	@BeforeEach
	void startServer() {
		server = MockBukkit.mock(createServer());
		plugin = MockBukkit.load(SpellEngine.class);
		server.getScheduler().performOneTick();
		assertTrue(SpellEngine.isLoaded());
	}

	/**
	 * The mocked server to start; tests that need a method MockBukkit does not implement override it.
	 */
	protected ServerMock createServer() {
		return new ServerMock();
	}

	@AfterEach
	void stopServer() {
		MockBukkit.unmock();
	}

	/**
	 * Writes {@code yaml} to a spells file in the data folder, then reloads the plugin so it is loaded.
	 */
	protected void loadSpells(String yaml) {
		try {
			Files.writeString(new File(plugin.getDataFolder(), "spells-test.yml").toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		reload();
	}

	protected void reload() {
		plugin.unload();
		plugin.load();
		server.getScheduler().performOneTick();
		assertTrue(SpellEngine.isLoaded());
	}

	protected <T extends Spell> T spell(String internalName, Class<T> type) {
		Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(internalName);
		assertNotNull(spell, "spell '" + internalName + "' was not loaded");
		return type.cast(spell);
	}

	/**
	 * A player allowed to cast every spell.
	 */
	protected PlayerMock addCaster() {
		PlayerMock player = server.addPlayer();
		player.setOp(true);
		return player;
	}

}
