package me.afterchange.spellengine.lifecycle;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellCastResult;
import me.afterchange.spellengine.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Loads SpellEngine with its default configuration on a mocked server, and checks enabling, reloading and
 * disabling it. Commands are not registered: the command framework needs server internals MockBukkit lacks.
 */
class PluginLifecycleTest {

	private ServerMock server;
	private SpellEngine plugin;

	@BeforeEach
	void setUp() {
		server = MockBukkit.mock();
		plugin = MockBukkit.load(SpellEngine.class);
	}

	@AfterEach
	void tearDown() {
		MockBukkit.unmock();
	}

	@Test
	void loadsDefaultSpellsAfterOneTick() {
		assertFalse(SpellEngine.isLoaded(), "spells are only initialized one tick after enabling");

		server.getScheduler().performOneTick();

		assertTrue(SpellEngine.isLoaded());
		assertFalse(SpellEngine.isUnloading());
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("heal"));
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("invisibility"));
	}

	@Test
	void hardCastBeforeLoadedIsRefused() {
		PlayerMock player = server.addPlayer();
		Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName("heal");
		assertNotNull(spell);

		SpellCastResult result = assertDoesNotThrow(() -> spell.hardCast(new SpellData(player)));
		assertEquals(SpellCastState.CANT_CAST, result.state);
	}

	@Test
	void disablingBeforeFirstTickDoesNotThrow() {
		// Spells exist but are not initialized yet: turning them off must still work.
		assertDoesNotThrow(() -> server.getPluginManager().disablePlugin(plugin));
		assertTrue(SpellEngine.isUnloading());
	}

	@Test
	void reloadKeepsTheSameSpells() {
		server.getScheduler().performOneTick();
		int spellCount = SpellEngine.services().getSpellRegistry().getSpells().size();

		reload();

		assertTrue(SpellEngine.isLoaded());
		assertEquals(spellCount, SpellEngine.services().getSpellRegistry().getSpells().size());
	}

	@Test
	void reloadWithActiveBuffDoesNotThrow() {
		server.getScheduler().performOneTick();
		PlayerMock player = server.addPlayer();
		player.setOp(true);

		Spell invisibility = SpellEngine.services().getSpellRegistry().getByInternalName("invisibility");
		assertNotNull(invisibility);
		invisibility.hardCast(new SpellData(player));

		assertDoesNotThrow(this::reload);
		assertTrue(SpellEngine.isLoaded());
	}

	@Test
	void reloadWithAnInvalidConfigFileKeepsWorking() throws IOException {
		server.getScheduler().performOneTick();
		int spellCount = SpellEngine.services().getSpellRegistry().getSpells().size();

		File general = new File(plugin.getDataFolder(), "general.yml");
		byte[] validConfig = Files.readAllBytes(general.toPath());

		// A YAML syntax error in general.yml is logged, and its default values are used.
		Files.writeString(general.toPath(), "debug: [unclosed\n");
		assertDoesNotThrow(this::reload);
		assertTrue(SpellEngine.isLoaded());
		assertEquals(spellCount, SpellEngine.services().getSpellRegistry().getSpells().size());

		Files.write(general.toPath(), validConfig);
		assertDoesNotThrow(this::reload);
		assertTrue(SpellEngine.isLoaded());
	}

	private void reload() {
		plugin.unload();
		plugin.load();
		server.getScheduler().performOneTick();
	}

}
