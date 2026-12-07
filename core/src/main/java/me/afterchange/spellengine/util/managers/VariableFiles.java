package me.afterchange.spellengine.util.managers;

import java.io.File;
import java.io.IOException;

import java.util.Map;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Reads and writes the variable files ({@code vars/GLOBAL.txt} and {@code vars/PLAYER_<uuid>.txt}) on their own thread.
 * <p>
 * Reads and writes run one after another, so a read always sees the writes queued before it.
 * Player files are read before players join ({@link #preload}); a read without preloaded lines waits on that thread.
 */
class VariableFiles {

	private static final long SHUTDOWN_TIMEOUT_SECONDS = 30;
	// Lines preloaded for a player whose login was then refused are dropped after this long.
	private static final long PRELOAD_LIFETIME_MILLIS = TimeUnit.MINUTES.toMillis(5);

	private final File folder;
	private final Logger logger;
	private final ExecutorService executor;
	private final Map<String, Preloaded> preloaded = new ConcurrentHashMap<>();

	private record Preloaded(List<String> lines, long time) {}

	VariableFiles(File folder, Logger logger) {
		this.folder = folder;
		this.logger = logger;
		executor = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("SpellEngine Variables").daemon().factory());
	}

	File globalFile() {
		return new File(folder, "GLOBAL.txt");
	}

	/**
	 * Reads the variables of a player who is logging in. Call it off the main thread.
	 */
	void preload(String playerName, String uniqueId) {
		long now = System.currentTimeMillis();
		preloaded.values().removeIf(entry -> now - entry.time() > PRELOAD_LIFETIME_MILLIS);

		try {
			preloaded.put(uniqueId, new Preloaded(onThread(() -> readPlayerFile(playerName, uniqueId)), now));
		} catch (RejectedExecutionException e) {
			// Closed in the meantime (reload): the variables are read when the player joins.
		} catch (Exception e) {
			// Read again when the player joins.
			logger.log(Level.WARNING, "Could not preload the variables of player '" + playerName + "'.", e);
		}
	}

	/**
	 * @return the lines of a player's file, preloaded or read now; empty if there is no file
	 */
	List<String> readPlayer(String playerName, String uniqueId) throws Exception {
		Preloaded entry = preloaded.remove(uniqueId);
		if (entry != null) return entry.lines();
		return onThread(() -> readPlayerFile(playerName, uniqueId));
	}

	List<String> readGlobal() throws Exception {
		return onThread(() -> read(globalFile()));
	}

	/**
	 * Replaces a player's file in the background. An empty list deletes it.
	 */
	void writePlayer(String playerName, String uniqueId, List<String> lines) {
		// A newer value replaces what was preloaded.
		preloaded.remove(uniqueId);
		executor.execute(() -> {
			new File(folder, "PLAYER_" + playerName + ".txt").delete();
			write(new File(folder, "PLAYER_" + uniqueId + ".txt"), lines, "player '" + playerName + "'");
		});
	}

	/**
	 * Replaces the global file in the background. An empty list deletes it.
	 */
	void writeGlobal(List<String> lines) {
		executor.execute(() -> write(globalFile(), lines, "global variables"));
	}

	/**
	 * Waits for every read and write queued so far.
	 */
	void awaitPending() throws InterruptedException {
		try {
			executor.submit(() -> {}).get();
		} catch (ExecutionException e) {
			throw new IllegalStateException(e);
		}
	}

	/**
	 * Writes what is queued, then stops the thread.
	 */
	void close() {
		executor.shutdown();
		try {
			if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS))
				logger.severe("Variable saves did not finish within " + SHUTDOWN_TIMEOUT_SECONDS + " seconds: some may be lost.");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		preloaded.clear();
	}

	private List<String> readPlayerFile(String playerName, String uniqueId) throws IOException {
		File file = new File(folder, "PLAYER_" + uniqueId + ".txt");

		// Older versions named the file after the player.
		File oldFile = new File(folder, "PLAYER_" + playerName + ".txt");
		if (!file.exists() && oldFile.exists()) oldFile.renameTo(file);

		return read(file);
	}

	private static List<String> read(File file) throws IOException {
		if (!file.exists()) return List.of();
		return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
	}

	private void write(File file, List<String> lines, String owner) {
		try {
			if (lines.isEmpty()) {
				Files.deleteIfExists(file.toPath());
				return;
			}

			if (!folder.exists()) folder.mkdirs();
			Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
		} catch (IOException e) {
			logger.log(Level.SEVERE, "Could not save the variables of " + owner + ".", e);
		}
	}

	private <T> T onThread(Callable<T> task) throws Exception {
		try {
			return executor.submit(task).get();
		} catch (ExecutionException e) {
			if (e.getCause() instanceof Exception cause) throw cause;
			throw e;
		}
	}

}
