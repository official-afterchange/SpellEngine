package me.afterchange.spellengine.storage.databases;

import java.io.File;
import java.io.IOException;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.Database;

public class MySQLDatabase extends Database {

	public MySQLDatabase(SpellEngine plugin, String dbLocation) {
		super(plugin, dbLocation);
	}

	@Override
	public Connection openConnection() {
		File folder = plugin.getInstance().getDataFolder();
		if (!folder.exists()) folder.mkdirs();

		File file = new File(folder, dbLocation);
		if (!(file.exists())) {
			try {
				file.createNewFile();
			} catch (IOException e) {
				SpellEngine.error("There was an error with creating the MySQLDatabase file: " + e.getMessage());
			}
		}

		Connection connection = null;
		try {
			Class.forName("org.sqlite.JDBC");
			connection = DriverManager.getConnection("jdbc:sqlite:" + folder.toPath() + "/" + dbLocation);
		} catch (Exception e) {
			SpellEngine.error("There was an error with creating a connection for the MySQLDatabase: " + e.getMessage());
		}
		return connection;
	}

	@Override
	public void createTables() {
		Connection connection = getConnection();
		try {
			Statement statement = connection.createStatement();

			// playerData
			statement.execute("CREATE TABLE IF NOT EXISTS playerData ("
					+ "id INTEGER PRIMARY KEY AUTO_INCREMENT, "
					+ "playerID VARCHAR(256) NOT NULL UNIQUE"
					+ ");"
			);

			// spells
			statement.execute("CREATE TABLE IF NOT EXISTS spells (id INTEGER PRIMARY KEY AUTO_INCREMENT, "
					+ "internalName VARCHAR(256) NOT NULL,"
					+ "playerID VARCHAR(256) NOT NULL,"
					+ "worldName VARCHAR(256) NOT NULL,"
					+ "FOREIGN KEY (playerID) REFERENCES playerData(playerID));"
			);

			// binds
			statement.execute("CREATE TABLE IF NOT EXISTS binds (id INTEGER PRIMARY KEY AUTO_INCREMENT, "
					+ "playerID VARCHAR(256) NOT NULL,"
					+ "internalName VARCHAR(256) NOT NULL,"
					+ "worldName VARCHAR(256) NOT NULL,"
					+ "magicItem VARCHAR(256) NOT NULL,"
					+ "FOREIGN KEY (playerID) REFERENCES playerData(playerID));"
			);

		} catch (SQLException e) {
			SpellEngine.error("There was an error with creating a table for the MySQLDatabase: " + e.getMessage());
		}
	}

}
