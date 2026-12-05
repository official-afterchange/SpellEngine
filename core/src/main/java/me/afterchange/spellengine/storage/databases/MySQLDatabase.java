package me.afterchange.spellengine.storage.databases;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

import me.afterchange.spellengine.storage.Database;

/**
 * A MySQL or MariaDB server. The driver is provided by Paper.
 */
public class MySQLDatabase extends Database {

	private final String url;
	private final String username;
	private final String password;

	/**
	 * @param properties extra JDBC URL properties, such as {@code useSSL=false}, or an empty string
	 */
	public MySQLDatabase(String host, int port, String database, String username, String password, String properties) {
		String url = "jdbc:mysql://" + host + ":" + port + "/" + database;
		if (properties != null && !properties.isBlank()) url += "?" + properties;

		this.url = url;
		this.username = username;
		this.password = password;
	}

	@Override
	protected Connection openConnection() throws SQLException {
		loadDriver("com.mysql.cj.jdbc.Driver");
		return DriverManager.getConnection(url, username, password);
	}

	@Override
	public String getName() {
		return "MySQL";
	}

}
