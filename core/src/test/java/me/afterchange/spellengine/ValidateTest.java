package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import org.bukkit.event.Listener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.MagicConfig;

import static org.junit.jupiter.api.Assertions.*;

/**
 * "/se validate": checks the files on disk while the loaded spells keep running.
 */
class ValidateTest extends SpellEngineTestBase {

	private static final String SPELL = """
		test-spell:
		    spell-class: ".buff.DummySpell"
		    name: Before
		    duration: 60
		""";

	private void write(String file, String yaml) throws IOException {
		Files.writeString(new File(plugin.getDataFolder(), file).toPath(), yaml);
	}

	private String problems() {
		return String.join("\n", found(plugin.validate()));
	}

	/**
	 * Without what comes from the test server: it has no Minecraft code, nor every registry.
	 */
	private static List<String> found(ValidationReport report) {
		return report.problems().stream().filter(problem -> !problem.contains("net.minecraft") && !problem.contains("Not implemented")).toList();
	}

	@Test
	void validFilesHaveNoProblem() {
		loadSpells(SPELL);
		ValidationReport report = plugin.validate();
		assertEquals(List.of(), found(report));
		assertEquals("[]", report.unknownOptions().toString());
		assertEquals(SpellEngine.services().getSpellRegistry().getSpells().size(), report.spells());
	}

	@Test
	void theLoadedSpellsKeepRunning() throws IOException {
		loadSpells(SPELL);
		PlayerMock player = addCaster();
		BuffSpell loaded = spell("test-spell", BuffSpell.class);
		loaded.cast(new SpellData(player));
		SpellEngineServices services = SpellEngine.services();

		write("spells-test.yml", SPELL.replace("Before", "After"));
		plugin.validate();

		assertSame(services, SpellEngine.services());
		assertSame(loaded, spell("test-spell", BuffSpell.class));
		assertEquals("Before", loaded.getName());
		assertTrue(loaded.isActive(player));
		assertTrue(SpellEngine.isLoaded());
	}

	@Test
	void reportsABrokenFile() throws IOException {
		loadSpells(SPELL);
		write("spells-test.yml", "test-spell:\n    spell-class: \".buff.DummySpell\"\n  name: oops\n");
		String problems = problems();
		assertTrue(problems.contains("spells-test.yml") && problems.contains("line 3"), problems);
		assertEquals(1, found(plugin.validate()).size(), problems);
	}

	@Test
	void reportsMistakesInSpells() throws IOException {
		write("spells-test.yml", """
			variables:
			    test_var:
			        type: nonsense
			test-class:
			    spell-class: "me.afterchange.spellengine.Perm"
			test-option:
			    spell-class: ".buff.DummySpell"
			    cooldwn: 5
			test-modifier:
			    spell-class: ".buff.DummySpell"
			    modifiers:
			        - nosuchcondition required
			test-multi:
			    spell-class: ".MultiSpell"
			    spells:
			        - no-such-spell
			test-passive:
			    spell-class: ".PassiveSpell"
			    triggers:
			        - nosuchtrigger
			    spells:
			        - test-option
			""");
		ValidationReport report = plugin.validate();
		String problems = String.join("\n", report.problems());
		for (String expected : new String[]{"test_var", "test-class", "nosuchcondition", "no-such-spell", "nosuchtrigger"})
			assertTrue(problems.contains(expected), expected + " in:\n" + problems);
		assertEquals("[spells-test.yml: unused option 'test-option.cooldwn' (did you mean 'cooldown'?)]", report.unknownOptions().toString());
	}

	@Test
	void worksAfterAFailedLoad() throws IOException {
		plugin.unload();
		String general = Files.readString(new File(plugin.getDataFolder(), "general.yml").toPath());
		for (File file : plugin.getDataFolder().listFiles((folder, name) -> name.startsWith("spells"))) assertTrue(file.delete());
		assertFalse(plugin.load());
		assertTrue(problems().contains("No spells loaded!"), problems());

		write("spells-test.yml", SPELL);
		assertEquals("", problems());
		assertEquals(general, Files.readString(new File(plugin.getDataFolder(), "general.yml").toPath()));
		assertTrue(plugin.load());
	}

	@Test
	void otherThreadsKeepTheLoadedServices() throws Exception {
		SpellEngineServices services = SpellEngine.services();
		AtomicReference<SpellEngineServices> seen = new AtomicReference<>();
		AtomicReference<SpellEngineServices> checked = new AtomicReference<>();
		write("spells-test.yml", "test-probe:\n    spell-class: \"" + ProbeSpell.class.getName() + "\"\n");
		ProbeSpell.onLoad = () -> {
			checked.set(SpellEngine.services());
			Thread thread = new Thread(() -> seen.set(SpellEngine.services()));
			thread.start();
			try {
				thread.join();
			} catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
		};
		int listeners = HandlerList.getRegisteredListeners(plugin).size();
		try {
			assertEquals("", problems());
		} finally {
			ProbeSpell.onLoad = () -> {};
		}

		assertNotSame(services, checked.get());
		assertSame(services, seen.get());
		assertEquals(listeners, HandlerList.getRegisteredListeners(plugin).size(), "registered without MagicEvents");
	}

	/**
	 * A spell of another plugin, which uses Bukkit directly.
	 */
	public static class ProbeSpell extends InstantSpell implements Listener {

		private static Runnable onLoad = () -> {};

		public ProbeSpell(MagicConfig config, String spellName) {
			super(config, spellName);
			SpellEngine plugin = SpellEngine.getInstance();
			plugin.getServer().getPluginManager().registerEvents(new JoinListener(), plugin);
			onLoad.run();
		}

		@Override
		public CastResult cast(SpellData data) {
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

	}

	public static class JoinListener implements Listener {

		@EventHandler
		public void onJoin(PlayerJoinEvent event) {
		}

	}

}
