package me.afterchange.spellengine.storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import java.nio.file.Files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.storage.AsyncStorageHandler.StorageKey;
import me.afterchange.spellengine.storage.AsyncStorageHandler.ImportResult;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Copying spellbooks from another storage type into the one in use.
 */
class StorageMigrationTest extends SpellEngineTestBase {

	private static final String ALICE = id(UUID.randomUUID());
	private static final String BOB = id(UUID.randomUUID());

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-fireball:
			    spell-class: ".buff.DummySpell"
			test-heal:
			    spell-class: ".buff.DummySpell"
			test-shield:
			    spell-class: ".buff.DummySpell"
			""");
	}

	@Test
	void textSpellbooksAreCopiedIntoTheDatabaseAndMerged() throws Exception {
		writeText(ALICE, "test-fireball\ntest-heal\n");
		writeText(BOB, "test-shield\n");
		// Files named after players, from older versions, are not copied.
		writeTextFile("spellbooks/oldplayer.txt", "test-heal\n");

		useStorage("sqlite");
		AsyncStorageHandler database = storage();
		// Let the storage thread create the table first: tests write from their own thread.
		database.awaitPending();
		database.write(key(BOB), data("test-heal"));

		ImportResult result = migrate("txt");

		assertEquals(2, result.imported());
		assertEquals(1, result.merged());
		assertEquals(List.of("test-fireball", "test-heal"), spells(database.read(key(ALICE))));
		assertEquals(List.of("test-heal", "test-shield"), spells(database.read(key(BOB))), "Bob keeps his spell and gets the copied one");
		assertEquals("test-shield\n", Files.readString(textFile(BOB).toPath()), "the source is only read");
	}

	@Test
	void databaseSpellbooksAreCopiedIntoTextFiles() throws Exception {
		useStorage("sqlite");
		storage().awaitPending();
		storage().write(key(ALICE), data("test-fireball", "test-shield"));
		useStorage("txt");

		ImportResult result = migrate("sqlite");

		assertEquals(1, result.imported());
		assertEquals(List.of("test-fireball", "test-shield"), spells(storage().read(key(ALICE))));
	}

	@Test
	void migratingTwiceChangesNothing() throws Exception {
		writeText(ALICE, "test-fireball\n");
		useStorage("sqlite");

		migrate("txt");
		ImportResult again = migrate("txt");

		assertEquals(1, again.merged());
		assertEquals(List.of("test-fireball"), spells(storage().read(key(ALICE))));
	}

	@Test
	void onlinePlayersGetTheCopiedSpellsInMemoryAndKeepThem() throws Exception {
		useStorage("sqlite");
		PlayerMock player = server.addPlayer();
		String playerId = id(player.getUniqueId());
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		awaitStorage();
		assertTrue(spellbook.isLoaded());

		spellbook.addSpell(spell("test-heal", Spell.class));
		spellbook.save();
		writeText(playerId, "test-fireball\n");

		migrate("txt");
		awaitStorage();

		assertTrue(spellbook.getSpells().contains(spell("test-fireball", Spell.class)));
		assertTrue(spellbook.getSpells().contains(spell("test-heal", Spell.class)));
		List<String> stored = spells(storage().read(new StorageKey(playerId, "", "")));
		assertTrue(stored.containsAll(List.of("test-fireball", "test-heal")), stored.toString());
	}

	@Test
	void theStorageInUseCannotBeTheSource() {
		assertThrows(IllegalArgumentException.class, () -> StorageMigration.migrate("txt"));
	}

	@Test
	void noStorageSavesNothingAndCannotMigrate() {
		useStorage("none");
		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertTrue(spellbook.isLoaded());

		spellbook.addSpell(spell("test-heal", Spell.class));
		spellbook.save();
		reload();

		assertFalse(SpellEngine.services().getSpellbook(player).getSpells().contains(spell("test-heal", Spell.class)));
		assertFalse(textFile(id(player.getUniqueId())).exists());
		assertThrows(IllegalStateException.class, () -> StorageMigration.migrate("txt"));
		assertThrows(IllegalArgumentException.class, () -> StorageMigration.migrate("none"));
	}

	@Test
	void anInvalidTypeIsRefused() {
		assertThrows(IllegalArgumentException.class, () -> StorageMigration.migrate("floppy"));
	}

	private ImportResult migrate(String source) throws Exception {
		CompletableFuture<ImportResult> future = StorageMigration.migrate(source);
		awaitStorage();
		assertTrue(future.isDone(), "the migration finished on the main thread");
		return future.get();
	}

	/**
	 * Lets the storage thread finish, then runs the main thread tasks it scheduled.
	 */
	private void awaitStorage() throws InterruptedException {
		storage().awaitPending();
		server.getScheduler().performOneTick();
	}

	private static AsyncStorageHandler storage() {
		return (AsyncStorageHandler) SpellEngine.services().getStorageHandler();
	}

	private void useStorage(String type) {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("\r\n", "\n").replaceFirst("storage:\n    type: \\w+", "storage:\n    type: " + type);
			Files.writeString(file.toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		reload();
		assertEquals(type, SpellEngine.services().getStorageType());
	}

	private void writeText(String playerId, String content) {
		writeTextFile("spellbooks/" + playerId + ".txt", content);
	}

	private File textFile(String playerId) {
		return new File(plugin.getDataFolder(), "spellbooks/" + playerId + ".txt");
	}

	private void writeTextFile(String path, String content) {
		File file = new File(plugin.getDataFolder(), path);
		file.getParentFile().mkdirs();
		try {
			Files.writeString(file.toPath(), content);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static StorageKey key(String playerId) {
		return new StorageKey(playerId, "", "");
	}

	private static SpellbookData data(String... spells) {
		return new SpellbookData(java.util.Arrays.stream(spells).map(spell -> new SpellbookData.Entry(spell, null)).toList());
	}

	private static List<String> spells(SpellbookData data) {
		return data.entries().stream().map(SpellbookData.Entry::spell).filter(name -> name.startsWith("test-")).sorted().toList();
	}

	private static String id(UUID uuid) {
		return uuid.toString().replace("-", "");
	}

}
