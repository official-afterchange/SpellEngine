package me.afterchange.spellengine.storage.databases;

import java.io.File;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

import me.afterchange.spellengine.storage.Database;

/**
 * A SQLite database file. The driver is provided by Paper.
 */
public class SQLiteDatabase extends Database {

	private final File file;

	public SQLiteDatabase(File file) {
		this.file = file;
	}

	@Override
	protected Connection openConnection() throws SQLException {
		File folder = file.getAbsoluteFile().getParentFile();
		if (folder != null && !folder.exists()) folder.mkdirs();

		loadDriver("org.sqlite.JDBC");
		return DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
	}

	@Override
	public String getName() {
		return "SQLite";
	}

}
