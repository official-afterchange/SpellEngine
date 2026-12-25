package me.afterchange.spellengine.runtime;

import java.io.File;
import java.io.PrintWriter;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import java.util.logging.Level;
import java.util.stream.Stream;

import java.nio.file.Path;
import java.nio.file.Files;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;

import me.afterchange.spellengine.SpellEngine;

/**
 * Logs the exceptions of spells, effects and tasks: once per minute for identical ones, and saved in the errors
 * folder when enable-error-logging is on.
 */
public final class ErrorReporter {

	private ErrorReporter() {
	}

	// Errors repeated within this time are counted instead of logged again.
	private static final long ERROR_REPEAT_WINDOW_MILLIS = 60_000;
	private static final int ERROR_REPEAT_MAX_TRACKED = 100;
	private static final Map<String, RepeatedError> repeatedErrors = new HashMap<>();

	private static final class RepeatedError {

		private final long since;
		private int hidden;

		private RepeatedError(long since) {
			this.since = since;
		}

	}

	/**
	 * Whether to log an exception: an identical one (same type, thrown from the same place) logged less than
	 * a minute ago is only counted, so an error repeated every tick does not flood the console and the errors folder.
	 */
	private static synchronized boolean shouldLogError(Throwable ex) {
		StringBuilder key = new StringBuilder(ex.getClass().getName());
		StackTraceElement[] trace = ex.getStackTrace();
		for (int i = 0; i < Math.min(3, trace.length); i++) key.append('|').append(trace[i]);

		long now = System.currentTimeMillis();
		RepeatedError previous = repeatedErrors.get(key.toString());
		if (previous != null && now - previous.since < ERROR_REPEAT_WINDOW_MILLIS) {
			previous.hidden++;
			return false;
		}

		if (previous != null && previous.hidden > 0)
			MagicLog.error("The next error also happened " + previous.hidden + " more time(s) in the minute after it was last logged.");

		if (repeatedErrors.size() >= ERROR_REPEAT_MAX_TRACKED)
			repeatedErrors.values().removeIf(error -> now - error.since >= ERROR_REPEAT_WINDOW_MILLIS);
		repeatedErrors.put(key.toString(), new RepeatedError(now));
		return true;
	}

	/**
	 * Forgets the errors logged so far: the next one is logged even if it repeats an earlier one.
	 */
	@ApiStatus.Internal
	public static synchronized void clearRepeated() {
		repeatedErrors.clear();
	}

	public static void report(@NotNull Exception ex) {
		if (DryRun.report(() -> DryRun.describe(ex))) return;
		if (!shouldLogError(ex)) return;

		SpellEngine plugin = SpellEngine.getInstance();

		if (!SpellEngine.services().getSettings().errorLoggingEnabled()) {
			plugin.getLogger().log(Level.SEVERE, "AN EXCEPTION HAS OCCURRED:", ex);
			return;
		}

		File folder = new File(plugin.getDataFolder(), "errors");
		if (!folder.exists()) folder.mkdir();

		plugin.getLogger().severe("AN EXCEPTION HAS OCCURRED (identical errors in the next minute are only counted):");
		try (PrintWriter writer = new PrintWriter(newErrorFile(folder))) {
			String previous = null;
			for (Throwable t = ex; t != null; t = t.getCause()) {
				String message = t.getMessage();
				// An exception wrapping another often repeats its message: log it once.
				if (previous != null && (previous.equals(message) || previous.equals(t.toString()))) continue;

				plugin.getLogger().severe("    " + message + " (" + t.getClass().getName() + ')');
				previous = message;
			}

			// The stack trace already contains the causes.
			ex.printStackTrace(writer);
			writer.println();

			plugin.getLogger().severe("This error has been saved in the errors folder.");
			writer.println("Server version: " + Bukkit.getVersion());
			writer.println("SpellEngine version: " + plugin.getPluginMeta().getVersion());
			writer.println("Error log date: " + new Date());
		} catch (Exception e) {
			plugin.getLogger().log(Level.SEVERE, "ERROR WHILE HANDLING EXCEPTION:", e);
			plugin.getLogger().log(Level.SEVERE, "Original exception:", ex);
		}

		// Delete old errors if the folder exceeds the limit.
		int limit = SpellEngine.services().getSettings().getErrorLogLimit();
		if (limit > 0) {
			try (Stream<Path> errorPaths = Files.list(folder.toPath())) {
				errorPaths
					.map(Path::toFile)
					.sorted(Comparator.comparing(File::lastModified, Comparator.reverseOrder()))
					.skip(limit)
					.forEach(File::delete);
			} catch (Exception e) {
				plugin.getLogger().log(Level.SEVERE, "Error while cleaning up error folder:", e);
			}
		}
	}

	/**
	 * A file of its own for each error: named by the time alone, two errors in the same millisecond overwrote each
	 * other.
	 */
	private static File newErrorFile(File folder) {
		long time = System.currentTimeMillis();
		File file = new File(folder, time + ".txt");
		for (int i = 1; file.exists(); i++) file = new File(folder, time + "-" + i + ".txt");
		return file;
	}

}
