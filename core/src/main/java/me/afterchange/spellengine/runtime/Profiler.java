package me.afterchange.spellengine.runtime;

import org.jetbrains.annotations.ApiStatus;
import java.io.File;
import java.io.IOException;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Comparator;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import org.jetbrains.annotations.NotNull;

/**
 * Measures how long spell casts, event handlers and passive tick triggers take, while it is running
 * ({@code enable-profiling} in general.yml, or {@code /se profile start}).
 * <p>
 * Used on the main thread only.
 */
@ApiStatus.Internal
public final class Profiler {

	private static final double NANOS_PER_MILLI = 1_000_000D;
	private static final double MILLIS_PER_TICK = 50;

	private final Map<String, Long> totalTime = new HashMap<>();
	private final Map<String, Integer> runs = new HashMap<>();

	private boolean running;
	private long since; // when measuring last started, or when the last report was taken
	private long measuredMillis; // time measured before the last stop, since the last report

	/**
	 * Time measured for one key.
	 *
	 * @param key       what was measured, such as {@code Spell:instant.DummySpell-fireball}
	 * @param runs      how many times
	 * @param totalTime the total, in nanoseconds
	 */
	public record Entry(String key, int runs, long totalTime) {

		public double totalMillis() {
			return totalTime / NANOS_PER_MILLI;
		}

		public double averageMillis() {
			return totalMillis() / runs;
		}

	}

	/**
	 * What was measured since profiling started or the last report.
	 *
	 * @param entries        sorted by total time, longest first
	 * @param durationMillis how long it was measured
	 */
	public record Report(List<Entry> entries, long durationMillis) {

		public double totalMillis() {
			return entries.stream().mapToDouble(Entry::totalMillis).sum();
		}

		/**
		 * @return the average time taken per server tick, in milliseconds (a tick lasts 50 ms)
		 */
		public double millisPerTick() {
			double ticks = durationMillis / MILLIS_PER_TICK;
			return ticks <= 0 ? 0 : totalMillis() / ticks;
		}

	}

	/**
	 * Starts measuring, from zero.
	 */
	public void start() {
		reset();
		running = true;
	}

	/**
	 * Stops measuring. What was measured is kept until the next report or start.
	 */
	public void stop() {
		if (!running) return;
		measuredMillis += System.currentTimeMillis() - since;
		running = false;
	}

	public boolean isRunning() {
		return running;
	}

	/**
	 * Adds a measured time, if profiling is running.
	 *
	 * @param nanos the time taken, in nanoseconds
	 */
	public void add(@NotNull String key, long nanos) {
		if (!running) return;
		totalTime.merge(key, nanos, Long::sum);
		runs.merge(key, 1, Integer::sum);
	}

	/**
	 * @return what was measured since profiling started or the last report, then starts measuring again from zero
	 */
	public Report takeReport() {
		List<Entry> entries = new ArrayList<>();
		totalTime.forEach((key, time) -> entries.add(new Entry(key, runs.getOrDefault(key, 1), time)));
		entries.sort(Comparator.comparingLong(Entry::totalTime).reversed());

		long duration = measuredMillis + (running ? System.currentTimeMillis() - since : 0);
		Report report = new Report(entries, duration);
		reset();
		return report;
	}

	/**
	 * Writes a report as a tab-separated file.
	 */
	public static void write(Report report, File file) throws IOException {
		StringBuilder text = new StringBuilder("Key\tRuns\tAvg\tTotal\n");
		for (Entry entry : report.entries())
			text.append(entry.key()).append('\t').append(entry.runs()).append('\t')
				.append(format(entry.averageMillis())).append("ms\t").append(format(entry.totalMillis())).append("ms\n");

		text.append('\n')
			.append("TOTAL TIME: ").append(format(report.totalMillis())).append("ms over ").append(report.durationMillis() / 1000).append("s\n")
			.append("AVERAGE PER TICK: ").append(format(report.millisPerTick())).append("ms (a tick lasts 50ms)\n");

		Files.writeString(file.toPath(), text, StandardCharsets.UTF_8);
	}

	public static String format(double millis) {
		return String.format(java.util.Locale.ROOT, "%.3f", millis);
	}

	/**
	 * @return the total time measured per key, in nanoseconds (the live map)
	 */
	public Map<String, Long> getTotalTimes() {
		return totalTime;
	}

	/**
	 * @return how many times each key was measured (the live map)
	 */
	public Map<String, Integer> getRuns() {
		return runs;
	}

	private void reset() {
		totalTime.clear();
		runs.clear();
		since = System.currentTimeMillis();
		measuredMillis = 0;
	}

}
