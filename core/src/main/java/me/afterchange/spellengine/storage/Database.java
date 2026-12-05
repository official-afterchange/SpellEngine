package me.afterchange.spellengine.storage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Opens connections to a database. {@link me.afterchange.spellengine.storage.types.DatabaseStorage}
 * uses one connection at a time, from a single thread, and opens a new one when it is lost.
 */
public abstract class Database {

	private Connection connection;

	/**
	 * @return a new connection to the database
	 */
	protected abstract Connection openConnection() throws SQLException;

	/**
	 * @return the name of the database type, for messages
	 */
	public abstract String getName();

	/**
	 * @return the open connection, opening a new one if there is none or it was lost
	 */
	public Connection getConnection() throws SQLException {
		if (connection == null || !connection.isValid(5)) {
			closeConnection();
			connection = openConnection();
		}
		return connection;
	}

	/**
	 * Registers a JDBC driver provided by the server, which is not always found on its own.
	 */
	protected static void loadDriver(String className) throws SQLException {
		try {
			Class.forName(className);
		} catch (ClassNotFoundException e) {
			throw new SQLException("JDBC driver '" + className + "' not found.", e);
		}
	}

	public void closeConnection() {
		if (connection == null) return;
		try {
			connection.close();
		} catch (SQLException ignored) {
			// The connection is dropped either way.
		}
		connection = null;
	}

}
