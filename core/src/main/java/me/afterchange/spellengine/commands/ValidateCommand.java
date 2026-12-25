package me.afterchange.spellengine.commands;

import java.util.List;
import java.util.ArrayList;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;

import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.ValidationReport;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.util.text.ComponentUtil;

public class ValidateCommand {

	// The chat shows the first ones, the console shows them all.
	private static final int MAX_IN_CHAT = 10;

	static void register(PaperCommandManager<CommandSourceStack> manager) {
		manager.command(manager.commandBuilder("se", "spellengine")
			.literal("validate")
			.commandDescription(Description.of("Check the configuration files without reloading SpellEngine."))
			.permission(Perm.COMMAND_VALIDATE)
			.handler(ValidateCommand::validate)
		);
	}

	private static void validate(CommandContext<CommandSourceStack> context) {
		CommandSender sender = context.sender().getSender();
		ValidationReport report = SpellEngine.getInstance().validate();

		if (report.isClean()) {
			sender.sendMessage(ComponentUtil.getMessageText(Component.text("No problem found: " + count(report.spells(), "spell") + " would load.")));
			return;
		}

		List<Line> lines = lines(report);
		sender.sendMessage(ComponentUtil.getMessageText(Component.text(summary(report))));

		boolean inChat = sender instanceof Player;
		int shown = inChat ? Math.min(lines.size(), MAX_IN_CHAT) : lines.size();
		for (Line line : lines.subList(0, shown)) sender.sendMessage(Component.text("- " + line.text(), line.color()));
		if (!inChat) return;

		if (shown < lines.size()) sender.sendMessage(Component.text("... and " + (lines.size() - shown) + " more, in the console.", NamedTextColor.GRAY));
		MagicLog.log("/se validate by " + sender.getName() + ": " + summary(report));
		for (Line line : lines) MagicLog.error("- " + line.text());
	}

	record Line(String text, TextColor color) {}

	/**
	 * The most serious first.
	 */
	static List<Line> lines(ValidationReport report) {
		List<Line> lines = new ArrayList<>();
		report.problems().forEach(problem -> lines.add(new Line(problem, NamedTextColor.RED)));
		report.unknownOptions().forEach(option -> lines.add(new Line(option.toString(), NamedTextColor.YELLOW)));
		report.deprecations().forEach(deprecation -> lines.add(new Line(deprecation, NamedTextColor.GRAY)));
		return lines;
	}

	static String summary(ValidationReport report) {
		List<String> parts = new ArrayList<>();
		if (!report.problems().isEmpty()) parts.add(count(report.problems().size(), "problem"));
		if (!report.unknownOptions().isEmpty()) parts.add(count(report.unknownOptions().size(), "unused option"));
		if (!report.deprecations().isEmpty()) parts.add(count(report.deprecations().size(), "deprecated feature"));
		return String.join(", ", parts) + " found. " + count(report.spells(), "spell") + " would load.";
	}

	private static String count(int number, String what) {
		return number + " " + what + (number == 1 ? "" : "s");
	}

}
