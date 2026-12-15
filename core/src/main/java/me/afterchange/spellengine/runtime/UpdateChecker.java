package me.afterchange.spellengine.runtime;

import org.jetbrains.annotations.ApiStatus;
import java.net.URI;
import java.math.BigInteger;
import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Supplier;
import java.util.concurrent.CompletableFuture;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.SpellEngine;

/**
 * Looks up the latest SpellEngine release on GitHub and tells the console, and the players with
 * {@code spellengine.update}, when it is newer than the running version.
 */
@ApiStatus.Internal
public class UpdateChecker implements Listener {

	public static final String RELEASES_URL = "https://github.com/official-afterchange/SpellEngine/releases/latest";
	private static final String API_URL = "https://api.github.com/repos/official-afterchange/SpellEngine/releases/latest";

	/** First check after the server has started, then twice a day. */
	private static final long FIRST_CHECK_DELAY_TICKS = 60 * 20;
	private static final long CHECK_INTERVAL_TICKS = 12 * 60 * 60 * 20;
	/** A reload does not check again if the last check is this recent. */
	private static final long MIN_CHECK_INTERVAL_MILLIS = 60 * 60 * 1000;

	private static final HttpClient CLIENT = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(10))
		.followRedirects(HttpClient.Redirect.NORMAL)
		.build();

	private final String currentVersion;
	private final Supplier<CompletableFuture<String>> latestTag;

	private volatile String newerVersion;
	private volatile long lastCheck;

	public UpdateChecker(String currentVersion) {
		this(currentVersion, UpdateChecker::fetchLatestTag);
	}

	@VisibleForTesting
	public UpdateChecker(String currentVersion, Supplier<CompletableFuture<String>> latestTag) {
		this.currentVersion = currentVersion;
		this.latestTag = latestTag;
	}

	/**
	 * Registers the join message and schedules the checks. Scheduled tasks and listeners end with the next unload.
	 */
	public void start() {
		SpellEngine.registerEvents(this);
		MagicScheduler.runRepeating(this::checkIfDue, FIRST_CHECK_DELAY_TICKS, CHECK_INTERVAL_TICKS);
	}

	private void checkIfDue() {
		if (System.currentTimeMillis() - lastCheck < MIN_CHECK_INTERVAL_MILLIS) return;
		check();
	}

	/**
	 * Looks up the latest release off the main thread, then reports it on the main thread if it is newer.
	 */
	public void check() {
		lastCheck = System.currentTimeMillis();

		latestTag.get().whenComplete((tag, error) -> {
			// Offline, rate limited or GitHub down: try again at the next check.
			if (error != null || tag == null) {
				SpellEngine.debug("Could not check for SpellEngine updates: " + (error == null ? "no release found" : error.getMessage()));
				return;
			}

			SpellEngine plugin = SpellEngine.getInstance();
			if (plugin == null || !plugin.isEnabled()) return;

			MagicScheduler.run(() -> found(tag));
		});
	}

	private void found(String tag) {
		String latest = tag.startsWith("v") ? tag.substring(1) : tag;
		if (compareVersions(latest, currentVersion) <= 0 || latest.equals(newerVersion)) return;

		newerVersion = latest;
		SpellEngine.log("A new SpellEngine version is available: " + latest + " (this server runs " + currentVersion + "). Download it at " + RELEASES_URL);

		for (Player player : Bukkit.getOnlinePlayers())
			if (Perm.UPDATE.has(player)) notify(player);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (newerVersion != null && Perm.UPDATE.has(player)) notify(player);
	}

	private void notify(Player player) {
		player.sendMessage(Component.text("A new SpellEngine version is available: ", NamedTextColor.GOLD)
			.append(Component.text(newerVersion, NamedTextColor.YELLOW))
			.append(Component.text(" (this server runs " + currentVersion + "). ", NamedTextColor.GOLD))
			.append(Component.text("[Download]", NamedTextColor.AQUA).clickEvent(ClickEvent.openUrl(RELEASES_URL))));
	}

	/**
	 * @return the newer version found by the last check, or {@code null}
	 */
	public @Nullable String getNewerVersion() {
		return newerVersion;
	}

	private static CompletableFuture<String> fetchLatestTag() {
		HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
			.timeout(Duration.ofSeconds(10))
			.header("Accept", "application/vnd.github+json")
			.header("User-Agent", "SpellEngine-UpdateChecker")
			.GET()
			.build();

		return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
			if (response.statusCode() != 200) return null;

			JsonElement json = JsonParser.parseString(response.body());
			if (!json.isJsonObject()) return null;

			JsonObject release = json.getAsJsonObject();
			return release.has("tag_name") ? release.get("tag_name").getAsString() : null;
		});
	}

	/**
	 * Compares two semantic versions ({@code MAJOR.MINOR.PATCH}, optionally {@code -pre.release} and {@code +build}),
	 * with the precedence rules of <a href="https://semver.org/#spec-item-11">SemVer</a>: numbers first, then a
	 * release comes after its pre-releases, whose identifiers are compared one by one (numbers numerically, before
	 * text). Build metadata is ignored. A leading {@code v} is allowed.
	 *
	 * @return a negative number if {@code a} is older than {@code b}, 0 if they are the same or either cannot be
	 * read (such as the {@code 1.0-Beta-x} versions used before {@code 1.0.0}), a positive number if {@code a} is newer
	 */
	public static int compareVersions(String a, String b) {
		Version va = Version.parse(a);
		Version vb = Version.parse(b);
		if (va == null || vb == null) return 0;

		for (int i = 0; i < 3; i++)
			if (va.numbers[i] != vb.numbers[i]) return Integer.compare(va.numbers[i], vb.numbers[i]);

		// A release comes after its pre-releases.
		boolean releaseA = va.preRelease.length == 0;
		boolean releaseB = vb.preRelease.length == 0;
		if (releaseA || releaseB) return Boolean.compare(releaseA, releaseB);

		int length = Math.min(va.preRelease.length, vb.preRelease.length);
		for (int i = 0; i < length; i++) {
			int result = compareIdentifiers(va.preRelease[i], vb.preRelease[i]);
			if (result != 0) return result;
		}
		return Integer.compare(va.preRelease.length, vb.preRelease.length);
	}

	private static int compareIdentifiers(String a, String b) {
		boolean numericA = a.chars().allMatch(Character::isDigit);
		boolean numericB = b.chars().allMatch(Character::isDigit);
		if (numericA && numericB) return new BigInteger(a).compareTo(new BigInteger(b));
		if (numericA != numericB) return numericA ? -1 : 1;
		return a.compareTo(b);
	}

	private record Version(int[] numbers, String[] preRelease) {

		private static final Pattern SEMVER = Pattern.compile(
			"v?(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:-([0-9a-z-]+(?:\\.[0-9a-z-]+)*))?(?:\\+[0-9a-z-]+(?:\\.[0-9a-z-]+)*)?"
		);

		/**
		 * @return the version, or {@code null} if it is not a semantic version
		 */
		private static @Nullable Version parse(String version) {
			Matcher matcher = SEMVER.matcher(version.trim().toLowerCase(Locale.ROOT));
			if (!matcher.matches()) return null;

			try {
				int[] numbers = {Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3))};
				String preRelease = matcher.group(4);
				return new Version(numbers, preRelease == null ? new String[0] : preRelease.split("\\."));
			} catch (NumberFormatException e) {
				return null;
			}
		}

	}

}
