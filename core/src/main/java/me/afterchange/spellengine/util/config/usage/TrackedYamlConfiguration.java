package me.afterchange.spellengine.util.config.usage;

import java.util.Map;
import java.util.Set;

import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A YAML configuration whose sections tell a {@link ConfigUsage} which paths are read and which sections are listed.
 * Until {@link ConfigUsage#addFile} or {@link ConfigUsage#setMain} is called, it records nothing.
 */
public class TrackedYamlConfiguration extends YamlConfiguration {

	private ConfigUsage usage;

	void setUsage(ConfigUsage usage) {
		this.usage = usage;
	}

	ConfigUsage getUsage() {
		return usage;
	}

	@Override
	public @Nullable Object get(@NotNull String path, @Nullable Object def) {
		if (usage != null) usage.recordRead(this, path);
		return super.get(path, def);
	}

	@Override
	public @NotNull Set<String> getKeys(boolean deep) {
		if (usage != null) usage.recordListed(this, "", deep);
		return super.getKeys(deep);
	}

	@Override
	public @NotNull Map<String, Object> getValues(boolean deep) {
		if (usage != null) usage.recordListed(this, "", true);
		return super.getValues(deep);
	}

	@Override
	public @NotNull ConfigurationSection createSection(@NotNull String path) {
		return TrackedSection.create(this, path, super::createSection);
	}

	/**
	 * A section of a {@link TrackedYamlConfiguration}, that creates tracked sections in turn.
	 */
	static final class TrackedSection extends MemorySection {

		private TrackedSection(ConfigurationSection parent, String path) {
			super(parent, path);
		}

		/**
		 * Creates a tracked child section for a single key, or lets Bukkit walk a dotted path (which calls back here).
		 */
		static ConfigurationSection create(MemorySection parent, String path, java.util.function.Function<String, ConfigurationSection> walk) {
			if (path.indexOf(parent.getRoot().options().pathSeparator()) >= 0) return walk.apply(path);

			TrackedSection section = new TrackedSection(parent, path);
			parent.set(path, section);
			return section;
		}

		private ConfigUsage usage() {
			return getRoot() instanceof TrackedYamlConfiguration root ? root.getUsage() : null;
		}

		@Override
		public @Nullable Object get(@NotNull String path, @Nullable Object def) {
			ConfigUsage usage = usage();
			if (usage != null) usage.recordRead(getRoot(), createPath(this, path));
			return super.get(path, def);
		}

		@Override
		public @NotNull Set<String> getKeys(boolean deep) {
			ConfigUsage usage = usage();
			if (usage != null) usage.recordListed(getRoot(), getCurrentPath(), deep);
			return super.getKeys(deep);
		}

		@Override
		public @NotNull Map<String, Object> getValues(boolean deep) {
			// The values are handed over whole (to EffectLib, item parsers...): everything below counts as read.
			ConfigUsage usage = usage();
			if (usage != null) usage.recordListed(getRoot(), getCurrentPath(), true);
			return super.getValues(deep);
		}

		@Override
		public @NotNull ConfigurationSection createSection(@NotNull String path) {
			return create(this, path, super::createSection);
		}

	}

}
