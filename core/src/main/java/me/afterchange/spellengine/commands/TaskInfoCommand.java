package me.afterchange.spellengine.commands;

import org.bukkit.Bukkit;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;
import me.afterchange.spellengine.util.text.ComponentUtil;

public class TaskInfoCommand {

	public static void register(PaperCommandManager<CommandSourceStack> manager) {
		manager.command(manager.commandBuilder("se", "spellengine")
			.literal("taskinfo")
			.commandDescription(Description.of("Display info for the tasks currently scheduled by SpellEngine."))
			.permission(Perm.COMMAND_TASKINFO)
			.handler(TaskInfoCommand::taskInfo)
		);
	}

	private static void taskInfo(CommandContext<CommandSourceStack> context) {
		long pluginTasks = Bukkit.getScheduler().getPendingTasks().stream()
			.filter(task -> SpellEngine.getInstance().equals(task.getOwner()))
			.count();

		int effectLibTasks = SpellEngine.services().getEffectManager().getEffects().size();
		VolatileCodeHandle handler = SpellEngine.services().getVolatileCodeHandler();

		context.sender().getSender().sendMessage(ComponentUtil.getMessageText(
			Component.text()
				.content("Tasks:")
				.appendNewline()
				.append(Component.text(" * Bukkit Scheduler - ").append(number(pluginTasks)))
				.appendNewline()
				.append(Component.text(" * Entity Scheduler - ").append(number(handler.countEntitySchedulerTasks())))
				.appendNewline()
				.append(Component.text(" * Global Region Scheduler - ").append(number(handler.countGlobalRegionSchedulerTasks())))
				.appendNewline()
				.append(Component.text(" * EffectLib - ").append(number(effectLibTasks)))
		));
	}

	private static Component number(long number) {
		if (number < 0) return Component.text("?", NamedTextColor.RED);
		return Component.text(number, number > 0 ? NamedTextColor.GREEN : NamedTextColor.GRAY);
	}

}
