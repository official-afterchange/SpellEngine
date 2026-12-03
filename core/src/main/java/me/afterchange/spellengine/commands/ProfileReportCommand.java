package me.afterchange.spellengine.commands;

import net.kyori.adventure.text.Component;

import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;

public class ProfileReportCommand {

	public static void register(PaperCommandManager<CommandSourceStack> manager) {
		manager.command(manager.commandBuilder("se", "spellengine")
			.literal("profilereport")
			.commandDescription(Description.of("Save profile report to a file."))
			.permission(Perm.COMMAND_PROFILE_REPORT)
			.handler(ProfileReportCommand::profileReport)
		);
	}

	private static void profileReport(CommandContext<CommandSourceStack> context) {
		SpellEngine.profilingReport();

		context.sender().getSender().sendMessage(Util.getMessageText(Component.text("Created profiling report.")));
	}

}
