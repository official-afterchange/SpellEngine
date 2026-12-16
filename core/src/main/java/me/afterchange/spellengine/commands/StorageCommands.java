package me.afterchange.spellengine.commands;

import java.util.List;
import java.util.logging.Level;

import org.jetbrains.annotations.NotNull;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.command.CommandSender;

import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.standard.StringParser;
import org.incendo.cloud.suggestion.SuggestionProvider;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.Perm;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.StorageMigration;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class StorageCommands {

	private static final CloudKey<String> SOURCE_KEY = CloudKey.of("source", String.class);

	static void register(@NotNull PaperCommandManager<CommandSourceStack> manager) {
		manager.command(manager.commandBuilder("se", "spellengine")
			.literal("storage")
			.literal("migrate")
			.required(
				SOURCE_KEY,
				StringParser.stringParser(),
				Description.of("The storage type to copy the spellbooks from: txt, sqlite or mysql."),
				SuggestionProvider.suggestingStrings(List.of("txt", "sqlite", "mysql"))
			)
			.commandDescription(Description.of("Copy the spellbooks of another storage type into the one in use."))
			.permission(Perm.COMMAND_STORAGE_MIGRATE)
			.handler(StorageCommands::migrate)
		);
	}

	private static void migrate(CommandContext<CommandSourceStack> context) {
		CommandSender sender = context.sender().getSender();
		String source = context.get(SOURCE_KEY);

		try {
			StorageMigration.migrate(source).whenComplete((result, error) -> {
				if (error != null) {
					Throwable cause = error.getCause() != null ? error.getCause() : error;
					MagicLog.log(Level.SEVERE, "Could not migrate the spellbooks from '" + source + "'.", cause);
					sender.sendMessage(ComponentUtil.getMessageText(Component.text("Migration failed: " + cause.getMessage() + " See the console.", NamedTextColor.RED)));
					return;
				}

				sender.sendMessage(ComponentUtil.getMessageText(Component.text("Copied " + result.imported() + " spellbook(s) from '"
					+ source + "' to '" + SpellEngine.services().getStorageType() + "' (" + result.merged() + " merged with existing ones).")));
			});
		} catch (IllegalArgumentException | IllegalStateException e) {
			sender.sendMessage(ComponentUtil.getMessageText(Component.text(e.getMessage(), NamedTextColor.RED)));
			return;
		}

		sender.sendMessage(ComponentUtil.getMessageText(Component.text("Copying the spellbooks from '" + source + "' to '"
			+ SpellEngine.services().getStorageType() + "'...")));
	}

}
