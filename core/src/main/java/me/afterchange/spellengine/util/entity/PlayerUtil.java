package me.afterchange.spellengine.util.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PlayerUtil {

	private PlayerUtil() {
	}

	// Names of online players to their UUID without dashes, for data saved by player name.
	private static final Map<String, String> uniqueIds = new HashMap<>();

	public static String getUniqueId(Player player) {
		String uid = player.getUniqueId().toString().replace("-", "");
		uniqueIds.put(player.getName(), uid);
		return uid;
	}

	/**
	 * Forgets a player who left, so the map only holds online players.
	 */
	public static void forgetUniqueId(String playerName) {
		uniqueIds.remove(playerName);
	}

	public static String getUniqueId(String playerName) {
		if (uniqueIds.containsKey(playerName)) return uniqueIds.get(playerName);
		Player player = Bukkit.getPlayerExact(playerName);
		if (player != null) return getUniqueId(player);
		return null;
	}

	/**
	 * Finds the online player a command names: the one with this exact name, otherwise the only one whose
	 * name starts with it.
	 *
	 * @return the player, or null if none or several match
	 */
	public static Player matchSinglePlayer(String name) {
		Player exact = Bukkit.getPlayerExact(name);
		if (exact != null) return exact;

		List<Player> players = Bukkit.matchPlayer(name);
		return players.size() == 1 ? players.getFirst() : null;
	}

	public static void forEachPlayerOnline(Consumer<? super Player> consumer) {
		Bukkit.getOnlinePlayers().forEach(consumer);
	}

	public static void addExperience(Player player, int amount) {
		player.setExperienceLevelAndProgress(Math.max(player.calculateTotalExperiencePoints() + amount, 0));
	}

	public static void setSkin(Player player, String skin, String signature) {
		PlayerProfile profile = player.getPlayerProfile();
		profile.setProperty(new ProfileProperty("textures", skin, signature));
		player.setPlayerProfile(profile);
	}

}
