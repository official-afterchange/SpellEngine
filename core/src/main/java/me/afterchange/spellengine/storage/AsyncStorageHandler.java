package me.afterchange.spellengine.storage;

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import java.util.logging.Level;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.BooleanSupplier;

import org.bukkit.entity.Player;
import org.bukkit.plugin.IllegalPluginAccessException;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Storage that reads and writes on its own thread, so the main thread does no I/O.
 * <p>
 * Reads and writes run one after another on that thread, so a read always sees the writes queued before it.
 * Spellbooks are read before players join ({@link #preload}), so they are filled at once when the player joins.
 * Without preloaded data, a spellbook is read on the storage thread: the main thread waits for it if
 * {@link #loadsQuickly()}, otherwise the spells are added a few ticks later.
 */
public abstract class AsyncStorageHandler extends StorageHandler {

	private static final long SHUTDOWN_TIMEOUT_SECONDS = 30;
	// Data preloaded for a player whose login was then refused is dropped after this long.
	private static final long PRELOAD_LIFETIME_MILLIS = TimeUnit.MINUTES.toMillis(5);

	private final Map<UUID, Preloaded> preloaded = new ConcurrentHashMap<>();
	// Volatile: preload() runs on login threads, while disable() may run on the main thread.
	private volatile ExecutorService executor;

	private record Preloaded(SpellbookData data, long time) {}

	/**
	 * Where a spellbook is stored. Taken on the main thread, or from the login event.
	 *
	 * @param playerId   the player's UUID without dashes
	 * @param world      the world name, or an empty string when spellbooks are not separated per world
	 * @param playerName the player's name, for messages and files named after players by older versions
	 */
	public record StorageKey(String playerId, String world, String playerName) {

		public static StorageKey of(Spellbook spellbook) {
			Player player = spellbook.getPlayer();
			String world = SpellEngine.services().getSettings().arePlayerSpellsSeparatedPerWorld() ? player.getWorld().getName() : "";
			return new StorageKey(PlayerUtil.getUniqueId(player), world, player.getName());
		}

		public static StorageKey of(UUID uuid, String playerName) {
			return new StorageKey(uuid.toString().replace("-", ""), "", playerName);
		}

	}

	public AsyncStorageHandler(SpellEngine plugin) {
		super(plugin);
	}

	/**
	 * Reads a spellbook. Runs on the storage thread.
	 */
	protected abstract SpellbookData read(StorageKey key) throws Exception;

	/**
	 * Replaces a stored spellbook. Runs on the storage thread.
	 */
	protected abstract void write(StorageKey key, SpellbookData data) throws Exception;

	/**
	 * Lists every stored spellbook. Runs on the storage thread. The keys have no player name.
	 */
	protected abstract List<StorageKey> listStored() throws Exception;

	/**
	 * Whether a read is fast enough for the main thread to wait for it, when a spellbook was not preloaded.
	 */
	protected abstract boolean loadsQuickly();

	/**
	 * @return the name of the storage, for messages
	 */
	protected abstract String getName();

	/**
	 * Prepares the storage (creates tables...). Runs on the storage thread.
	 */
	protected void setUp() throws Exception {
	}

	/**
	 * Releases the storage once every queued write is done.
	 */
	protected void tearDown() {
	}

	@Override
	public void initialize() {
		executor = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("SpellEngine Storage").daemon().factory());
		executor.execute(() -> {
			try {
				setUp();
			} catch (Exception e) {
				logError("Could not prepare the spellbook storage", e);
			}
		});
	}

	@Override
	public void preload(UUID uuid, String playerName) {
		// The world is not known before the player joins.
		if (SpellEngine.services().getSettings().arePlayerSpellsSeparatedPerWorld()) return;

		long now = System.currentTimeMillis();
		preloaded.values().removeIf(entry -> now - entry.time() > PRELOAD_LIFETIME_MILLIS);

		StorageKey key = StorageKey.of(uuid, playerName);
		try {
			preloaded.put(uuid, new Preloaded(onStorageThread(() -> read(key)), now));
		} catch (RejectedExecutionException e) {
			// The storage was closed in the meantime (reload): the spellbook is read when the player joins.
		} catch (Exception e) {
			// Loaded again when the player joins.
			logError("Could not preload the spellbook of player '" + playerName + "'", e);
		}
	}

	@Override
	public void load(Spellbook spellbook) {
		StorageKey key = StorageKey.of(spellbook);
		try {
			SpellbookData data = takePreloaded(spellbook, key);
			if (data == null) data = onStorageThread(() -> read(key));
			data.applyTo(spellbook);
		} catch (Exception e) {
			logError("Could not load the spellbook of player '" + key.playerName() + "'", e);
		}
	}

	@Override
	public void load(Spellbook spellbook, BooleanSupplier stillWanted, Runnable onLoaded) {
		StorageKey key = StorageKey.of(spellbook);

		SpellbookData data = takePreloaded(spellbook, key);
		if (data == null && loadsQuickly()) {
			try {
				data = onStorageThread(() -> read(key));
			} catch (Exception e) {
				logError("Could not load the spellbook of player '" + key.playerName() + "'. It will not be saved until it is loaded again", e);
				return;
			}
		}

		if (data != null) {
			data.applyTo(spellbook);
			onLoaded.run();
			return;
		}

		executor.execute(() -> {
			SpellbookData read;
			try {
				read = read(key);
			} catch (Exception e) {
				logError("Could not load the spellbook of player '" + key.playerName() + "'. It will not be saved until it is loaded again", e);
				return;
			}

			runOnMainThread(() -> {
				if (!stillWanted.getAsBoolean()) return;
				read.applyTo(spellbook);
				onLoaded.run();
			});
		});
	}

	@Override
	public void save(Spellbook spellbook) {
		StorageKey key = StorageKey.of(spellbook);
		SpellbookData data = SpellbookData.of(spellbook);
		// Another session of the same player may still be online while the new one logs in.
		preloaded.remove(spellbook.getPlayer().getUniqueId());
		executor.execute(() -> {
			try {
				write(key, data);
				MagicLog.debug("Saved spellbook for player '" + key.playerName() + "'.");
			} catch (Exception e) {
				logError("Could not save the spellbook of player '" + key.playerName() + "'", e);
			}
		});
	}

	@Override
	public void saveAddedBeforeLoad(Spellbook spellbook) {
		StorageKey key = StorageKey.of(spellbook);
		SpellbookData added = SpellbookData.of(spellbook);
		if (added.entries().isEmpty()) return;

		preloaded.remove(spellbook.getPlayer().getUniqueId());
		executor.execute(() -> {
			try {
				// Read now: only adds spells, so a spellbook that cannot be read is left alone.
				write(key, read(key).withMissingFrom(added));
			} catch (Exception e) {
				logError("Could not save the spells learned by player '" + key.playerName() + "' while their spellbook loaded", e);
			}
		});
	}

	/**
	 * What {@link #importFrom} did.
	 *
	 * @param imported spellbooks copied from the other storage
	 * @param merged   of those, spellbooks this storage already had: the spells it lacked were added
	 * @param online   the imported data of the spellbooks listed as online, to add to them in memory
	 */
	public record ImportResult(int imported, int merged, Map<StorageKey, SpellbookData> online) {}

	/**
	 * Copies every spellbook of another storage into this one, on this storage's thread. A spellbook this storage
	 * already has keeps its spells and gets the ones it lacks: nothing is lost, and importing twice changes nothing.
	 * <p>
	 * The other storage is only read. Spellbooks of online players are saved again from memory by the caller,
	 * so it gets their imported data back to add it there.
	 *
	 * @param source       the storage to copy from, not initialized
	 * @param onlineKeys   the keys of the spellbooks loaded in memory (player names are ignored)
	 */
	public CompletableFuture<ImportResult> importFrom(AsyncStorageHandler source, Set<StorageKey> onlineKeys) {
		Set<StorageKey> online = new HashSet<>();
		for (StorageKey key : onlineKeys) online.add(new StorageKey(key.playerId(), key.world(), ""));

		return CompletableFuture.supplyAsync(() -> {
			try {
				source.setUp();
				int imported = 0;
				int merged = 0;
				Map<StorageKey, SpellbookData> onlineData = new HashMap<>();

				for (StorageKey key : source.listStored()) {
					SpellbookData data = source.read(key);
					if (data.entries().isEmpty()) continue;

					SpellbookData existing = read(key);
					if (!existing.entries().isEmpty()) merged++;
					write(key, existing.withMissingFrom(data));
					imported++;

					if (online.contains(key)) onlineData.put(key, data);
				}

				return new ImportResult(imported, merged, onlineData);
			} catch (Exception e) {
				throw new CompletionException(e);
			} finally {
				source.tearDown();
			}
		}, executor);
	}

	/**
	 * Waits for every read and write queued so far.
	 */
	public void awaitPending() throws InterruptedException {
		try {
			executor.submit(() -> {}).get();
		} catch (ExecutionException e) {
			throw new IllegalStateException(e);
		}
	}

	@Override
	public void disable() {
		if (executor == null) return;

		executor.shutdown();
		try {
			if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS))
				plugin.getLogger().severe("Spellbook saves did not finish within " + SHUTDOWN_TIMEOUT_SECONDS + " seconds: some may be lost.");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}

		tearDown();
		preloaded.clear();
		executor = null;
	}

	/**
	 * Preloaded data is only used for the spellbook it was read for: not separated per world, same player.
	 */
	private SpellbookData takePreloaded(Spellbook spellbook, StorageKey key) {
		if (!key.world().isEmpty()) return null;

		Preloaded entry = preloaded.remove(spellbook.getPlayer().getUniqueId());
		return entry == null ? null : entry.data();
	}

	private <T> T onStorageThread(Callable<T> task) throws Exception {
		ExecutorService executor = this.executor;
		if (executor == null) throw new RejectedExecutionException("The storage is closed.");
		try {
			return executor.submit(task).get();
		} catch (ExecutionException e) {
			if (e.getCause() instanceof Exception cause) throw cause;
			throw e;
		}
	}

	private void runOnMainThread(Runnable task) {
		if (!plugin.isEnabled()) return;
		try {
			MagicScheduler.run(task);
		} catch (IllegalPluginAccessException ignored) {
			// The plugin was disabled in the meantime: its spellbooks are gone.
		}
	}

	protected void logError(String message, Throwable cause) {
		plugin.getLogger().log(Level.SEVERE, message + " (" + getName() + ").", cause);
	}

}
