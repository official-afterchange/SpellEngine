package me.afterchange.spellengine.util.config.usage;

import java.util.*;
import java.util.function.Predicate;

import org.bukkit.configuration.Configuration;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Records which options of the configuration files SpellEngine reads, to report the options a user wrote
 * that nothing reads: usually a typo, or an option of another spell class.
 * <p>
 * Every file is loaded into a {@link TrackedYamlConfiguration}, whose sections record each path read
 * ({@code get}, {@code contains}, {@code getString}...) and each section whose keys are listed
 * ({@code getKeys}, {@code getValues}). {@link me.afterchange.spellengine.util.config.MagicConfig} copies parts of the files
 * into one main configuration: {@link #map} records where each part came from, so reads made through the main
 * configuration count for the file too.
 */
public final class ConfigUsage {

	// A key is close enough to suggest if at most this many edits away (and less than half its length).
	private static final int MAX_SUGGESTION_DISTANCE = 3;

	private final Map<Configuration, Source> sources = new IdentityHashMap<>();
	private final List<Mapping> mappings = new ArrayList<>();
	private Configuration main;

	private boolean recording = true;
	private int paused;

	/**
	 * Where a configuration was loaded from, the keys the user wrote there, and what was read from it.
	 */
	private static final class Source {

		private final String fileName;
		private final List<String> userKeys = new ArrayList<>();
		private final Set<String> sections = new HashSet<>();
		// Sections with "enabled: false": what they hold is not loaded, so not read.
		private final Set<String> disabled = new HashSet<>();
		private final Set<String> reads = new HashSet<>();
		private final Set<String> listed = new HashSet<>();
		private final Set<String> deepListed = new HashSet<>();

		private Source(String fileName) {
			this.fileName = fileName;
		}

	}

	/**
	 * Keys under {@code mainPrefix} in the main configuration were copied from {@code filePrefix} in {@code source}.
	 */
	private record Mapping(String mainPrefix, Source source, String filePrefix) {}

	/**
	 * A key the user wrote that nothing read.
	 *
	 * @param file       the file name, relative to the plugin folder
	 * @param path       the key's path in that file, such as {@code fireball.cooldwn}
	 * @param section    whether the key holds a section (its keys are not reported one by one)
	 * @param suggestion a close option that is read at the same place, or {@code null}
	 */
	public record UnknownOption(String file, String path, boolean section, @Nullable String suggestion) {

		@Override
		public @NotNull String toString() {
			String text = file + ": unused " + (section ? "section" : "option") + " '" + path + "'";
			if (suggestion != null) text += " (did you mean '" + suggestion + "'?)";
			return text;
		}

	}

	/**
	 * Sets the main configuration, into which parts of the files are copied.
	 */
	public void setMain(TrackedYamlConfiguration main) {
		this.main = main;
		sources.put(main, new Source(null));
		main.setUsage(this);
	}

	/**
	 * Tracks a configuration loaded from a file. Call it once the file is loaded: the keys it holds then
	 * are the ones the user wrote.
	 */
	public void addFile(TrackedYamlConfiguration config, String fileName) {
		Source source = new Source(fileName);
		pause();
		try {
			for (String key : config.getKeys(true)) {
				source.userKeys.add(key);
				if (!config.isConfigurationSection(key)) continue;

				source.sections.add(key);
				if (config.isBoolean(key + ".enabled") && !config.getBoolean(key + ".enabled")) source.disabled.add(key);
			}
		} finally {
			resume();
		}
		sources.put(config, source);
		config.setUsage(this);
	}

	/**
	 * Records that the main configuration's {@code mainPrefix} holds the keys of {@code filePrefix} in {@code file}
	 * (an empty prefix for the whole file).
	 */
	public void map(String mainPrefix, TrackedYamlConfiguration file, String filePrefix) {
		Source source = sources.get(file);
		if (source != null) mappings.add(new Mapping(mainPrefix, source, filePrefix));
	}

	/**
	 * Counts everything under a main configuration path as read: for options that are only read in some cases,
	 * such as the settings of a storage type that is not selected.
	 */
	public void markUsed(String mainPath) {
		Source source = main == null ? null : sources.get(main);
		if (source != null) source.deepListed.add(mainPath);
	}

	/**
	 * Stops recording while SpellEngine itself copies or lists keys, which says nothing about options in use.
	 */
	public void pause() {
		paused++;
	}

	public void resume() {
		paused--;
	}

	/**
	 * Stops recording for good: reads after the load do not need to be tracked.
	 */
	public void stop() {
		recording = false;
	}

	void recordRead(Configuration root, String path) {
		Source source = active(root);
		if (source != null) source.reads.add(path);
	}

	void recordListed(Configuration root, String path, boolean deep) {
		Source source = active(root);
		if (source != null) (deep ? source.deepListed : source.listed).add(path);
	}

	private Source active(Configuration root) {
		if (!recording || paused > 0) return null;
		return sources.get(root);
	}

	/**
	 * Lists the keys written in the files that nothing read.
	 *
	 * @param ignored main configuration paths whose keys are not reported, such as spells that failed to load
	 */
	public List<UnknownOption> findUnknownOptions(Predicate<String> ignored) {
		Source mainSource = main == null ? null : sources.get(main);
		List<UnknownOption> unknown = new ArrayList<>();

		for (Source source : sources.values()) {
			if (source.fileName == null) continue;

			List<String> keys = new ArrayList<>(source.userKeys);
			keys.sort(Comparator.naturalOrder());
			Set<String> reported = new HashSet<>();

			for (String key : keys) {
				if (hasAncestorIn(key, reported) || hasAncestorIn(key, source.disabled)) continue;

				String mainPath = toMain(source, key);
				if (mainPath == null) continue;
				if (ignored.test(mainPath)) {
					reported.add(key);
					continue;
				}

				if (isKnown(source, key) || mainSource != null && isKnown(mainSource, mainPath)) continue;

				boolean section = source.sections.contains(key);
				if (section) reported.add(key);
				unknown.add(new UnknownOption(source.fileName, key, section, suggest(source, key, mainSource, mainPath)));
			}
		}

		unknown.sort(Comparator.comparing(UnknownOption::file).thenComparing(UnknownOption::path));
		return unknown;
	}

	/**
	 * A key is known if it was read, or if its parent's keys were listed (they are names, not options),
	 * or if a whole section above it was read at once.
	 */
	private static boolean isKnown(Source source, String path) {
		if (source.reads.contains(path) || source.deepListed.contains(path)) return true;

		String parent = parent(path);
		if (source.listed.contains(parent) || source.deepListed.contains(parent)) return true;

		for (String ancestor = parent; !ancestor.isEmpty(); ancestor = parent(ancestor)) {
			if (source.deepListed.contains(ancestor)) return true;
		}
		return false;
	}

	/**
	 * The path of a file key in the main configuration, through the most specific mapping that covers it.
	 */
	private @Nullable String toMain(Source source, String key) {
		Mapping best = null;
		for (Mapping mapping : mappings) {
			if (mapping.source() != source || !covers(mapping.filePrefix(), key)) continue;
			if (best == null || mapping.filePrefix().length() > best.filePrefix().length()) best = mapping;
		}
		if (best == null) return null;

		String rest = best.filePrefix().isEmpty() ? key : key.substring(best.filePrefix().length());
		if (rest.startsWith(".")) rest = rest.substring(1);
		if (rest.isEmpty()) return best.mainPrefix();
		return best.mainPrefix().isEmpty() ? rest : best.mainPrefix() + "." + rest;
	}

	private static boolean covers(String prefix, String key) {
		return prefix.isEmpty() || key.equals(prefix) || key.startsWith(prefix + ".");
	}

	/**
	 * The closest name read next to the key, in the file or in the main configuration.
	 */
	private static @Nullable String suggest(Source source, String key, @Nullable Source mainSource, String mainPath) {
		String name = name(key);
		Set<String> candidates = new HashSet<>();
		addSiblingReads(source, parent(key), candidates);
		if (mainSource != null) addSiblingReads(mainSource, parent(mainPath), candidates);
		candidates.remove(name);

		String best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (String candidate : candidates) {
			int distance = distance(name.toLowerCase(Locale.ROOT), candidate.toLowerCase(Locale.ROOT));
			if (distance < bestDistance || distance == bestDistance && best != null && candidate.compareTo(best) < 0) {
				best = candidate;
				bestDistance = distance;
			}
		}

		if (best == null) return null;
		if (bestDistance > MAX_SUGGESTION_DISTANCE || bestDistance * 2 > Math.max(name.length(), 2)) return null;
		return best;
	}

	private static void addSiblingReads(Source source, String parent, Set<String> candidates) {
		for (String read : source.reads) {
			if (parent(read).equals(parent)) candidates.add(name(read));
		}
	}

	private static boolean hasAncestorIn(String key, Set<String> paths) {
		for (String ancestor = parent(key); !ancestor.isEmpty(); ancestor = parent(ancestor)) {
			if (paths.contains(ancestor)) return true;
		}
		return false;
	}

	static String parent(String path) {
		int index = path.lastIndexOf('.');
		return index < 0 ? "" : path.substring(0, index);
	}

	private static String name(String path) {
		return path.substring(path.lastIndexOf('.') + 1);
	}

	/**
	 * Damerau-Levenshtein distance (with adjacent transpositions), so {@code cooldwon} is one edit from {@code cooldown}.
	 */
	static int distance(String a, String b) {
		int[][] d = new int[a.length() + 1][b.length() + 1];
		for (int i = 0; i <= a.length(); i++) d[i][0] = i;
		for (int j = 0; j <= b.length(); j++) d[0][j] = j;

		for (int i = 1; i <= a.length(); i++) {
			for (int j = 1; j <= b.length(); j++) {
				int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
				d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
				if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1))
					d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
			}
		}
		return d[a.length()][b.length()];
	}

}
