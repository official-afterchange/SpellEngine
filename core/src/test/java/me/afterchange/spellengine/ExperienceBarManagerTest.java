package me.afterchange.spellengine;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.util.managers.ExperienceBarManager;

import static org.junit.jupiter.api.Assertions.*;

class ExperienceBarManagerTest extends SpellEngineTestBase {

	@Test
	void onlyTheOwnerReleasesTheBar() {
		ExperienceBarManager manager = SpellEngine.services().getExpBarManager();
		PlayerMock player = server.addPlayer();
		Object owner = new Object();

		manager.lock(player, owner);
		manager.lock(player, new Object());
		manager.unlock(player, new Object());
		assertTrue(manager.isLocked(player));

		manager.unlock(player, owner);
		assertFalse(manager.isLocked(player));
	}

	@Test
	void aBarHeldWhenThePlayerLeavesIsReleased() {
		ExperienceBarManager manager = SpellEngine.services().getExpBarManager();
		PlayerMock player = server.addPlayer();

		manager.lock(player, new Object());
		player.disconnect();

		assertFalse(manager.isLocked(player));
	}

}
