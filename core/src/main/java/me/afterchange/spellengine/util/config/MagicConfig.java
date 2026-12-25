package me.afterchange.spellengine.util.config;

import java.io.File;
import java.nio.file.Path;
import java.util.Set;
import java.util.Arrays;
import java.util.List;
import java.io.FilenameFilter;

import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.runtime.ErrorReporter;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.usage.ConfigUsage;
import me.afterchange.spellengine.util.config.usage.TrackedYamlConfiguration;
import me.afterchange.spellengine.runtime.MagicLog;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public class MagicConfig {

	private static final FilenameFilter FILENAME_FILTER = (File dir, String name) -> name.startsWith("spell") && name.endsWith(".yml");
	private static final FilenameFilter DIRECTORY_FILTER = (File dir, String name) -> name.startsWith("spells");

	private YamlConfiguration mainConfig;
	private YamlConfiguration defaultSpellConfig;

	// Tracks which options are read, to report the ones nothing reads.
	private final ConfigUsage usage = new ConfigUsage();

	// Spell templates of every file, filled in once all the spells are loaded.
	private final SpellTemplates templates = new SpellTemplates();

	public MagicConfig() {
		try {
			File folder = SpellEngine.getInstance().getDataFolder();

			// Load main config
			TrackedYamlConfiguration main = new TrackedYamlConfiguration();
			mainConfig = main;
			mainConfig.createSection("general");
			mainConfig.createSection("mana");
			mainConfig.createSection("spells");
			usage.setMain(main);

			// Load general
			File generalConfigFile = new File(folder, "general.yml");
			if (generalConfigFile.exists()) {
				TrackedYamlConfiguration generalConfig = new TrackedYamlConfiguration();
				try {
					generalConfig.load(generalConfigFile);
					copyFile(generalConfig, "general.yml", "general");
				} catch (Exception e) {
					reportBrokenFile("general.yml", e);
				}
			}

			// Load mana
			File manaConfigFile = new File(folder, "mana.yml");
			if (manaConfigFile.exists()) {
				TrackedYamlConfiguration manaConfig = new TrackedYamlConfiguration();
				try {
					manaConfig.load(manaConfigFile);
					copyFile(manaConfig, "mana.yml", "mana");
				} catch (Exception e) {
					reportBrokenFile("mana.yml", e);
				}
			}

			// Load no magic zones
			File zonesConfigFile = new File(folder, "zones.yml");
			if (zonesConfigFile.exists()) {
				TrackedYamlConfiguration zonesConfig = new TrackedYamlConfiguration();
				try {
					zonesConfig.load(zonesConfigFile);
					copyFile(zonesConfig, "zones.yml", "no-magic-zones");
				} catch (Exception e) {
					reportBrokenFile("zones.yml", e);
				}
			}

			// Load default spell values
			File defaultsConfigFile = new File(folder, "defaults.yml");
			if (defaultsConfigFile.exists()) {
				defaultSpellConfig = new YamlConfiguration();

				try {
					defaultSpellConfig.load(defaultsConfigFile);
				} catch (Exception e) {
					reportBrokenFile("defaults.yml", e);
				}
			}

			// Load spells and folders
			loadSpellDirectory(folder);

			// Load mini configs
			File spellConfigsFolder = new File(folder, "spellconfigs");
			if (spellConfigsFolder.exists()) loadSpellConfigs(spellConfigsFolder);

			// Spells that use a template become the spells it creates.
			usage.pause();
			try {
				templates.expand(main, usage);
			} finally {
				usage.resume();
			}
		} catch (Exception ex) {
			ErrorReporter.report(ex);
		}
	}

	private static void reportBrokenFile(String fileName, Exception e) {
		String message = "Error loading config file " + fileName;
		if (DryRun.isRunning()) {
			MagicLog.error(message + ":", e);
			return;
		}
		MagicLog.error(message);
		ErrorReporter.report(e);
	}

	private void loadSpellDirectory(File directory) {
		// Sorted by name: when two files define the same spell, the last one wins, and listFiles has no order.
		File[] files = sorted(directory.listFiles(FILENAME_FILTER));
		if (files != null) {
			for (File file : files) {
				if (!file.isFile()) continue;
				loadSpellFiles(file);
			}
		}

		files = sorted(directory.listFiles(DIRECTORY_FILTER));
		if (files != null) {
			for (File file : files) {
				if (!file.isDirectory()) continue;
				loadSpellDirectory(file);
			}
		}
	}

	private static File[] sorted(File[] files) {
		if (files != null) Arrays.sort(files);
		return files;
	}

	private void loadSpellFiles(File spellConfigFile) {
		TrackedYamlConfiguration spellConfig = new TrackedYamlConfiguration();
		try {
			spellConfig.load(spellConfigFile);
			usage.addFile(spellConfig, relativeName(spellConfigFile));

			usage.pause();
			try {
				for (String key : spellConfig.getKeys(false)) {
					if (key.equals(SpellTemplates.SECTION)) {
						templates.add(spellConfig, relativeName(spellConfigFile));
						continue;
					}
					if (initSection("magic-items", key, spellConfig)) continue;
					if (initSection("variables", key, spellConfig)) continue;
					if (initSection("recipes", key, spellConfig)) continue;
					if (initSection("modifiers", key, spellConfig)) continue;
					if (initSection("tag-modifiers", key, spellConfig)) continue;
					mainConfig.set("spells." + key, spellConfig.get(key));
					usage.map("spells." + key, spellConfig, key);
				}
			} finally {
				usage.resume();
			}
		} catch (Exception e) {
			reportBrokenFile(relativeName(spellConfigFile), e);
		}
	}

	private boolean initSection(String name, String key, TrackedYamlConfiguration spellConfig) {
		if (!key.equals(name)) return false;
		ConfigurationSection sec = mainConfig.getConfigurationSection("general." + name);
		if (sec == null) sec = mainConfig.createSection("general." + name);
		for (String sectionKey : spellConfig.getConfigurationSection(name).getKeys(false)) {
			sec.set(sectionKey, spellConfig.get(name + "." + sectionKey));
			usage.map("general." + name + "." + sectionKey, spellConfig, name + "." + sectionKey);
		}
		return true;
	}

	/**
	 * Copies every key of a file under {@code prefix} in the main configuration.
	 */
	private void copyFile(TrackedYamlConfiguration file, String fileName, String prefix) {
		usage.addFile(file, fileName);
		usage.map(prefix, file, "");

		usage.pause();
		try {
			for (String key : file.getKeys(true)) {
				mainConfig.set(prefix + "." + key, file.get(key));
			}
		} finally {
			usage.resume();
		}
	}

	/**
	 * A file's path relative to the plugin folder, for messages.
	 */
	private static String relativeName(File file) {
		Path folder = SpellEngine.getInstance().getDataFolder().toPath().toAbsolutePath();
		Path path = file.toPath().toAbsolutePath();
		return (path.startsWith(folder) ? folder.relativize(path) : path.getFileName()).toString().replace(File.separatorChar, '/');
	}

	/**
	 * Counts every option under {@code path} as used, for options that are only read in some cases
	 * (otherwise they would be reported as unknown).
	 */
	public void markUsed(String path) {
		usage.markUsed(path);
	}

	/**
	 * Tracks which options are read, to report the ones nothing reads.
	 */
	public ConfigUsage getUsage() {
		return usage;
	}

	private void loadSpellConfigs(File folder) {
		YamlConfiguration conf;
		String name;
		File[] files = sorted(folder.listFiles());
		if (files == null) return;
		for (File file : files) {
			if (file.isDirectory()) {
				// Recurse into folders
				loadSpellConfigs(file);
				continue;
			}

			if (!file.getName().endsWith(".yml")) continue;

			name = file.getName().replace(".yml", "");
			TrackedYamlConfiguration tracked = new TrackedYamlConfiguration();
			conf = tracked;
			try {
				conf.load(file);
				usage.addFile(tracked, relativeName(file));
				usage.map("spells." + name, tracked, "");

				usage.pause();
				try {
					for (String key : conf.getKeys(false)) {
						mainConfig.set("spells." + name + '.' + key, conf.get(key));
					}
				} finally {
					usage.resume();
				}
			} catch (Exception e) {
				MagicLog.error("Error reading spell config file: " + file.getName(), e);
			}
		}
	}

	public YamlConfiguration getMainConfig() {
		return mainConfig;
	}

	public boolean isLoaded() {
		return mainConfig.contains("general") && mainConfig.contains("spells");
	}

	public boolean contains(String path) {
		return mainConfig.contains(path);
	}

	public Object get(String path) {
		return mainConfig.get(path);
	}

	public boolean isInt(String path) {
		return mainConfig.isInt(path);
	}

	public int getInt(String path) {
		return mainConfig.getInt(path);
	}

	public int getInt(String path, int def) {
		return mainConfig.getInt(path, def);
	}

	public boolean isLong(String path) {
		return mainConfig.isLong(path);
	}

	public long getLong(String path, long def) {
		return mainConfig.getLong(path, def);
	}

	public boolean isDouble(String path) {
		return mainConfig.isInt(path) || mainConfig.isDouble(path);
	}

	public double getDouble(String path) {
		if (mainConfig.contains(path) && mainConfig.isInt(path)) return mainConfig.getInt(path);
		return mainConfig.getDouble(path);
	}

	public double getDouble(String path, double def) {
		if (mainConfig.contains(path) && mainConfig.isInt(path)) return mainConfig.getInt(path);
		return mainConfig.getDouble(path, def);
	}

	public boolean isBoolean(String path) {
		return mainConfig.isBoolean(path);
	}

	public boolean getBoolean(String path, boolean def) {
		return mainConfig.getBoolean(path, def);
	}

	public boolean isString(String path) {
		return mainConfig.contains(path) && mainConfig.isString(path);
	}

	public String getString(String path, String def) {
		if (!mainConfig.contains(path)) return def;
		return mainConfig.get(path).toString();
	}

	public boolean isList(String path) {
		return mainConfig.contains(path) && mainConfig.isList(path);
	}

	public List<Integer> getIntList(String path, List<Integer> def) {
		if (!mainConfig.contains(path)) return def;
		return mainConfig.getIntegerList(path);
	}

	public List<Byte> getByteList(String path, List<Byte> def) {
		if (!mainConfig.contains(path)) return def;
		return mainConfig.getByteList(path);
	}

	public List<String> getStringList(String path, List<String> def) {
		if (!mainConfig.contains(path)) return def;
		return mainConfig.getStringList(path);
	}

	public List<?> getList(String path, List<?> def) {
		if (!mainConfig.contains(path)) return def;
		return mainConfig.getList(path);
	}

	public Set<String> getKeys(String path) {
		if (!mainConfig.contains(path)) return null;
		if (!mainConfig.isConfigurationSection(path)) return null;
		return mainConfig.getConfigurationSection(path).getKeys(false);
	}

	public boolean isSection(String path) {
		return mainConfig.contains(path) && mainConfig.isConfigurationSection(path);
	}

	public ConfigurationSection getSection(String path) {
		if (mainConfig.contains(path)) return mainConfig.getConfigurationSection(path);
		return null;
	}

	public Set<String> getSpellKeys() {
		if (mainConfig == null) return null;
		if (!mainConfig.contains("spells")) return null;
		if (!mainConfig.isConfigurationSection("spells")) return null;
		return mainConfig.getConfigurationSection("spells").getKeys(false);
	}

	public ConfigurationSection getDefaults(Class<?> type) {
		if (defaultSpellConfig == null) return null;

		String spellClass = type.getCanonicalName();

		ConfigurationSection defaults = defaultSpellConfig.getConfigurationSection(spellClass);
		if (defaults != null || !spellClass.startsWith("me.afterchange.spellengine.spells"))
			return defaults;

		// Check shortened spell class.
		return defaultSpellConfig.getConfigurationSection(spellClass.substring("me.afterchange.spellengine.spells".length()));
	}

}
