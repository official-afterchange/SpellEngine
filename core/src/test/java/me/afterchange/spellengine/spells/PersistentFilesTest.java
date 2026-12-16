package me.afterchange.spellengine.spells;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.nio.file.Files;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.AtomicFile;
import me.afterchange.spellengine.spells.command.SpellbookSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The files spells keep their data in: an entry in a world that is not loaded is kept, a save never empties them,
 * and keybinds follow the unique id of the player.
 */
class PersistentFilesTest extends SpellEngineTestBase {

	private static final String MARK_SPELL = """
		test-mark:
		    spell-class: ".instant.MarkSpell"
		""";

	private File file(String name) {
		return new File(plugin.getDataFolder(), name);
	}

	private List<String> lines(String name) throws Exception {
		return Files.readAllLines(file(name).toPath());
	}

	@Test
	void aMarkInAWorldThatIsNotLoadedIsKept() throws Exception {
		String unloaded = UUID.randomUUID() + ":deleted_world:1.0:2.0:3.0:0.0:0.0";
		Files.writeString(file("marks-test-mark.txt").toPath(), unloaded + "\n");
		loadSpells(MARK_SPELL);

		PlayerMock player = addCaster();
		spell("test-mark", Spell.class).cast(new SpellData(player));

		List<String> lines = lines("marks-test-mark.txt");
		assertEquals(2, lines.size(), "the new mark is saved, and the other one kept: " + lines);
		assertTrue(lines.contains(unloaded));
		assertTrue(lines.stream().anyMatch(line -> line.startsWith(player.getUniqueId() + ":" + player.getWorld().getName() + ":")));
	}

	@Test
	void aNewMarkReplacesTheOneInAWorldThatIsNotLoaded() throws Exception {
		PlayerMock player = addCaster();
		Files.writeString(file("marks-test-mark.txt").toPath(), player.getUniqueId() + ":deleted_world:1.0:2.0:3.0:0.0:0.0\n");
		loadSpells(MARK_SPELL);

		spell("test-mark", Spell.class).cast(new SpellData(player));

		List<String> lines = lines("marks-test-mark.txt");
		assertEquals(1, lines.size(), lines.toString());
		assertTrue(lines.getFirst().startsWith(player.getUniqueId() + ":" + player.getWorld().getName() + ":"));
	}

	@Test
	void aSpellbookInAWorldThatIsNotLoadedIsKept() throws Exception {
		String unloaded = "deleted_world:1:2:3:test-mark:5";
		Files.writeString(file("books.txt").toPath(), unloaded + "\n");
		loadSpells(MARK_SPELL + """
			test-spellbook:
			    spell-class: ".command.SpellbookSpell"
			""");

		SpellbookSpell spellbooks = spell("test-spellbook", SpellbookSpell.class);
		Method save = SpellbookSpell.class.getDeclaredMethod("saveSpellbooks");
		save.setAccessible(true);
		save.invoke(spellbooks);

		assertEquals(List.of(unloaded), lines("books.txt"));
	}

	@Test
	void keybindsMoveFromTheNameToTheUniqueId() throws Exception {
		PlayerMock player = addCaster();
		File legacy = file("spellbooks/keybinds-" + player.getName().toLowerCase() + ".txt");
		Files.createDirectories(legacy.toPath().getParent());
		Files.writeString(legacy.toPath(), "'0': test-mark\n");

		loadSpells(MARK_SPELL + """
			test-keybind:
			    spell-class: ".command.KeybindSpell"
			""");

		assertFalse(legacy.exists());
		File moved = file("spellbooks/keybinds-" + player.getUniqueId() + ".txt");
		assertTrue(moved.exists());
		assertEquals("'0': test-mark", Files.readString(moved.toPath()).trim());
	}

	@Test
	void anAtomicWriteReplacesTheFileAndLeavesNoTemporaryFile() throws Exception {
		File target = file("atomic/test.txt");
		AtomicFile.write(target, "first");
		AtomicFile.write(target, "second");

		assertEquals("second", Files.readString(target.toPath()));
		File[] files = target.getParentFile().listFiles();
		assertNotNull(files);
		assertEquals(1, files.length);
	}

}
