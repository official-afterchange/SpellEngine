package me.afterchange.spellengine.storage.types;

import java.util.List;
import java.util.ArrayList;

import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.Database;
import me.afterchange.spellengine.storage.SpellbookData;
import me.afterchange.spellengine.storage.AsyncStorageHandler;

/**
 * Stores spellbooks in a SQL database, one row per spell, in a {@code <prefix>spellbooks} table.
 * <p>
 * A spellbook that was not preloaded is read without making the main thread wait: its spells are added
 * once the database answers.
 */
public class DatabaseStorage extends AsyncStorageHandler {

	private final Database database;
	private final String table;

	/**
	 * @param tablePrefix prefix of the table name: letters, digits and underscores only
	 */
	public DatabaseStorage(SpellEngine plugin, Database database, String tablePrefix) {
		super(plugin);
		if (!tablePrefix.matches("\\w*"))
			throw new IllegalArgumentException("Invalid table prefix '" + tablePrefix + "': use only letters, digits and underscores.");

		this.database = database;
		this.table = tablePrefix + "spellbooks";
	}

	@Override
	protected void setUp() throws SQLException {
		try (Statement statement = database.getConnection().createStatement()) {
			statement.execute("CREATE TABLE IF NOT EXISTS " + table + " ("
				+ "player_id VARCHAR(36) NOT NULL, "
				+ "world VARCHAR(255) NOT NULL, "
				+ "spell VARCHAR(255) NOT NULL, "
				+ "cast_items TEXT, "
				+ "PRIMARY KEY (player_id, world, spell))"
			);
		}
	}

	@Override
	protected void tearDown() {
		database.closeConnection();
	}

	@Override
	protected boolean loadsQuickly() {
		return false;
	}

	@Override
	protected String getName() {
		return database.getName();
	}

	@Override
	protected List<StorageKey> listStored() throws SQLException {
		List<StorageKey> keys = new ArrayList<>();
		try (
			Statement statement = database.getConnection().createStatement();
			ResultSet result = statement.executeQuery("SELECT DISTINCT player_id, world FROM " + table)
		) {
			while (result.next()) keys.add(new StorageKey(result.getString("player_id"), result.getString("world"), ""));
		}
		return keys;
	}

	@Override
	public SpellbookData read(StorageKey key) throws SQLException {
		Connection connection = database.getConnection();
		List<SpellbookData.Entry> entries = new ArrayList<>();

		try (PreparedStatement statement = connection.prepareStatement(
			"SELECT spell, cast_items FROM " + table + " WHERE player_id = ? AND world = ?"
		)) {
			statement.setString(1, key.playerId());
			statement.setString(2, key.world());

			try (ResultSet result = statement.executeQuery()) {
				while (result.next())
					entries.add(new SpellbookData.Entry(result.getString("spell"), result.getString("cast_items")));
			}
		}

		return new SpellbookData(entries);
	}

	/**
	 * Replaces a stored spellbook, in one transaction.
	 */
	@Override
	public void write(StorageKey key, SpellbookData data) throws SQLException {
		Connection connection = database.getConnection();
		connection.setAutoCommit(false);
		try (
			PreparedStatement delete = connection.prepareStatement("DELETE FROM " + table + " WHERE player_id = ? AND world = ?");
			PreparedStatement insert = connection.prepareStatement("INSERT INTO " + table + " (player_id, world, spell, cast_items) VALUES (?, ?, ?, ?)")
		) {
			delete.setString(1, key.playerId());
			delete.setString(2, key.world());
			delete.executeUpdate();

			for (SpellbookData.Entry entry : data.entries()) {
				insert.setString(1, key.playerId());
				insert.setString(2, key.world());
				insert.setString(3, entry.spell());
				insert.setString(4, entry.castItems());
				insert.addBatch();
			}
			insert.executeBatch();

			connection.commit();
		} catch (SQLException e) {
			// The first failure is the one to report: one of these failing (the connection was lost) is kept with it.
			try {
				connection.rollback();
				connection.setAutoCommit(true);
			} catch (SQLException cleanup) {
				e.addSuppressed(cleanup);
			}
			throw e;
		}
		connection.setAutoCommit(true);
	}

}
