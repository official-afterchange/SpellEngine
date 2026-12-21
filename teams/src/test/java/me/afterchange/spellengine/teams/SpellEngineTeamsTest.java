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
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.configuration.file.YamlConfiguration;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.util.managers.ConditionManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Teams addon on MockBukkit: its targeting rules, its files, its commands and its conditions.
 */
class SpellEngineTeamsTest {

	private static final String TEAMS = """
		teams:
		    red:
		        display-name: "<red>Red"
		        open: true
		        allies: [orange]
		    orange:
		        display-name: "<gold>Orange"
		    blue:
		        friendly-fire: true
		""";

	private ServerMock server;
	private SpellEngine spellEngine;
	private SpellEngineTeams plugin;
	private TeamManager teams;

	// The clock of the change cooldown, in milliseconds.
	private long now = 1_000_000;

	private Spell harmful;
	private Spell beneficial;

	@BeforeEach
	void setUp() throws IOException {
		server = MockBukkit.mock();
		// Both plugins have a plugin.yml on the test classpath: read each from its own module.
		spellEngine = MockBukkit.loadWith(SpellEngine.class, pluginYml(SpellEngine.class));
		plugin = MockBukkit.loadWith(SpellEngineTeams.class, pluginYml(SpellEngineTeams.class));
		teams = plugin.getTeamManager();
		teams.setClock(() -> now);

		Files.writeString(new File(spellEngine.getDataFolder(), "spells-test.yml").toPath(), """
			test-harmful:
			    spell-class: ".targeted.DummySpell"
			test-beneficial:
			    spell-class: ".targeted.DummySpell"
			    beneficial: true
			""");
		server.getScheduler().performOneTick();
		spellEngine.unload();
		spellEngine.load();
		server.getScheduler().performOneTick();

		harmful = SpellEngine.services().getSpellRegistry().getByInternalName("test-harmful");
		beneficial = SpellEngine.services().getSpellRegistry().getByInternalName("test-beneficial");
		assertNotNull(harmful);
		assertNotNull(beneficial);

		writeConfig(TEAMS);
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

	private void writeConfig(String yaml) {
		try {
			Files.writeString(configFile().toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		plugin.reload();
	}

	private File configFile() {
		return new File(plugin.getDataFolder(), "config.yml");
	}

	private File membersFile() {
		return new File(plugin.getDataFolder(), "members.yml");
	}

	private PlayerMock player() {
		PlayerMock player = server.addPlayer();
		player.setOp(false);
		// A server gives it to everyone (default: true in plugin.yml); MockBukkit does not apply that default.
		player.addAttachment(plugin, TeamsCommand.USE_PERMISSION, true);
		return player;
	}

	private PlayerMock player(String team) {
		PlayerMock player = player();
		teams.setTeam(player.getUniqueId(), teams.getTeam(team));
		return player;
	}

	private PlayerMock admin() {
		PlayerMock admin = server.addPlayer();
		admin.setOp(true);
		return admin;
	}

	private boolean canTarget(Spell spell, LivingEntity caster, LivingEntity target) {
		return new SpellTargetEvent(spell, new SpellData(caster), target).callEvent();
	}

	// Rules

	@Test
	void playersWithoutATeamAreNeverBlocked() {
		Player red = player("red");
		Player loner = player();

		assertTrue(canTarget(harmful, red, loner));
		assertTrue(canTarget(harmful, loner, red));
		assertTrue(canTarget(beneficial, red, loner));
		assertTrue(canTarget(beneficial, loner, red));
	}

	@Test
	void mobsAreInNoTeam() {
		Player red = player("red");
		Zombie zombie = (Zombie) red.getWorld().spawnEntity(red.getLocation(), EntityType.ZOMBIE);

		assertTrue(canTarget(harmful, red, zombie));
		assertTrue(canTarget(harmful, zombie, red));
	}

	@Test
	void harmfulSpellsSpareTeammatesWithoutFriendlyFire() {
		Player red1 = player("red");
		Player red2 = player("red");

		assertFalse(canTarget(harmful, red1, red2));
		assertTrue(canTarget(beneficial, red1, red2));
	}

	@Test
	void friendlyFireLetsTeammatesHarmAndHelpEachOther() {
		Player blue1 = player("blue");
		Player blue2 = player("blue");

		assertTrue(canTarget(harmful, blue1, blue2));
		assertTrue(canTarget(beneficial, blue1, blue2));
	}

	@Test
	void alliesAreSparedBothWays() {
		// Only red lists orange in its allies.
		Player red = player("red");
		Player orange = player("orange");

		assertFalse(canTarget(harmful, red, orange));
		assertFalse(canTarget(harmful, orange, red));
		assertTrue(canTarget(beneficial, red, orange));
		assertTrue(canTarget(beneficial, orange, red));
	}

	@Test
	void beneficialSpellsSkipEnemies() {
		Player red = player("red");
		Player blue = player("blue");

		assertTrue(canTarget(harmful, red, blue));
		assertFalse(canTarget(beneficial, red, blue));
	}

	@Test
	void spellsCastOnOneselfAreNeverBlocked() {
		Player red = player("red");

		assertTrue(canTarget(harmful, red, red));
		assertTrue(canTarget(beneficial, red, red));
	}

	@Test
	void operatorsAreInNoTeamUntilTheyJoinOne() {
		Player red = player("red");

		assertTrue(canTarget(harmful, admin(), red));
	}

	// Files

	@Test
	void membersAreKeptAfterAReload() {
		PlayerMock red = player("red");
		assertTrue(membersFile().exists());

		plugin.reload();
		assertEquals("red", teams.getTeam(red).getName());
	}

	@Test
	void membersOfATeamMissingFromTheConfigAreKept() {
		PlayerMock blue = player("blue");

		writeConfig("teams: {}");
		assertNull(teams.getTeam(blue));
		assertTrue(canTarget(beneficial, player(), blue));

		writeConfig(TEAMS);
		assertEquals("blue", teams.getTeam(blue).getName());
	}

	@Test
	void unknownAlliesAndInvalidNamesAreSkipped() {
		writeConfig("""
			teams:
			    red:
			        allies: [nobody]
			    "bad name":
			        open: true
			""");

		assertEquals(List.of("red"), teams.getTeams().stream().map(Team::getName).toList());
		assertTrue(teams.getTeam("red").getAllies().isEmpty());
	}

	@Test
	void anEmptyConfigHasNoTeams() {
		writeConfig("");
		assertTrue(teams.getTeams().isEmpty());
	}

	// Commands

	private List<String> command(Player sender, String... args) {
		assertTrue(server.dispatchCommand(sender, "seteams " + String.join(" ", args)));

		List<String> messages = new ArrayList<>();
		Component message;
		PlayerMock mock = (PlayerMock) sender;
		while ((message = mock.nextComponentMessage()) != null)
			messages.addAll(PlainTextComponentSerializer.plainText().serialize(message).lines().toList());
		return messages;
	}

	@Test
	void createSetAndAllyAreSavedInTheConfig() {
		PlayerMock admin = admin();

		assertEquals(List.of("Team Green created."), command(admin, "create", "green", "<green>Green"));
		command(admin, "set", "green", "friendly-fire", "true");
		command(admin, "set", "green", "open", "yes");
		assertEquals(List.of("Green and blue are now allies."), command(admin, "ally", "green", "blue"));

		YamlConfiguration saved = YamlConfiguration.loadConfiguration(configFile());
		assertEquals("<green>Green", saved.getString("teams.green.display-name"));
		assertTrue(saved.getBoolean("teams.green.friendly-fire"));
		assertTrue(saved.getBoolean("teams.green.open"));
		assertEquals(List.of("blue"), saved.getStringList("teams.green.allies"));
		assertEquals(List.of("orange"), saved.getStringList("teams.red.allies"), "the other teams are kept");

		plugin.reload();
		Team green = teams.getTeam("green");
		assertTrue(green.hasFriendlyFire());
		assertTrue(teams.areAllied(green, teams.getTeam("blue")));
	}

	@Test
	void createRefusesBadOrTakenNames() {
		PlayerMock admin = admin();

		assertEquals(List.of("'Bad!' is not a valid team name: use only a-z, 0-9, _ and -, at most 32."), command(admin, "create", "Bad!"));
		assertEquals(List.of("The team 'red' already exists."), command(admin, "create", "RED"));
	}

	@Test
	void deleteTakesTheMembersOutAndEndsTheAlliances() {
		PlayerMock orange = player("orange");

		assertEquals(List.of("Team Orange deleted."), command(admin(), "delete", "orange"));
		assertNull(teams.getTeam("orange"));
		assertNull(teams.getTeam(orange));
		assertTrue(teams.getTeam("red").getAllies().isEmpty());

		plugin.reload();
		assertNull(teams.getTeam("orange"), "deleted from the file too");
	}

	@Test
	void unallyEndsAnAllianceListedByEitherTeam() {
		PlayerMock admin = admin();

		assertEquals(List.of("Orange and Red are no longer allies."), command(admin, "unally", "orange", "red"));
		assertFalse(teams.areAllied(teams.getTeam("red"), teams.getTeam("orange")));
		assertEquals(List.of("Orange and Red are not allies."), command(admin, "unally", "orange", "red"));
		assertEquals(List.of("A team cannot be its own ally."), command(admin, "ally", "red", "red"));
	}

	@Test
	void playersJoinOpenTeamsOrTeamsTheyHaveThePermissionFor() {
		PlayerMock player = player();

		assertEquals(List.of("Team blue is not open."), command(player, "join", "blue"));
		assertNull(teams.getTeam(player));

		assertEquals(List.of("You are now in team Red."), command(player, "join", "red"));
		assertEquals("red", teams.getTeam(player).getName());
		assertEquals(List.of("You are already in team Red."), command(player, "join", "red"));

		player.addAttachment(plugin, TeamsCommand.JOIN_PERMISSION + "blue", true);
		now += 60_000;
		command(player, "join", "blue");
		assertEquals("blue", teams.getTeam(player).getName(), "one team at a time");

		assertEquals(List.of("You left team blue."), command(player, "leave"));
		assertNull(teams.getTeam(player));
		assertEquals(List.of("You are not in a team."), command(player, "leave"));
	}

	@Test
	void adminsPutPlayersInTeamsAndTakeThemOut() {
		PlayerMock admin = admin();
		PlayerMock player = player();

		assertEquals(List.of(player.getName() + " is now in team blue."), command(admin, "add", player.getName(), "blue"));
		assertEquals("blue", teams.getTeam(player).getName());
		assertEquals("You are now in team blue.", plain(player.nextComponentMessage()));

		assertEquals(List.of(player.getName() + " left team blue."), command(admin, "remove", player.getName()));
		assertNull(teams.getTeam(player));
		assertEquals(List.of(player.getName() + " is not in a team."), command(admin, "remove", player.getName()));
	}

	@Test
	void playersCannotManageTeams() {
		PlayerMock player = player();

		for (String sub : List.of("create green", "delete red", "set red open false", "ally red blue", "reload"))
			assertEquals(List.of("You do not have permission to do that."), command(player, sub.split(" ")));
		assertNotNull(teams.getTeam("red"));
	}

	@Test
	void infoAndListShowTheTeams() {
		PlayerMock red = player("red");

		assertEquals(List.of(
			"Team Red (red)",
			"Friendly fire: no",
			"Open: yes",
			"Allies: orange",
			"Members (1): " + red.getName()
		), command(red, "info", "red"));

		assertEquals(List.of(
			"Allies: red"
		), command(red, "info", "orange").stream().filter(line -> line.startsWith("Allies")).toList(), "both ways");

		assertEquals(List.of(
			"Teams (3):",
			"- blue (blue, 0 members)",
			"- Orange (orange, 0 members)",
			"- Red (red, 1 members)"
		), command(red, "list"));

		assertEquals(List.of("There is no team 'purple'."), command(red, "info", "purple"));
	}

	@Test
	void customMessagesReplaceTheDefaultOnes() {
		writeConfig(TEAMS + """
			messages:
			    joined: "Bienvenue chez <team>"
			    not-in-team: ""
			""");
		PlayerMock player = player();

		assertEquals(List.of("Bienvenue chez Red"), command(player, "join", "red"));
		command(player, "leave");
		assertEquals(List.of(), command(player, "leave"), "an empty message is not sent");
		assertEquals(List.of("There is no team 'x'."), command(player, "join", "x"), "the others stay");
	}

	@Test
	void playersWaitTheCooldownBeforeJoiningAnotherTeam() {
		PlayerMock player = player();
		player.addAttachment(plugin, TeamsCommand.JOIN_PERMISSION + "blue", true);

		command(player, "join", "red");
		assertEquals(List.of("You changed team not long ago: you can join a team again in 1m 0s."), command(player, "join", "blue"));
		assertEquals("red", teams.getTeam(player).getName());

		now += 59_500;
		assertEquals(List.of("You changed team not long ago: you can join a team again in 1s."), command(player, "join", "blue"));

		now += 500;
		assertEquals(List.of("You are now in team blue."), command(player, "join", "blue"));

		assertEquals(List.of("You left team blue."), command(player, "leave"), "leaving is never held");
		assertNull(teams.getTeam(player));
		assertEquals(List.of("You changed team not long ago: you can join a team again in 1m 0s."), command(player, "join", "red"));
		assertNull(teams.getTeam(player), "leaving starts the cooldown too");
	}

	@Test
	void adminsAndAddAreNotHeldByTheCooldown() {
		PlayerMock admin = admin();
		PlayerMock player = player();

		command(admin, "join", "red");
		assertEquals(List.of("You are now in team blue."), command(admin, "join", "blue"));

		command(player, "join", "red");
		command(admin, "add", player.getName(), "orange");
		assertEquals("orange", teams.getTeam(player).getName());
	}

	@Test
	void aCooldownOfZeroTurnsItOff() {
		writeConfig(TEAMS + "change-cooldown: 0\n");
		PlayerMock player = player();

		command(player, "join", "red");
		command(player, "leave");
		assertEquals(List.of("You are now in team Red."), command(player, "join", "red"));
	}

	@Test
	void formatsTheTimeLeft() {
		assertEquals("1s", TeamsCommand.formatTime(1));
		assertEquals("45s", TeamsCommand.formatTime(45_000));
		assertEquals("2m 5s", TeamsCommand.formatTime(125_000));
		assertEquals("1h 0m 20s", TeamsCommand.formatTime(3_620_000));
	}

	// Event

	private final List<TeamChangeEvent> events = new ArrayList<>();

	private void listenToChanges(boolean cancel) {
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onChange(TeamChangeEvent event) {
				events.add(event);
				event.setCancelled(cancel);
			}
		}, plugin);
	}

	@Test
	void changesCallTheEvent() {
		listenToChanges(false);
		PlayerMock player = player();

		command(player, "join", "red");
		command(admin(), "add", player.getName(), "blue");

		assertEquals(2, events.size());
		TeamChangeEvent join = events.get(0);
		assertEquals(TeamChangeEvent.Cause.JOIN, join.getCause());
		assertEquals(player.getUniqueId(), join.getPlayer().getUniqueId());
		assertNull(join.getOldTeam());
		assertEquals("red", join.getNewTeam().getName());

		TeamChangeEvent add = events.get(1);
		assertEquals(TeamChangeEvent.Cause.ADD, add.getCause());
		assertEquals("red", add.getOldTeam().getName());
		assertEquals("blue", add.getNewTeam().getName());

		events.clear();
		command(admin(), "add", player.getName(), "blue");
		assertTrue(events.isEmpty(), "no event when nothing changes");
	}

	@Test
	void cancellingTheEventKeepsThePlayerInTheirTeam() {
		PlayerMock player = player("red");
		listenToChanges(true);

		assertEquals(List.of("The team change was cancelled."), command(player, "leave"));
		assertEquals(List.of("The team change was cancelled."), command(admin(), "remove", player.getName()));
		assertFalse(teams.setTeam(player.getUniqueId(), teams.getTeam("blue")));
		assertEquals("red", teams.getTeam(player).getName());
		assertEquals(TeamChangeEvent.Cause.PLUGIN, events.getLast().getCause());

		plugin.reload();
		assertEquals("red", teams.getTeam(player).getName(), "nothing was saved");
	}

	@Test
	void deletingATeamCannotBeCancelled() {
		PlayerMock player = player("red");
		listenToChanges(true);

		command(admin(), "delete", "red");
		assertNull(teams.getTeam(player));

		TeamChangeEvent delete = events.getLast();
		assertEquals(TeamChangeEvent.Cause.DELETE, delete.getCause());
		assertFalse(delete.isCancellable());
		assertNull(delete.getNewTeam());
	}

	@Test
	void teamNamesIgnoreCase() {
		writeConfig("""
			teams:
			    Red:
			        open: true
			    red:
			        open: false
			""");

		assertEquals(1, teams.getTeams().size());
		assertTrue(teams.getTeam("RED").isOpen(), "the first one is kept");
	}

	@Test
	void tabCompletesTheCommandsAndTeams() {
		PlayerMock player = player();
		PlayerMock admin = admin();

		assertEquals(List.of("list", "info", "join", "leave"), server.getCommandTabComplete(player, "seteams "));
		assertTrue(server.getCommandTabComplete(admin, "seteams ").contains("create"));
		assertEquals(List.of("red"), server.getCommandTabComplete(player, "seteams join "), "only open teams");
		assertEquals(List.of("blue"), server.getCommandTabComplete(admin, "seteams info b"));
		assertEquals(List.of("friendly-fire"), server.getCommandTabComplete(admin, "seteams set red f"));
		assertEquals(List.of(), server.getCommandTabComplete(player, "seteams set red "));
	}

	private static String plain(Component component) {
		return component == null ? null : PlainTextComponentSerializer.plainText().serialize(component);
	}

	// Conditions

	private Condition condition(String name, String var) {
		ConditionManager manager = SpellEngine.services().getConditionManager();
		Condition condition = manager.getConditionByName(name);
		assertNotNull(condition, name + " is registered");
		assertTrue(condition.initialize(var));
		return condition;
	}

	@Test
	void conditionsCheckTheTeams() {
		Player red = player("red");
		Player orange = player("orange");
		Player blue = player("blue");
		Player loner = player();

		Condition inRed = condition("inteam", "red");
		assertTrue(inRed.check(red));
		assertFalse(inRed.check(blue));
		assertTrue(inRed.check(blue, red), "checks the target");

		Condition inAny = condition("inteam", "*");
		assertTrue(inAny.check(blue));
		assertFalse(inAny.check(loner));

		Condition same = condition("sameteam", "");
		assertTrue(same.check(red, player("red")));
		assertFalse(same.check(red, orange));
		assertFalse(same.check(loner, player()));

		Condition ally = condition("allyteam", "");
		assertTrue(ally.check(red, orange));
		assertTrue(ally.check(red, player("red")));
		assertFalse(ally.check(red, blue));
	}

}
