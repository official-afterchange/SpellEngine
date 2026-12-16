package me.afterchange.spellengine.teams;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.entity.Player;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.events.SpellTargetEvent;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The targeting rules of the Teams addon, checked on {@link SpellTargetEvent}.
 */
class SpellEngineTeamsTest {

	private static final String TEAMS = """
		teams:
		    red:
		        permission: team.red
		        friendly-fire: false
		    blue:
		        permission: team.blue
		        friendly-fire: true
		        cant-target: [green]
		    green:
		        permission: team.green
		        can-target: [red]
		""";

	private ServerMock server;
	private SpellEngine spellEngine;
	private SpellEngineTeams teams;

	private Spell harmful;
	private Spell beneficial;

	@BeforeEach
	void setUp() throws IOException {
		server = MockBukkit.mock();
		// Both plugins have a plugin.yml on the test classpath: read each from its own module.
		spellEngine = MockBukkit.loadWith(SpellEngine.class, pluginYml(SpellEngine.class));
		server.getScheduler().performOneTick();

		Files.writeString(new File(spellEngine.getDataFolder(), "spells-test.yml").toPath(), """
			test-harmful:
			    spell-class: ".targeted.DummySpell"
			test-beneficial:
			    spell-class: ".targeted.DummySpell"
			    beneficial: true
			""");
		spellEngine.unload();
		spellEngine.load();
		server.getScheduler().performOneTick();

		harmful = SpellEngine.services().getSpellRegistry().getByInternalName("test-harmful");
		beneficial = SpellEngine.services().getSpellRegistry().getByInternalName("test-beneficial");
		assertNotNull(harmful);
		assertNotNull(beneficial);

		teams = MockBukkit.loadWith(SpellEngineTeams.class, pluginYml(SpellEngineTeams.class));
		writeTeams(TEAMS);
	}

	@AfterEach
	void tearDown() {
		MockBukkit.unmock();
	}

	private static InputStream pluginYml(Class<?> pluginClass) throws IOException {
		URL location = pluginClass.getProtectionDomain().getCodeSource().getLocation();
		try {
			File source = new File(location.toURI());
			if (source.isDirectory()) {
				// build/classes/java/main -> build/resources/main
				File resources = source.toPath().resolve("../../../resources/main/plugin.yml").normalize().toFile();
				return Files.newInputStream(resources.toPath());
			}

			java.util.jar.JarFile jar = new java.util.jar.JarFile(source);
			return jar.getInputStream(jar.getEntry("plugin.yml"));
		} catch (java.net.URISyntaxException e) {
			throw new IOException(e);
		}
	}

	private void writeTeams(String yaml) {
		try {
			Files.writeString(new File(teams.getDataFolder(), "config.yml").toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		teams.onDisable();
		teams.onEnable();
	}

	private PlayerMock player(String... permissions) {
		PlayerMock player = server.addPlayer();
		player.setOp(false);
		for (String permission : permissions) player.addAttachment(teams, permission, true);
		return player;
	}

	private boolean canTarget(Spell spell, Player caster, Player target) {
		SpellTargetEvent event = new SpellTargetEvent(spell, new SpellData(caster), target);
		return event.callEvent();
	}

	@Test
	void playersWithoutATeamCanBeTargeted() {
		Player red = player("team.red");
		Player loner = player();

		assertTrue(canTarget(harmful, red, loner));
		assertTrue(canTarget(harmful, loner, red));
	}

	@Test
	void friendlyFireOffProtectsTeammates() {
		Player red1 = player("team.red");
		Player red2 = player("team.red");

		assertFalse(canTarget(harmful, red1, red2));
		assertTrue(canTarget(beneficial, red1, red2), "beneficial spells are reversed");
	}

	@Test
	void friendlyFireOnAllowsHarmingTeammates() {
		Player blue1 = player("team.blue");
		Player blue2 = player("team.blue");

		assertTrue(canTarget(harmful, blue1, blue2));
		assertFalse(canTarget(beneficial, blue1, blue2), "beneficial spells are reversed");
	}

	@Test
	void cantTargetDeniesThoseTeams() {
		Player blue = player("team.blue");

		assertFalse(canTarget(harmful, blue, player("team.green")));
		assertTrue(canTarget(harmful, blue, player("team.red")));
		assertTrue(canTarget(beneficial, blue, player("team.green")));
	}

	@Test
	void canTargetAllowsOnlyThoseTeams() {
		Player green = player("team.green");

		assertTrue(canTarget(harmful, green, player("team.red")));
		assertFalse(canTarget(harmful, green, player("team.blue")));
	}

	@Test
	void spellsCastOnOneselfAreNeverBlocked() {
		Player red = player("team.red");
		Player blue = player("team.blue");

		assertTrue(canTarget(harmful, red, red), "friendly fire off");
		assertTrue(canTarget(beneficial, blue, blue), "friendly fire on");
	}

	@Test
	void theFirstMatchingTeamIsUsed() {
		// An operator has every permission: they are in the first team, red.
		PlayerMock op = server.addPlayer();
		op.setOp(true);

		assertFalse(canTarget(harmful, op, player("team.red")));
		assertTrue(canTarget(harmful, op, player("team.blue")));
	}

	private List<String> command(String... args) {
		PlayerMock admin = server.addPlayer();
		admin.setOp(true);
		assertTrue(server.dispatchCommand(admin, "spellengineteams " + String.join(" ", args)));

		List<String> messages = new ArrayList<>();
		String message;
		while ((message = admin.nextMessage()) != null) messages.add(message);
		return messages;
	}

	@Test
	void infoShowsTheTargetLists() {
		assertEquals(List.of(
			"Name: blue",
			"Permission: team.blue",
			"Friendly fire: true",
			"Can target: []",
			"Can't target: [green]"
		), command("info", "blue"));

		assertEquals(List.of("There is no team by that name!"), command("info", "purple"));
	}

	@Test
	void listShowsTheTeams() {
		assertEquals(List.of("Team Names", "blue", "green", "red"), command("list"));
	}

	@Test
	void createAddsATeamAfterAReload() {
		command("create", "yellow");
		assertNull(teams.getTeamByName("yellow"), "applied on reload");

		teams.onDisable();
		teams.onEnable();

		Team yellow = teams.getTeamByName("yellow");
		assertNotNull(yellow);
		assertEquals("spellengine.team.yellow", yellow.getPermission());
		assertFalse(yellow.allowFriendlyFire());
	}

}
