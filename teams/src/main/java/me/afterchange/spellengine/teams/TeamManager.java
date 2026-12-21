package me.afterchange.spellengine.teams;

import java.io.File;
import java.util.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.function.LongSupplier;

import org.jetbrains.annotations.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * The teams and their members. Teams are kept in config.yml and members in members.yml, both saved on each change.
 */
public final class TeamManager {

	public static final Pattern NAME_PATTERN = Pattern.compile("[a-z0-9_-]{1,32}");

	private final Logger logger;

	private final File configFile;
	private final File membersFile;

	private YamlConfiguration config;

	private final Map<String, Team> teams = new TreeMap<>();
	private final Map<UUID, String> members = new HashMap<>();

	// When each player last changed team, since the server started.
	private final Map<UUID, Long> lastChange = new HashMap<>();
	private long changeCooldown;
	private LongSupplier clock = System::currentTimeMillis;

	TeamManager(Logger logger, File configFile, File membersFile) {
		this.logger = logger;
		this.configFile = configFile;
		this.membersFile = membersFile;
	}

	void setClock(LongSupplier clock) {
		this.clock = clock;
	}

	/**
	 * Reads the teams from config.yml and the members from members.yml, replacing what was loaded.
	 *
	 * @param config config.yml, already read
	 */
	void load(YamlConfiguration config) {
		this.config = config;

		changeCooldown = Math.max(0, config.getLong("change-cooldown", 60)) * 1000;

		teams.clear();
		ConfigurationSection section = config.getConfigurationSection("teams");
		if (section != null) {
			for (String key : section.getKeys(false)) {
				String name = key.toLowerCase();
				ConfigurationSection teamSection = section.getConfigurationSection(key);

				if (!NAME_PATTERN.matcher(name).matches()) {
					logger.warning("Team '" + key + "' is skipped: a team name uses only a-z, 0-9, _ and -, at most 32.");
					continue;
				}
				if (teamSection == null) {
					logger.warning("Team '" + key + "' is skipped: it is not a section.");
					continue;
				}
				if (teams.containsKey(name)) {
					logger.warning("Team '" + key + "' is skipped: team names ignore case, and '" + name + "' is already a team.");
					continue;
				}

				teams.put(name, Team.load(name, teamSection));
			}
		}

		for (Team team : teams.values()) {
			for (String ally : List.copyOf(team.getAllies())) {
				if (teams.containsKey(ally)) continue;
				logger.warning("Team '" + team.getName() + "': unknown team '" + ally + "' in allies.");
				team.removeAlly(ally);
			}
		}

		// Members of a team that is not in the config are kept, so a typo there does not empty the team.
		members.clear();
		YamlConfiguration membersConfig = YamlConfiguration.loadConfiguration(membersFile);
		ConfigurationSection membersSection = membersConfig.getConfigurationSection("members");
		if (membersSection != null) {
			for (String key : membersSection.getKeys(false)) {
				String team = membersSection.getString(key);
				if (team == null) continue;

				try {
					members.put(UUID.fromString(key), team.toLowerCase());
				} catch (IllegalArgumentException e) {
					logger.warning("members.yml: '" + key + "' is not a UUID.");
				}
			}
		}

		for (String team : new TreeSet<>(members.values())) {
			if (!teams.containsKey(team))
				logger.warning("members.yml: team '" + team + "' is not in config.yml, its members are in no team.");
		}
	}

	// Teams

	public @Nullable Team getTeam(String name) {
		return teams.get(name.toLowerCase());
	}

	public Collection<Team> getTeams() {
		return Collections.unmodifiableCollection(teams.values());
	}

	/**
	 * Creates a team and saves config.yml.
	 *
	 * @return the team, or null if the name is taken
	 */
	@Nullable Team createTeam(String name) {
		name = name.toLowerCase();
		if (teams.containsKey(name)) return null;

		Team team = new Team(name);
		teams.put(name, team);
		saveTeams();
		return team;
	}

	/**
	 * Deletes a team, takes its members out and removes it from the allies of the others.
	 */
	void deleteTeam(Team team) {
		for (UUID member : getMembers(team))
			new TeamChangeEvent(Bukkit.getOfflinePlayer(member), team, null, TeamChangeEvent.Cause.DELETE).callEvent();

		teams.remove(team.getName());
		for (Team other : teams.values()) other.removeAlly(team.getName());
		members.values().removeIf(team.getName()::equals);

		saveTeams();
		saveMembers();
	}

