package me.afterchange.spellengine.teams;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * The messages of the addon, in MiniMessage format: the {@code messages} section of config.yml, over those of the jar.
 * An empty message is not sent.
 */
final class Messages {

	private final ConfigurationSection messages;
	private final ConfigurationSection defaults;

	Messages(YamlConfiguration config, YamlConfiguration defaultConfig) {
		ConfigurationSection section = config.getConfigurationSection("messages");
		this.messages = section == null ? new YamlConfiguration() : section;

		ConfigurationSection defaultSection = defaultConfig.getConfigurationSection("messages");
		this.defaults = defaultSection == null ? new YamlConfiguration() : defaultSection;
	}

	void send(CommandSender sender, String key, TagResolver... placeholders) {
		String message = messages.getString(key, defaults.getString(key, key));
		if (message.isEmpty()) return;

		sender.sendRichMessage(message, placeholders);
	}

}
