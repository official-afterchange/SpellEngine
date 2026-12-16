package me.afterchange.spellengine.spells;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.targeted.StunSpell;

import static org.junit.jupiter.api.Assertions.*;

class StunSpellTest {

	private ServerMock server;
	private StunSpell stun;
	private PlayerMock caster;
	private PlayerMock target;

	@BeforeEach
	void setUp() throws IOException {
		server = MockBukkit.mock();
		SpellEngine plugin = MockBukkit.load(SpellEngine.class);
		server.getScheduler().performOneTick();

		// 20 ticks at power 1; power scales the duration.
		Files.writeString(Path.of(plugin.getDataFolder().getPath(), "spells-test.yml"), """
			test-stun:
			    spell-class: ".targeted.StunSpell"
			    duration: 20
			""");
		plugin.unload();
		plugin.load();
		server.getScheduler().performOneTick();

		stun = (StunSpell) SpellEngine.services().getSpellRegistry().getByInternalName("test-stun");
		assertNotNull(stun);

		caster = server.addPlayer();
		target = server.addPlayer();
	}

	@AfterEach
	void tearDown() {
		MockBukkit.unmock();
	}

	@Test
	void stunEndsAfterItsDuration() {
		stun.castAtEntity(new SpellData(caster, target, 1f));
		assertTrue(stun.isStunned(target));

		server.getScheduler().performTicks(19);
		assertTrue(stun.isStunned(target));

		server.getScheduler().performTicks(1);
		assertFalse(stun.isStunned(target));
	}

	@Test
	void earlierShorterStunDoesNotEndALongerOne() {
		stun.castAtEntity(new SpellData(caster, target, 1f));
		server.getScheduler().performTicks(10);

		// 60 ticks from now. The first cast's timer fires 10 ticks from now and must leave this stun alone.
		stun.castAtEntity(new SpellData(caster, target, 3f));
		server.getScheduler().performTicks(15);
		assertTrue(stun.isStunned(target), "the first cast's timer removed the newer stun");

		server.getScheduler().performTicks(45);
		assertFalse(stun.isStunned(target));
	}

	@Test
	void quittingRemovesTheStun() {
		stun.castAtEntity(new SpellData(caster, target, 1f));
		assertTrue(stun.isStunned(target));

		target.disconnect();
		assertFalse(stun.isStunned(target));
	}

}