	/**
	 * Allies two teams, or ends their alliance, and saves config.yml.
	 *
	 * @return whether it changed anything
	 */
	boolean setAllied(Team first, Team second, boolean allied) {
		boolean changed;
		if (allied) {
			changed = first.addAlly(second.getName());
		} else {
			changed = first.removeAlly(second.getName()) | second.removeAlly(first.getName());
		}

		if (changed) saveTeams();
		return changed;
	}

	public boolean areAllied(Team first, Team second) {
		return first.getAllies().contains(second.getName()) || second.getAllies().contains(first.getName());
	}

	// Members

	/**
	 * @return the team of the entity: only players are in teams
	 */
	public @Nullable Team getTeam(@Nullable Entity entity) {
		if (!(entity instanceof Player player)) return null;
		return getTeam(player.getUniqueId());
	}

	public @Nullable Team getTeam(UUID player) {
		String name = members.get(player);
		return name == null ? null : teams.get(name);
	}

	/**
	 * @return the members of the team, online or not
	 */
	public Set<UUID> getMembers(Team team) {
		Set<UUID> result = new HashSet<>();
		for (Map.Entry<UUID, String> entry : members.entrySet())
			if (entry.getValue().equals(team.getName())) result.add(entry.getKey());
		return result;
	}

	/**
	 * Puts a player in a team, or in none, and saves members.yml. Calls a {@link TeamChangeEvent} first.
	 *
	 * @param team the team, or null to take the player out of their team
	 * @return whether the player is now in that team: false if the event was cancelled
	 */
	public boolean setTeam(UUID player, @Nullable Team team) {
		return setTeam(player, team, TeamChangeEvent.Cause.PLUGIN);
	}

	boolean setTeam(UUID player, @Nullable Team team, TeamChangeEvent.Cause cause) {
		if (team != null && teams.get(team.getName()) != team) throw new IllegalArgumentException("Team '" + team.getName() + "' is not loaded");

		Team oldTeam = getTeam(player);
		if (oldTeam == team) return true;

		if (!new TeamChangeEvent(Bukkit.getOfflinePlayer(player), oldTeam, team, cause).callEvent()) return false;

		if (team == null) members.remove(player);
		else members.put(player, team.getName());
		lastChange.put(player, clock.getAsLong());
		saveMembers();
		return true;
	}

	/**
	 * @return in milliseconds, how long the player must still wait to join a team themselves, with /seteams join:
	 * {@code change-cooldown} after their last change of team. 0 if they can.
	 */
	public long getRemainingCooldown(UUID player) {
		Long last = lastChange.get(player);
		if (last == null || changeCooldown <= 0) return 0;
		return Math.max(0, last + changeCooldown - clock.getAsLong());
	}

	// Rules

	public Relation getRelation(@Nullable Entity first, @Nullable Entity second) {
		Team firstTeam = getTeam(first);
		Team secondTeam = getTeam(second);
		if (firstTeam == null || secondTeam == null) return Relation.NONE;

		if (firstTeam == secondTeam) return Relation.TEAMMATE;
		if (areAllied(firstTeam, secondTeam)) return Relation.ALLY;
		return Relation.ENEMY;
	}

	/**
	 * Whether a spell of the caster may not affect the target.
	 * <ul>
	 *     <li>Harmful spells spare teammates (unless the team has friendly fire) and allies.</li>
	 *     <li>Beneficial spells only skip enemies.</li>
	 *     <li>Nothing is blocked when one of them has no team, or when the caster is the target.</li>
	 * </ul>
	 */
	public boolean isBlocked(@Nullable Entity caster, @Nullable Entity target, boolean beneficial) {
		if (caster == null || target == null || caster.equals(target)) return false;

		return switch (getRelation(caster, target)) {
			case NONE -> false;
			case TEAMMATE -> !beneficial && !getTeam(caster).hasFriendlyFire();
			case ALLY -> !beneficial;
			case ENEMY -> beneficial;
		};
	}

	// Saving

	void saveTeams() {
		config.set("teams", null);
		ConfigurationSection section = config.createSection("teams");
		for (Team team : teams.values()) team.save(section.createSection(team.getName()));

		try {
			config.save(configFile);
		} catch (IOException e) {
			logger.log(Level.SEVERE, "Could not save " + configFile.getName(), e);
		}
	}

	void saveMembers() {
		YamlConfiguration membersConfig = new YamlConfiguration();
		ConfigurationSection section = membersConfig.createSection("members");
		members.entrySet().stream()
			.sorted(Map.Entry.comparingByValue())
			.forEach(entry -> section.set(entry.getKey().toString(), entry.getValue()));

		try {
			membersConfig.save(membersFile);
		} catch (IOException e) {
			logger.log(Level.SEVERE, "Could not save " + membersFile.getName(), e);
		}
	}

}
