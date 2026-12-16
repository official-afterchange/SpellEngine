package me.afterchange.spellengine.storage;

import java.io.File;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.storage.types.NoStorage;
import me.afterchange.spellengine.storage.types.TXTFileStorage;
import me.afterchange.spellengine.storage.types.DatabaseStorage;
import me.afterchange.spellengine.storage.databases.MySQLDatabase;
import me.afterchange.spellengine.storage.databases.SQLiteDatabase;

/**
 * Creates the spellbook storage set in the {@code storage} section of general.yml.
 */
public final class StorageFactory {

	private static final String PATH = "general.storage.";

	private final SpellEngine plugin;
	private final MagicConfig config;

	/**
	 * The storage set in general.yml, and its type.
	 * @param handler the storage, not initialized
	 * @param type txt, sqlite, mysql or none
	 */
	public record Configured(StorageHandler handler, String type) {}

	public StorageFactory(@NotNull SpellEngine plugin, @NotNull MagicConfig config) {
		this.plugin = plugin;
		this.config = config;
	}

	/**
	 * Creates the storage set in general.yml, without initializing it. Falls back to text files if its settings are
	 * invalid.
	 */
	@NotNull
	public Configured createConfigured() {
		String type = config.getString(PATH + "type", "txt").toLowerCase();
		// Read whatever the type, so that it is not reported as unused with 'none'.
		config.getString(PATH + "table-prefix", "spellengine_");

		// The settings of the other storage types are not read, but they are not mistakes either.
		for (String other : List.of("sqlite", "mysql"))
			if (!other.equals(type)) config.markUsed(PATH + other);

		if (type.equals("none")) {
			MagicLog.log("...spellbooks are not saved (storage type 'none')...");
			return new Configured(new NoStorage(plugin), type);
		}

		try {
			AsyncStorageHandler storage = create(type);
			if (!type.equals("txt")) MagicLog.log("...using " + type + " storage...");
			return new Configured(storage, type);
		} catch (IllegalArgumentException e) {
			MagicLog.error(e.getMessage() + " Or use 'none' to save no spellbooks. Using txt storage.");
			return new Configured(new TXTFileStorage(plugin), "txt");
		}
	}

	/**
	 * Creates a storage of the given type with the settings of general.yml, without initializing it.
	 *
	 * @param type txt, sqlite or mysql
	 * @throws IllegalArgumentException if the type or the table prefix is invalid
	 */
	@NotNull
	public AsyncStorageHandler create(@NotNull String type) {
		Database database = switch (type.toLowerCase()) {
			case "txt" -> null;
			case "sqlite" -> new SQLiteDatabase(new File(plugin.getDataFolder(), config.getString(PATH + "sqlite.file", "spellbooks.db")));
			case "mysql" -> new MySQLDatabase(
				config.getString(PATH + "mysql.host", "localhost"),
				config.getInt(PATH + "mysql.port", 3306),
				config.getString(PATH + "mysql.database", "spellengine"),
				config.getString(PATH + "mysql.username", "spellengine"),
				config.getString(PATH + "mysql.password", ""),
				config.getString(PATH + "mysql.properties", "")
			);
			default -> throw new IllegalArgumentException("Invalid storage type '" + type + "': use txt, sqlite or mysql.");
		};
		if (database == null) return new TXTFileStorage(plugin);
		return new DatabaseStorage(plugin, database, config.getString(PATH + "table-prefix", "spellengine_"));
	}

}
