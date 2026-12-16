package me.afterchange.spellengine;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import java.net.InetAddress;
import java.util.logging.Level;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import me.afterchange.spellengine.storage.StorageHandler;
import me.afterchange.spellengine.listeners.MagicPlayerListener;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Callbacks that may run after SpellEngine was unloaded (async chunk loads, login threads...) do nothing then.
 */
class LateCallbackTest extends SpellEngineTestBase {

	@Test
	void aGuardedCallbackRunsWhileLoaded() {
		AtomicInteger runs = new AtomicInteger();
		Runnable callback = SpellEngine.whileLoaded(runs::incrementAndGet);

		callback.run();

		assertEquals(1, runs.get());
	}

	@Test
	void aGuardedCallbackDoesNothingOnceUnloaded() {
		AtomicInteger runs = new AtomicInteger();
		Runnable callback = SpellEngine.whileLoaded(runs::incrementAndGet);

		plugin.unload();
		callback.run();
		plugin.load();

		assertEquals(0, runs.get());
	}

	@Test
	void aGuardedCallbackDoesNothingAfterAReload() {
		AtomicInteger runs = new AtomicInteger();
		Runnable callback = SpellEngine.whileLoaded(runs::incrementAndGet);

		// The spells it would use were replaced.
		reload();
		callback.run();

		assertEquals(0, runs.get());
	}

	@Test
	void aCallbackGuardedWhileUnloadingNeverRuns() {
		// As when a spell's turnOff starts an async chunk load during the unload.
		plugin.unload();
		AtomicInteger runs = new AtomicInteger();
		Runnable callback = SpellEngine.whileLoaded(runs::incrementAndGet);
		plugin.load();

		callback.run();

		assertEquals(0, runs.get());
	}

	@Test
	void loginWhileUnloadedIsIgnored() throws Exception {
		AsyncPlayerPreLoginEvent event = new AsyncPlayerPreLoginEvent("Alex", InetAddress.getLoopbackAddress(), UUID.randomUUID());

		plugin.unload();
		assertDoesNotThrow(() -> new MagicPlayerListener(SpellEngine.services()).onPreLogin(event));
		plugin.load();
	}

	@Test
	void preloadingAfterTheStorageClosedIsNotAnError() {
		StorageHandler storage = SpellEngine.services().getStorageHandler();
		List<LogRecord> errors = new ArrayList<>();
		Handler handler = new Handler() {
			@Override
			public void publish(LogRecord record) {
				if (record.getLevel().intValue() >= Level.WARNING.intValue()) errors.add(record);
			}

			@Override
			public void flush() {
			}

			@Override
			public void close() {
			}
		};

		// A player logging in while a reload closes the storage.
		storage.disable();
		plugin.getLogger().addHandler(handler);
		try {
			storage.preload(UUID.randomUUID(), "Alex");
		} finally {
			plugin.getLogger().removeHandler(handler);
			storage.initialize();
		}

		assertTrue(errors.isEmpty(), () -> errors.getFirst().getMessage());
	}

}
