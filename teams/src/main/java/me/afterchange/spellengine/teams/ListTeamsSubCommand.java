package me.afterchange.spellengine.teams;

import java.util.Set;

import org.bukkit.command.CommandSender;

public class ListTeamsSubCommand implements TeamsSubCommand {

	private SpellEngineTeams plugin;
	
	public ListTeamsSubCommand(SpellEngineTeams plugin) {
		this.plugin = plugin;
	}
	
	@Override
	public boolean process(CommandSender sender, String[] args) {
		Set<String> names = this.plugin.getTeamNames();
		sender.sendMessage("Team Names");
		for (String name: names) {
			sender.sendMessage(name);
		}
		return true;
	}

}
