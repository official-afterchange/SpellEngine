package me.afterchange.spellengine.runtime;

import java.util.EnumSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import me.afterchange.spellengine.SpellEngine;

/**
 * Writes the messages of SpellEngine to the console: information, errors and debug messages, shown only while debug
 * is on (the {@code debug} and {@code debug-level} options of general.yml, or /se debug).
 */
public final class MagicLog {

	private MagicLog() {
	}

	// Changed by each load (general.yml) and at runtime by /se debug; read from any thread.
	private static volatile boolean debug;
	private static volatile int debugLevel;

	private static Logger logger() {
		SpellEngine plugin = SpellEngine.getInstance();
		return plugin == null ? Logger.getLogger("SpellEngine") : plugin.getLogger();
	}

	/**
	 * @return whether a dry run is being made: nothing is logged, and it keeps the warnings and errors
	 */
	private static boolean kept(Level level, String message, Throwable cause) {
		if (level.intValue() < Level.WARNING.intValue()) return DryRun.isRunning();
		return DryRun.report(() -> cause == null ? message : message + " " + DryRun.describe(cause));
	}

	public static void log(String message) {
		log(Level.INFO, message);
	}

	/**
	 * Writes a message to the console.
	 * @param level the level of the message
	 * @param message the message
	 */
	public static void log(Level level, String message) {
		if (kept(level, message, null)) return;
		logger().log(level, message);
	}

	/**
	 * Writes a message and the stack trace of its cause to the console.
	 * @param level the level of the message
	 * @param message the message
	 * @param cause the exception that caused it
	 */
	public static void log(Level level, String message, Throwable cause) {
		if (kept(level, message, cause)) return;
		logger().log(level, message, cause);
	}

	public static void error(String message) {
		log(Level.WARNING, message);
	}

	/**
	 * Writes an error message and the stack trace of its cause to the console.
	 * @param message the error message
	 * @param cause the exception that caused the error
	 */
	public static void error(String message, Throwable cause) {
		log(Level.WARNING, message, cause);
	}

	/**
	 * Writes a debug message to the console if debug is on, with debug level 2.
	 * @param message the message
	 */
	public static void debug(String message) {
		debug(2, message);
	}

	/**
	 * Writes a debug message to the console if debug is on and the debug level is at least the given one.
	 * @param level the debug level of the message
	 * @param message the message
	 */
	public static void debug(int level, String message) {
		if (debug && level <= debugLevel && !DryRun.isRunning()) log(Level.INFO, message);
	}

	/**
	 * Writes an exception and its stack trace to the console if {@code debug-exceptions} is on in general.yml.
	 * @param cause the exception
	 */
	public static void debugException(Throwable cause) {
		if (!DryRun.isRunning() && SpellEngine.services().getSettings().isDebugExceptions()) log(Level.WARNING, describe(cause));
	}

	/**
	 * Writes a number that could not be read, and its stack trace, to the console if {@code debug-number-format} is
	 * on in general.yml.
	 * @param cause the exception
	 */
	public static void debugNumberFormat(Throwable cause) {
		if (!DryRun.isRunning() && SpellEngine.services().getSettings().isDebugNumberFormat()) log(Level.WARNING, describe(cause));
	}

	/**
	 * Writes an unexpected null, and its stack trace, to the console if {@code debug-null} is on in general.yml.
	 * @param cause the exception
	 */
	public static void debugNull(Throwable cause) {
		if (!DryRun.isRunning() && SpellEngine.services().getSettings().isDebugNull()) log(Level.WARNING, describe(cause));
	}

	/**
	 * Writes that a value is not one of an enum, with the valid ones when there are no more than 100.
	 * @param enumClass the enum
	 * @param receivedValue the value read
	 */
	public static <E extends Enum<E>> void badEnumValue(Class<E> enumClass, String receivedValue) {
		log(Level.WARNING, "Bad enum value of '" + receivedValue + "' received for type '" + enumClass.getName() + "'");

		EnumSet<E> values = EnumSet.allOf(enumClass);
		if (values.size() > 100) return;
		log(Level.WARNING, "Valid enum values are: " + values);
	}

	private static String describe(Throwable cause) {
		StringBuilder builder = new StringBuilder(cause.toString()).append('\n');
		for (StackTraceElement element : cause.getStackTrace()) builder.append(element).append('\n');
		return builder.toString();
	}

	public static boolean isDebug() {
		return debug;
	}

	public static void setDebug(boolean debug) {
		MagicLog.debug = debug;
	}

	public static int getDebugLevel() {
		return debugLevel;
	}

	public static void setDebugLevel(int level) {
		debugLevel = level;
	}

}
