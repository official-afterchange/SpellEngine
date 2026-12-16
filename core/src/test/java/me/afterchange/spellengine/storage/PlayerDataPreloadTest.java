package me.afterchange.spellengine.storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import java.util.List;
import java.util.UUID;

import java.nio.file.Files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.storage.AsyncStorageHandler.StorageKey;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Player data read while players log in, and written off the main thread.
 */
class PlayerDataPreloadTest extends SpellEngineTestBase {

	private static final String NAME = "Merlin";
	private static final UUID ID = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-fireball:
			    spell-class: ".buff.DummySpell"
			test-heal:
			    spell-class: ".buff.DummySpell"
			variables:
			    test_points:
			        type: player
			        default: 0
			""");
	}

	@Test
	void databaseSpellbookIsReadyWhenThePlayerJoins() throws Exception {
		useSqlite();
		AsyncStorageHandler storage = (AsyncStorageHandler) SpellEngine.services().getStorageHandler();
		// Let the storage thread create the table first: tests write from their own thread.
		storage.awaitPending();
		storage.write(StorageKey.of(ID, NAME), new SpellbookData(List.of(new SpellbookData.Entry("test-heal", null))));

		logIn();
		Spellbook spellbook = SpellEngine.services().getSpellbook(join());

		// No tick and no wait: the spells were read during the login.
		assertTrue(spellbook.isLoaded());
		assertTrue(spellbook.getSpells().contains(spell("test-heal", Spell.class)));
	}

	@Test
	void databaseSaveDuringTheLoadWaitsForIt() throws Exception {
		useSqlite();
		AsyncStorageHandler storage = (AsyncStorageHandler) SpellEngine.services().getStorageHandler();
		// Let the storage thread create the table first: tests write from their own thread.
		storage.awaitPending();
		storage.write(StorageKey.of(ID, NAME), new SpellbookData(List.of(new SpellbookData.Entry("test-heal", null))));

		Spellbook spellbook = SpellEngine.services().getSpellbook(join());
		assertTrue(spellbook.isLoaded());

		// A reload is not preloaded: the spellbook is read in the background.
		spellbook.reload();
		assertFalse(spellbook.isLoaded());

		spellbook.addSpell(spell("test-fireball", Spell.class));
		spellbook.save();

		storage.awaitPending();
		server.getScheduler().performOneTick();
		storage.awaitPending();

		assertTrue(spellbook.isLoaded());
		List<String> stored = storage.read(StorageKey.of(ID, NAME)).entries().stream()
			.map(SpellbookData.Entry::spell).filter(name -> name.startsWith("test-")).sorted().toList();
		assertEquals(List.of("test-fireball", "test-heal"), stored, "the stored spells and the one added during the load");
	}

	@Test
	void textSpellbookIsWrittenOffTheMainThreadAndKept() throws Exception {
		AsyncStorageHandler storage = (AsyncStorageHandler) SpellEngine.services().getStorageHandler();

		Spellbook spellbook = SpellEngine.services().getSpellbook(join());
		assertTrue(spellbook.isLoaded(), "text files are read at once even without preloading");
		spellbook.addSpell(spell("test-fireball", Spell.class));
		spellbook.save();
		storage.awaitPending();

		File file = new File(plugin.getDataFolder(), "spellbooks/" + ID.toString().replace("-", "") + ".txt");
		assertTrue(Files.readString(file.toPath()).contains("test-fireball"));

		logIn();
		assertEquals(List.of("test-fireball"), storage.read(StorageKey.of(ID, NAME)).entries().stream()
			.map(SpellbookData.Entry::spell).filter(name -> name.startsWith("test-")).toList());
	}

	@Test
	void playerVariablesArePreloadedAndSavedInTheBackground() throws Exception {
		File varsFolder = new File(plugin.getDataFolder(), "vars");
		varsFolder.mkdirs();
		File file = new File(varsFolder, "PLAYER_" + ID.toString().replace("-", "") + ".txt");
		write(file, "test_points=42\n");

		// Joining fires the login event, which reads the file.
		PlayerMock player = join();
		VariableManager variables = SpellEngine.services().getVariableManager();
		assertEquals(42, variables.getValue("test_points", player));

		variables.set("test_points", player, 50);
		player.disconnect();
		variables.awaitPendingWrites();

		assertEquals("test_points=50.0", Files.readString(file.toPath()).trim());
	}

	@Test
	void preloadedVariablesAreUsedOnJoin() throws Exception {
		File varsFolder = new File(plugin.getDataFolder(), "vars");
		varsFolder.mkdirs();
		File file = new File(varsFolder, "PLAYER_" + ID.toString().replace("-", "") + ".txt");
		write(file, "test_points=42\n");

		VariableManager variables = SpellEngine.services().getVariableManager();
		String uniqueId = ID.toString().replace("-", "");
		Thread login = new Thread(() -> variables.preloadPlayerVariables(NAME, uniqueId));
		login.start();
		login.join();
		write(file, "test_points=7\n");

		// What the login read is used: the file is not read again.
		variables.loadPlayerVariables(NAME, uniqueId);
		assertEquals(42, variables.getValue("test_points", NAME));
	}

	@Test
	void playerVariablesWithoutPreloadAreReadOnJoin() throws Exception {
		File varsFolder = new File(plugin.getDataFolder(), "vars");
		varsFolder.mkdirs();
		write(new File(varsFolder, "PLAYER_" + ID.toString().replace("-", "") + ".txt"), "test_points=13\n");

		PlayerMock player = join();

		assertEquals(13, SpellEngine.services().getVariableManager().getValue("test_points", player));
	}

	@Test
	void globalVariablesAreWrittenOnUnload() throws Exception {
		loadSpells("""
			variables:
			    test_global:
			        type: global
			        default: 0
			""");
		SpellEngine.services().getVariableManager().set("test_global", (String) null, 5);

		reload();

		assertEquals(5, SpellEngine.services().getVariableManager().getValue("test_global", (org.bukkit.entity.Player) null));
	}

	/**
	 * Preloads the spellbook from another thread, as the login event does.
	 */
	private void logIn() throws InterruptedException {
		Thread login = new Thread(() -> SpellEngine.services().getStorageHandler().preload(ID, NAME));
		login.start();
		login.join();
	}

	private PlayerMock join() {
		PlayerMock player = new PlayerMock(server, NAME, ID);
		server.addPlayer(player);
		return player;
	}

	private void useSqlite() {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("\r\n", "\n");
			assertTrue(yaml.contains("storage:\n    type: txt"));
			Files.writeString(file.toPath(), yaml.replace("storage:\n    type: txt", "storage:\n    type: sqlite"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		reload();
	}

	private static void write(File file, String content) {
		try {
			Files.writeString(file.toPath(), content);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
