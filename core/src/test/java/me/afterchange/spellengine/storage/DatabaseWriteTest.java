package me.afterchange.spellengine.storage;

import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.lang.reflect.Proxy;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.storage.types.DatabaseStorage;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseWriteTest extends SpellEngineTestBase {

	@Test
	void aFailedRollbackDoesNotHideWhyTheWriteFailed() {
		DatabaseStorage storage = new DatabaseStorage(plugin, new Database() {
			@Override
			protected Connection openConnection() {
				return failingConnection();
			}

			@Override
			public String getName() {
				return "Failing";
			}
		}, "");

		AsyncStorageHandler.StorageKey key = new AsyncStorageHandler.StorageKey("id", "", "player");
		SpellbookData data = new SpellbookData(List.of(new SpellbookData.Entry("test-spell", null)));

		SQLException thrown = assertThrows(SQLException.class, () -> storage.write(key, data));
		assertEquals("insert failed", thrown.getMessage());
		assertEquals("rollback failed", thrown.getSuppressed()[0].getMessage());
	}

	// A connection whose inserts fail, and whose rollback fails too, as when the connection is lost.
	private static Connection failingConnection() {
		PreparedStatement statement = (PreparedStatement) Proxy.newProxyInstance(
			DatabaseWriteTest.class.getClassLoader(),
			new Class<?>[] {PreparedStatement.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "executeBatch" -> throw new SQLException("insert failed");
				case "executeUpdate" -> 0;
				default -> null;
			}
		);

		return (Connection) Proxy.newProxyInstance(
			DatabaseWriteTest.class.getClassLoader(),
			new Class<?>[] {Connection.class},
			(proxy, method, args) -> switch (method.getName()) {
				case "isValid" -> true;
				case "prepareStatement" -> statement;
				case "rollback" -> throw new SQLException("rollback failed");
				default -> null;
			}
		);
	}

}
