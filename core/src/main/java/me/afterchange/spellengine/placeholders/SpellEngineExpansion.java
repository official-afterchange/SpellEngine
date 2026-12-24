package me.afterchange.spellengine.placeholders;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;

/**
 * Gives the <code>%spellengine_...%</code> placeholders to PlaceholderAPI. Only to be loaded when it is installed.
 */
public final class SpellEngineExpansion extends PlaceholderExpansion {

	private final String author;
	private final String version;

	public SpellEngineExpansion(@NotNull Plugin plugin) {
		author = String.join(", ", plugin.getPluginMeta().getAuthors());
		version = plugin.getPluginMeta().getVersion();
	}

	@Override
	public @NotNull String getIdentifier() {
		return "spellengine";
	}

	@Override
	public @NotNull String getAuthor() {
		return author;
	}

	@Override
	public @NotNull String getVersion() {
		return version;
	}

	// Kept by "/papi reload": SpellEngine only registers it when it is enabled.
	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public @Nullable String onRequest(@Nullable OfflinePlayer player, @NotNull String params) {
		return SpellPlaceholders.resolve(player == null ? null : player.getPlayer(), params);
	}

}
