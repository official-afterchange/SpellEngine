package me.afterchange.spellengine.storage.types;

import java.util.List;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;

import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.IllegalPluginAccessException;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.Database;
import me.afterchange.spellengine.storage.SpellbookData;
import me.afterchange.spellengine.storage.StorageHandler;

/**
 * Stores spellbooks in a SQL database, one row per spell.
 * <p>
 * Queries run one after another on a single storage thread, so a load always sees the saves queued before it,
 * and the main thread never waits for the database. Loaded spells are put in the spellbook on the main thread.
 */
public class DatabaseStorage extends StorageHandler {

	private static final long SHUTDOWN_TIMEOUT_SECONDS = 30;

	private final Database database;
	private final String table;

	private ExecutorService executor;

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
	public void initialize() {
		executor = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("SpellEngine Storage").daemon().factory());
		executor.execute(() -> {
			try {
				createTable();
			} catch (SQLException e) {
				logError("Could not create the '" + table + "' table", e);
			}
		});
	}

	@Override
	public void load(Spellbook spellbook) {
		Key key = Key.of(spellbook);
		try {
			executor.submit(() -> read(key.playerId(), key.world())).get().applyTo(spellbook);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (ExecutionException e) {
			logError("Could not load the spellbook of player '" + key.playerName() + "'", e.getCause());
		}
	}

	@Override
	public void load(Spellbook spellbook, BooleanSupplier stillWanted, Runnable onLoaded) {
		Key key = Key.of(spellbook);
		executor.execute(() -> {
			SpellbookData data;
			try {
				data = read(key.playerId(), key.world());
			} catch (SQLException e) {
				logError("Could not load the spellbook of player '" + key.playerName() + "'. It will not be saved until it is loaded again", e);
				return;
			}

			runOnMainThread(() -> {
				if (!stillWanted.getAsBoolean()) return;
				data.applyTo(spellbook);
				onLoaded.run();
			});
		});
	}

	@Override
	public void save(Spellbook spellbook) {
		Key key = Key.of(spellbook);
		SpellbookData data = SpellbookData.of(spellbook);
		executor.execute(() -> {
			try {
				write(key.playerId(), key.world(), data);
				SpellEngine.debug("Saved spellbook for player '" + key.playerName() + "'.");
			} catch (SQLException e) {
				logError("Could not save the spellbook of player '" + key.playerName() + "'", e);
			}
		});
	}

	/**
	 * Waits for every load and save queued so far.
	 */
	public void awaitPending() throws InterruptedException {
		try {
			executor.submit(() -> {}).get();
		} catch (ExecutionException e) {
			throw new IllegalStateException(e);
		}
	}

	@Override
	public void disable() {
		if (executor == null) return;

		executor.shutdown();
		try {
			if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS))
				plugin.getLogger().severe("Spellbook saves did not finish within " + SHUTDOWN_TIMEOUT_SECONDS + " seconds: some may be lost.");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}

		database.closeConnection();
		executor = null;
	}

	private void createTable() throws SQLException {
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

	/**
	 * Reads a spellbook. Call it on the storage thread.
	 *
	 * @param world the world name, or an empty string when spellbooks are not separated per world
	 */
	public SpellbookData read(String playerId, String world) throws SQLException {
		Connection connection = database.getConnection();
		List<SpellbookData.Entry> entries = new ArrayList<>();

		try (PreparedStatement statement = connection.prepareStatement(
			"SELECT spell, cast_items FROM " + table + " WHERE player_id = ? AND world = ?"
		)) {
			statement.setString(1, playerId);
			statement.setString(2, world);

			try (ResultSet result = statement.executeQuery()) {
				while (result.next())
					entries.add(new SpellbookData.Entry(result.getString("spell"), result.getString("cast_items")));
			}
		}

		return new SpellbookData(entries);
	}

	/**
	 * Replaces a stored spellbook, in one transaction. Call it on the storage thread.
	 *
	 * @param world the world name, or an empty string when spellbooks are not separated per world
	 */
	public void write(String playerId, String world, SpellbookData data) throws SQLException {
		Connection connection = database.getConnection();
		connection.setAutoCommit(false);
		try (
			PreparedStatement delete = connection.prepareStatement("DELETE FROM " + table + " WHERE player_id = ? AND world = ?");
			PreparedStatement insert = connection.prepareStatement("INSERT INTO " + table + " (player_id, world, spell, cast_items) VALUES (?, ?, ?, ?)")
		) {
			delete.setString(1, playerId);
			delete.setString(2, world);
			delete.executeUpdate();

			for (SpellbookData.Entry entry : data.entries()) {
				insert.setString(1, playerId);
				insert.setString(2, world);
				insert.setString(3, entry.spell());
				insert.setString(4, entry.castItems());
				insert.addBatch();
			}
			insert.executeBatch();

			connection.commit();
		} catch (SQLException e) {
			connection.rollback();
			throw e;
		} finally {
			connection.setAutoCommit(true);
		}
	}

	private void runOnMainThread(Runnable task) {
		if (!plugin.isEnabled()) return;
		try {
			Bukkit.getScheduler().runTask(plugin, task);
		} catch (IllegalPluginAccessException ignored) {
			// The plugin was disabled in the meantime: its spellbooks are gone.
		}
	}

	private void logError(String message, Throwable cause) {
		plugin.getLogger().log(Level.SEVERE, message + " (" + database.getName() + ").", cause);
	}

	/**
	 * Where a spellbook is stored, taken on the main thread.
	 */
	private record Key(String playerId, String world, String playerName) {

		static Key of(Spellbook spellbook) {
			Player player = spellbook.getPlayer();
			String world = SpellEngine.arePlayerSpellsSeparatedPerWorld() ? player.getWorld().getName() : "";
			return new Key(Util.getUniqueId(player), world, player.getName());
		}

	}

}
