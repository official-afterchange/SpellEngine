package me.afterchange.spellengine.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.command.CommandSender;

import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.runtime.Profiler;
import me.afterchange.spellengine.util.text.ComponentUtil;

/**
 * {@code /se profile <start|stop|report>}: measures how long spells, event handlers and passive triggers take.
 * {@code /se profilereport} is kept for {@code /se profile report}.
 */
public class ProfileReportCommand {

	private static final int REPORT_LINES = 10;

	public static void register(PaperCommandManager<CommandSourceStack> manager) {
		Command.Builder<CommandSourceStack> base = manager.commandBuilder("se", "spellengine");
		Command.Builder<CommandSourceStack> profile = base.literal("profile").permission(Perm.COMMAND_PROFILE_REPORT);

		manager.command(profile.literal("start")
			.commandDescription(Description.of("Start measuring how long spells, events and passive triggers take."))
			.handler(ProfileReportCommand::start)
		);
		manager.command(profile.literal("stop")
			.commandDescription(Description.of("Stop measuring (what was measured is kept for the report)."))
			.handler(ProfileReportCommand::stop)
		);
		manager.command(profile.literal("report")
			.commandDescription(Description.of("Show the longest measurements and save the full report to a file."))
			.handler(ProfileReportCommand::report)
		);
		manager.command(base.literal("profilereport")
			.permission(Perm.COMMAND_PROFILE_REPORT)
			.commandDescription(Description.of("Same as /se profile report."))
			.handler(ProfileReportCommand::report)
		);
	}

	private static void start(CommandContext<CommandSourceStack> context) {
		SpellEngine.getInstance().getProfiler().start();
		send(context.sender().getSender(), "Profiling started. Run /se profile report in a few minutes.");
	}

	private static void stop(CommandContext<CommandSourceStack> context) {
		SpellEngine.getInstance().getProfiler().stop();
		send(context.sender().getSender(), "Profiling stopped. /se profile report shows what was measured.");
	}

	private static void report(CommandContext<CommandSourceStack> context) {
		CommandSender sender = context.sender().getSender();
		Profiler profiler = SpellEngine.getInstance().getProfiler();
		boolean wasRunning = profiler.isRunning();

		Profiler.Report report = SpellEngine.getInstance().profilingReport();
		if (report == null) {
			sender.sendMessage(ComponentUtil.getMessageText(Component.text("Could not save the profiling report: see the console.", NamedTextColor.RED)));
			return;
		}
		if (report.entries().isEmpty()) {
			send(sender, wasRunning ? "Nothing was measured yet." : "Profiling is not running: start it with /se profile start.");
			return;
		}

		send(sender, "Profiling over " + report.durationMillis() / 1000 + "s: " + Profiler.format(report.totalMillis()) + "ms in total, "
			+ Profiler.format(report.millisPerTick()) + "ms per tick on average (a tick lasts 50ms). Longest:");
		for (Profiler.Entry entry : report.entries().subList(0, Math.min(REPORT_LINES, report.entries().size())))
			sender.sendMessage(Component.text("  " + entry.key() + ": " + Profiler.format(entry.totalMillis()) + "ms (" + entry.runs()
				+ " runs, " + Profiler.format(entry.averageMillis()) + "ms each)", NamedTextColor.GRAY));
		send(sender, "Full report saved in the plugin folder. Measuring starts again from zero" + (wasRunning ? "." : " when profiling is started."));
	}

	private static void send(CommandSender sender, String message) {
		sender.sendMessage(ComponentUtil.getMessageText(Component.text(message)));
	}

}
