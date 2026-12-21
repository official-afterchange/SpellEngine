package me.afterchange.spellengine.teams;

import java.util.Set;
import java.util.TreeSet;
import java.util.Collections;

import org.bukkit.configuration.ConfigurationSection;

/**
 * A team, as written under {@code teams.<name>} in config.yml. Its members are kept by the {@link TeamManager}.
 */
public final class Team {

	private final String name;

	private String displayName;
	private boolean friendlyFire;
	private boolean open;

	private final Set<String> allies = new TreeSet<>();

	Team(String name) {
		this.name = name;
		this.displayName = name;
	}

	static Team load(String name, ConfigurationSection section) {
		Team team = new Team(name);
		team.displayName = section.getString("display-name", name);
		team.friendlyFire = section.getBoolean("friendly-fire", false);
		team.open = section.getBoolean("open", false);
		for (String ally : section.getStringList("allies")) team.allies.add(ally.toLowerCase());
		team.allies.remove(name);
		return team;
	}

	void save(ConfigurationSection section) {
		section.set("display-name", displayName);
		section.set("friendly-fire", friendlyFire);
		section.set("open", open);
		section.set("allies", allies.isEmpty() ? null : allies.stream().toList());
	}

	/**
	 * @return the id of the team, lower case, used in commands and conditions
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return the name shown to players, in MiniMessage format
	 */
	public String getDisplayName() {
		return displayName;
	}

	void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	/**
	 * @return whether teammates can hit each other with harmful spells
	 */
	public boolean hasFriendlyFire() {
		return friendlyFire;
	}

	void setFriendlyFire(boolean friendlyFire) {
		this.friendlyFire = friendlyFire;
	}

	/**
	 * @return whether players can join the team themselves, with /seteams join
	 */
	public boolean isOpen() {
		return open;
	}

	void setOpen(boolean open) {
		this.open = open;
	}

	/**
	 * @return the names of the teams this team lists as allies; an alliance counts both ways
	 */
	public Set<String> getAllies() {
		return Collections.unmodifiableSet(allies);
	}

	boolean addAlly(String team) {
		return !team.equals(name) && allies.add(team);
	}

	boolean removeAlly(String team) {
		return allies.remove(team);
	}

}
