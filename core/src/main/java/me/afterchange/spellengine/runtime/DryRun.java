package me.afterchange.spellengine.runtime;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;

import me.afterchange.spellengine.SpellEngineServices;

/**
 * A load made only to check the configuration files, while SpellEngine keeps running with the current one. On the
 * thread that makes it, until it ends:
 * <ul>
 *     <li>{@link me.afterchange.spellengine.SpellEngine#services()} gives the services being checked;</li>
 *     <li>{@link MagicEvents}, {@link MagicScheduler} and {@link me.afterchange.spellengine.util.SharedResource} do nothing;</li>
 *     <li>the warnings and errors are kept for the report instead of being logged.</li>
 * </ul>
 * The other threads see no difference. A spell that does something else than reading its options while it loads (such
 * as casting, or changing a static field) must not do it when {@link #isRunning()}.
 */
@ApiStatus.Internal
public final class DryRun {

	private static volatile DryRun current;

	private final Thread thread = Thread.currentThread();
	private final SpellEngineServices services;
	private final List<String> problems = new ArrayList<>();

	private DryRun(SpellEngineServices services) {
		this.services = services;
	}

	/**
	 * Runs a load as a dry run, on the main thread.
	 * @param services the services it fills
	 * @param load the load
	 * @return the warnings and errors it reported, in order
	 */
	@NotNull
	public static List<String> run(@NotNull SpellEngineServices services, @NotNull Runnable load) {
		if (current != null) throw new IllegalStateException("A dry run is already running.");

		DryRun run = new DryRun(services);
		current = run;
		try {
			load.run();
		} catch (Exception | LinkageError e) {
			run.problems.add("The load stopped on an error: " + describe(e));
		} finally {
			current = null;
		}
		return run.problems;
	}

	/**
	 * @return whether the current thread is making a dry run
	 */
	public static boolean isRunning() {
		return get() != null;
	}

	/**
	 * @return the services of the dry run made by the current thread, or null
	 */
	@Nullable
	public static SpellEngineServices services() {
		DryRun run = get();
		return run == null ? null : run.services;
	}

	/**
	 * @return whether a dry run kept the problem, which is then not to be logged
	 */
	static boolean report(Supplier<String> problem) {
		DryRun run = get();
		if (run == null) return false;
		run.problems.add(problem.get());
		return true;
	}

	@Nullable
	private static DryRun get() {
		DryRun run = current;
		return run != null && run.thread == Thread.currentThread() ? run : null;
	}

	/**
	 * An exception in one message, without its stack trace: its deepest cause says what is wrong.
	 */
	static String describe(Throwable throwable) {
		Throwable cause = throwable;
		while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();

		String message = cause.getMessage();
		// Not clear without its type, such as "5" or "null".
		boolean unclear = message == null || !message.contains(" ");
		return unclear ? cause.toString() : message.strip();
	}

}
