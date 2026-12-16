package me.afterchange.spellengine.storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

import java.nio.file.Files;

import java.sql.Connection;
import java.sql.SQLException;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.storage.types.TXTFileStorage;
import me.afterchange.spellengine.storage.types.DatabaseStorage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Saving and loading spellbooks with each storage type.
 */
class SpellbookStorageTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-fireball:
			    spell-class: ".buff.DummySpell"
			test-heal:
			    spell-class: ".buff.DummySpell"
			""");
	}

	@Test
	void txtIsTheDefault() {
		assertInstanceOf(TXTFileStorage.class, SpellEngine.services().getStorageHandler());
	}

	@Test
	void txtKeepsSpellsAndCastItemsAcrossReloads() {
		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertTrue(spellbook.isLoaded());

		spellbook.addSpell(spell("test-fireball"), blazeRod());
		spellbook.addSpell(spell("test-heal"));
		spellbook.save();

		reload();

		Spellbook reloaded = SpellEngine.services().getSpellbook(player);
		assertEquals(Map.of("test-fireball", blazeRod().toString(), "test-heal", ""), contents(reloaded));
	}

	@Test
	void txtFileFormatIsUnchanged() throws IOException {
		File file = new File(plugin.getDataFolder(), "spellbook-format.txt");
		Files.writeString(file.toPath(), "test-heal\ntest-fireball:blaze_rod|stick\n\n");

		SpellbookData data = TXTFileStorage.read(file);

		assertEquals(List.of(
			new SpellbookData.Entry("test-heal", null),
			new SpellbookData.Entry("test-fireball", "blaze_rod|stick")
		), data.entries());

		TXTFileStorage.write(file, data);
		assertEquals("test-heal\ntest-fireball:blaze_rod|stick\n", Files.readString(file.toPath()));
	}

	@Test
	void temporarySpellsAreNotSaved() {
		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);

		spellbook.addSpell(spell("test-heal"));
		spellbook.addTemporarySpell(spell("test-fireball"), plugin);

		assertEquals(List.of("test-heal"), testSpells(SpellbookData.of(spellbook)));
	}

	@Test
	void unknownStorageTypeFallsBackToTxt() {
		setStorage("type: nonsense");

		assertInstanceOf(TXTFileStorage.class, SpellEngine.services().getStorageHandler());
	}

	@Test
	void invalidTablePrefixFallsBackToTxt() {
		editGeneral("table-prefix: spellengine_", "table-prefix: 'bad; DROP TABLE x'");
		setStorage("type: sqlite");

		assertInstanceOf(TXTFileStorage.class, SpellEngine.services().getStorageHandler());
	}

	@Test
	void sqliteLoadsOffTheMainThreadThenKeepsSpells() throws Exception {
		setStorage("type: sqlite");
		DatabaseStorage storage = assertInstanceOf(DatabaseStorage.class, SpellEngine.services().getStorageHandler());

		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		awaitStorage(storage);
		assertTrue(spellbook.isLoaded());

		spellbook.addSpell(spell("test-fireball"), blazeRod());
		spellbook.addSpell(spell("test-heal"));
		spellbook.save();
		storage.awaitPending();

		assertEquals(List.of("test-fireball", "test-heal"), testSpells(storage.read(AsyncStorageHandler.StorageKey.of(player.getUniqueId(), player.getName()))));

		reload();
		storage = (DatabaseStorage) SpellEngine.services().getStorageHandler();
		awaitStorage(storage);

		Spellbook reloaded = SpellEngine.services().getSpellbook(player);
		assertTrue(reloaded.isLoaded());
		assertEquals(Map.of("test-fireball", blazeRod().toString(), "test-heal", ""), contents(reloaded));
	}

	@Test
	void sqliteSavesReplaceTheStoredSpells() throws Exception {
		setStorage("type: sqlite");
		DatabaseStorage storage = (DatabaseStorage) SpellEngine.services().getStorageHandler();

		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		awaitStorage(storage);

		spellbook.addSpell(spell("test-fireball"));
		spellbook.addSpell(spell("test-heal"));
		spellbook.save();
		spellbook.removeSpell(spell("test-fireball"));
		spellbook.save();
		storage.awaitPending();

		assertEquals(List.of("test-heal"), testSpells(storage.read(AsyncStorageHandler.StorageKey.of(player.getUniqueId(), player.getName()))));
	}

	@Test
	void aSpellbookThatFailedToLoadIsNeverSaved() throws Exception {
		AtomicInteger connectionAttempts = new AtomicInteger();
		Database broken = new Database() {
			@Override
			protected Connection openConnection() throws SQLException {
				connectionAttempts.incrementAndGet();
				throw new SQLException("database is down");
			}

			@Override
			public String getName() {
				return "Broken";
			}
		};
		DatabaseStorage storage = new DatabaseStorage(plugin, broken, "");
		storage.initialize();
		SpellEngine.services().setStorageHandler(storage);

		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		awaitStorage(storage);
		assertFalse(spellbook.isLoaded());
		int attemptsAfterLoad = connectionAttempts.get();

		spellbook.addSpell(spell("test-heal"));
		spellbook.save();
		storage.awaitPending();

		assertEquals(attemptsAfterLoad, connectionAttempts.get(), "the unloaded spellbook was not written");
	}

	@Test
	void aLoadFinishingAfterTheQuitIsIgnored() throws Exception {
		setStorage("type: sqlite");
		DatabaseStorage storage = (DatabaseStorage) SpellEngine.services().getStorageHandler();

		PlayerMock player = server.addPlayer();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		player.disconnect();

		awaitStorage(storage);

		assertFalse(spellbook.isLoaded());
		assertTrue(spellbook.getSpells().isEmpty());
	}

	@Test
	void spellsLearnedWhileLoadingAreSavedWhenThePlayerQuitsFirst() throws Exception {
		setStorage("type: sqlite");
		DatabaseStorage storage = (DatabaseStorage) SpellEngine.services().getStorageHandler();

		PlayerMock player = server.addPlayer();
		awaitStorage(storage);
		AsyncStorageHandler.StorageKey key = AsyncStorageHandler.StorageKey.of(player.getUniqueId(), player.getName());
		SpellEngine.services().getSpellbook(player).addSpell(spell("test-fireball"));
		SpellEngine.services().getSpellbook(player).save();

		// After a reload, the spellbook of an online player is read on the storage thread, and added on the
		// main thread: no tick runs, so the player quits before the stored spells are in.
		plugin.unload();
		plugin.load();
		storage = (DatabaseStorage) SpellEngine.services().getStorageHandler();
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertFalse(spellbook.isLoaded());
		spellbook.addSpell(spell("test-heal"));
		spellbook.save();
		player.disconnect();
		awaitStorage(storage);

		assertEquals(List.of("test-fireball", "test-heal"), testSpells(storage.read(key)));
	}

	// Leaves out the spells every player is granted by the default configuration.
	private static boolean isTestSpell(Spell spell) {
		return spell.getInternalName().startsWith("test-");
	}

	private static List<String> testSpells(SpellbookData data) {
		return data.entries().stream().map(SpellbookData.Entry::spell).filter(name -> name.startsWith("test-")).sorted().toList();
	}

	private static CastItem blazeRod() {
		return new CastItem(new ItemStack(Material.BLAZE_ROD));
	}

	private Spell spell(String internalName) {
		return spell(internalName, Spell.class);
	}

	/**
	 * Lets the storage thread finish, then runs the main thread tasks it scheduled.
	 */
	private void awaitStorage(DatabaseStorage storage) throws InterruptedException {
		storage.awaitPending();
		server.getScheduler().performOneTick();
	}

	/**
	 * Sets the storage type in general.yml, then reloads.
	 */
	private void setStorage(String typeLine) {
		editGeneral("storage:\n    type: txt", "storage:\n    " + typeLine);
		reload();
	}

	private void editGeneral(String from, String to) {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("\r\n", "\n");
			assertTrue(yaml.contains(from), "general.yml contains '" + from + "'");
			Files.writeString(file.toPath(), yaml.replace(from, to));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * The spells of a spellbook, mapped to their custom cast items (empty when none).
	 */
	private static Map<String, String> contents(Spellbook spellbook) {
		return spellbook.getSpells().stream().filter(SpellbookStorageTest::isTestSpell).collect(Collectors.toMap(
			Spell::getInternalName,
			spell -> {
				var items = spellbook.getCustomBindings().get(spell);
				if (items == null) return "";
				return items.stream().map(CastItem::toString).sorted().collect(Collectors.joining("|"));
			}
		));
	}

}
