package me.afterchange.spellengine.teams;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.ConditionsLoadingEvent;
import me.afterchange.spellengine.util.managers.ConditionManager;
import me.afterchange.spellengine.teams.conditions.InTeamCondition;
import me.afterchange.spellengine.teams.conditions.AllyTeamCondition;
import me.afterchange.spellengine.teams.conditions.SameTeamCondition;

/**
 * Teams for SpellEngine spells: harmful spells spare teammates and allies, beneficial spells skip enemies.
 */
public class SpellEngineTeams extends JavaPlugin implements Listener {

	private static SpellEngineTeams instance;

	private TeamManager teamManager;
	private Messages messages;

	@Override
	public void onEnable() {
		instance = this;
		teamManager = new TeamManager(getLogger(), new File(getDataFolder(), "config.yml"), new File(getDataFolder(), "members.yml"));
		reload();

		PluginCommand command = getCommand("spellengineteams");
		if (command != null) {
			TeamsCommand executor = new TeamsCommand(this);
			command.setExecutor(executor);
			command.setTabCompleter(executor);
		}

		// SpellEngine loads its conditions a tick after it is enabled, and on each /se reload.
		getServer().getPluginManager().registerEvents(this, this);
	}

	/**
	 * Reads config.yml and members.yml again.
	 */
	public void reload() {
		saveDefaultConfig();

		// Read without the jar's defaults: a team deleted from the file must stay deleted.
		YamlConfiguration config = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "config.yml"));
		teamManager.load(config);
		messages = new Messages(config, defaultConfig());
	}

	private YamlConfiguration defaultConfig() {
		// Closed after reading: each reload opened it again.
		try (InputStream stream = getResource("config.yml")) {
			if (stream == null) return new YamlConfiguration();
			return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
		} catch (IOException e) {
			return new YamlConfiguration();
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSpellTarget(SpellTargetEvent event) {
		if (teamManager.isBlocked(event.getCaster(), event.getTarget(), event.getSpell().isBeneficial()))
			event.setCancelled(true);
	}

	@EventHandler
	public void onConditionsLoading(ConditionsLoadingEvent event) {
		ConditionManager manager = event.getConditionManager();
		manager.addCondition(InTeamCondition.class);
		manager.addCondition(SameTeamCondition.class);
		manager.addCondition(AllyTeamCondition.class);
	}

	public TeamManager getTeamManager() {
		return teamManager;
	}

	Messages getMessages() {
		return messages;
	}

	@Override
	public void onDisable() {
		if (instance == this) instance = null;
	}

	/**
	 * @return the team manager of the enabled addon
	 * @throws IllegalStateException if the addon is not enabled
	 */
	public static TeamManager teams() {
		if (instance == null) throw new IllegalStateException("SpellEngineTeams is not enabled");
		return instance.getTeamManager();
	}

}
