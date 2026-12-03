package me.afterchange.spellengine.lifecycle;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import me.afterchange.spellengine.SpellEngine;

import static org.junit.jupiter.api.Assertions.*;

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
	void loadsAfterOneTick() {
		assertFalse(SpellEngine.isLoaded());
		server.getScheduler().performOneTick();
		assertTrue(SpellEngine.isLoaded());
	}

}
