package me.afterchange.spellengine.teams;

import java.util.*;
import java.util.stream.Stream;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

/**
 * /spellengineteams (alias /seteams): manage the teams and join or leave them.
 */
final class TeamsCommand implements CommandExecutor, TabCompleter {

	static final String USE_PERMISSION = "spellengineteams.use";
	static final String MANAGE_PERMISSION = "spellengineteams.manage";
	static final String JOIN_PERMISSION = "spellengineteams.join.";

	private static final List<String> PLAYER_COMMANDS = List.of("list", "info", "join", "leave");
	private static final List<String> MANAGE_COMMANDS = List.of("create", "delete", "add", "remove", "set", "ally", "unally", "reload");
	private static final List<String> SETTINGS = List.of("friendly-fire", "open", "display-name");

	private final SpellEngineTeams plugin;

	TeamsCommand(SpellEngineTeams plugin) {
		this.plugin = plugin;
	}

	private TeamManager teams() {
		return plugin.getTeamManager();
	}

	private Messages messages() {
		return plugin.getMessages();
	}

	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
		String sub = args.length == 0 ? "" : args[0].toLowerCase();

		boolean manage = MANAGE_COMMANDS.contains(sub);
		if (!manage && !PLAYER_COMMANDS.contains(sub)) {
			messages().send(sender, "usage", Placeholder.unparsed("label", label));
			return true;
		}
		if (!sender.hasPermission(manage ? MANAGE_PERMISSION : USE_PERMISSION)) {
			messages().send(sender, "no-permission");
			return true;
		}

		String[] rest = Arrays.copyOfRange(args, 1, args.length);
		switch (sub) {
			case "list" -> list(sender);
			case "info" -> info(sender, label, rest);
			case "join" -> join(sender, label, rest);
			case "leave" -> leave(sender);
			case "create" -> create(sender, label, rest);
			case "delete" -> delete(sender, label, rest);
			case "add" -> add(sender, label, rest);
			case "remove" -> remove(sender, label, rest);
			case "set" -> set(sender, label, rest);
			case "ally" -> ally(sender, label, rest, true);
			case "unally" -> ally(sender, label, rest, false);
			case "reload" -> {
				plugin.reload();
				messages().send(sender, "reloaded");
			}
		}
		return true;
	}

	// Player commands

	private void list(CommandSender sender) {
		Collection<Team> all = teams().getTeams();
		if (all.isEmpty()) {
			messages().send(sender, "list-empty");
			return;
		}

		messages().send(sender, "list-header", Placeholder.unparsed("count", String.valueOf(all.size())));
		for (Team team : all) {
			messages().send(sender, "list-entry", team(team),
				Placeholder.unparsed("members", String.valueOf(teams().getMembers(team).size())));
		}
	}

	private void info(CommandSender sender, String label, String[] args) {
		if (args.length != 1) {
			usage(sender, label, "info <team>");
			return;
		}

		Team team = findTeam(sender, args[0]);
		if (team == null) return;

		List<String> names = teams().getMembers(team).stream()
			.map(id -> Bukkit.getOfflinePlayer(id).getName())
			.filter(Objects::nonNull)
			.sorted(String.CASE_INSENSITIVE_ORDER)
			.toList();

		List<String> allies = allAllies(team);

		messages().send(sender, "info", team(team),
			Placeholder.unparsed("friendly_fire", yesNo(team.hasFriendlyFire())),
			Placeholder.unparsed("open", yesNo(team.isOpen())),
			Placeholder.unparsed("allies", allies.isEmpty() ? "-" : String.join(", ", allies)),
			Placeholder.unparsed("count", String.valueOf(names.size())),
			Placeholder.unparsed("members", names.isEmpty() ? "-" : String.join(", ", names)));
	}

	/**
	 * The allies of a team, counting the teams that list it as their ally.
	 */
	private List<String> allAllies(Team team) {
		return teams().getTeams().stream()
			.filter(other -> other != team && teams().areAllied(team, other))
			.map(Team::getName)
			.toList();
	}

	private void join(CommandSender sender, String label, String[] args) {
		if (!(sender instanceof Player player)) {
			messages().send(sender, "players-only");
			return;
		}
		if (args.length != 1) {
			usage(sender, label, "join <team>");
			return;
		}

		Team team = findTeam(sender, args[0]);
		if (team == null) return;

		if (!canJoin(player, team)) {
			messages().send(sender, "team-closed", team(team));
			return;
		}
		if (teams().getTeam(player) == team) {
			messages().send(sender, "already-in-team", team(team));
			return;
		}

		long cooldown = player.hasPermission(MANAGE_PERMISSION) ? 0 : teams().getRemainingCooldown(player.getUniqueId());
		if (cooldown > 0) {
			messages().send(sender, "change-cooldown", Placeholder.unparsed("time", formatTime(cooldown)));
			return;
		}

		if (!teams().setTeam(player.getUniqueId(), team, TeamChangeEvent.Cause.JOIN)) {
			messages().send(sender, "change-cancelled");
			return;
		}
		messages().send(sender, "joined", team(team));
	}

	/**
	 * @return the time, rounded up to the second: "45s", "2m 5s", "1h 3m 20s"
	 */
	static String formatTime(long millis) {
		long seconds = (millis + 999) / 1000;
		long hours = seconds / 3600, minutes = seconds % 3600 / 60;
		seconds %= 60;

		StringBuilder time = new StringBuilder();
		if (hours > 0) time.append(hours).append("h ");
		if (hours > 0 || minutes > 0) time.append(minutes).append("m ");
		return time.append(seconds).append('s').toString();
	}

	private boolean canJoin(Player player, Team team) {
		return team.isOpen() || player.hasPermission(JOIN_PERMISSION + team.getName()) || player.hasPermission(MANAGE_PERMISSION);
	}

	private void leave(CommandSender sender) {
		if (!(sender instanceof Player player)) {
			messages().send(sender, "players-only");
			return;
		}

		Team team = teams().getTeam(player);
		if (team == null) {
			messages().send(sender, "not-in-team");
			return;
		}

		if (!teams().setTeam(player.getUniqueId(), null, TeamChangeEvent.Cause.LEAVE)) {
			messages().send(sender, "change-cancelled");
			return;
		}
		messages().send(sender, "left", team(team));
	}

	// Manage commands

	private void create(CommandSender sender, String label, String[] args) {
		if (args.length < 1) {
			usage(sender, label, "create <team> [display name]");
			return;
		}

		String name = args[0].toLowerCase();
		if (!TeamManager.NAME_PATTERN.matcher(name).matches()) {
			messages().send(sender, "invalid-name", Placeholder.unparsed("name", args[0]));
			return;
		}

		Team team = teams().createTeam(name);
		if (team == null) {
			messages().send(sender, "team-exists", Placeholder.unparsed("name", name));
			return;
		}

		if (args.length > 1) {
			team.setDisplayName(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
			teams().saveTeams();
		}
		messages().send(sender, "created", team(team));
	}

	private void delete(CommandSender sender, String label, String[] args) {
		if (args.length != 1) {
			usage(sender, label, "delete <team>");
			return;
		}

		Team team = findTeam(sender, args[0]);
		if (team == null) return;

		teams().deleteTeam(team);
		messages().send(sender, "deleted", team(team));
	}

	private void add(CommandSender sender, String label, String[] args) {
		if (args.length != 2) {
			usage(sender, label, "add <player> <team>");
			return;
		}

		OfflinePlayer player = findPlayer(sender, args[0]);
		if (player == null) return;
		Team team = findTeam(sender, args[1]);
		if (team == null) return;

		if (!teams().setTeam(player.getUniqueId(), team, TeamChangeEvent.Cause.ADD)) {
			messages().send(sender, "change-cancelled");
			return;
		}
		messages().send(sender, "added", team(team), Placeholder.unparsed("player", name(player, args[0])));
		if (player.getPlayer() != null && player.getPlayer() != sender)
			messages().send(player.getPlayer(), "joined", team(team));
	}

	private void remove(CommandSender sender, String label, String[] args) {
		if (args.length != 1) {
			usage(sender, label, "remove <player>");
			return;
		}

		OfflinePlayer player = findPlayer(sender, args[0]);
		if (player == null) return;

		Team team = teams().getTeam(player.getUniqueId());
		if (team == null) {
			messages().send(sender, "player-not-in-team", Placeholder.unparsed("player", name(player, args[0])));
			return;
		}

		if (!teams().setTeam(player.getUniqueId(), null, TeamChangeEvent.Cause.REMOVE)) {
			messages().send(sender, "change-cancelled");
			return;
		}
		messages().send(sender, "removed", team(team), Placeholder.unparsed("player", name(player, args[0])));
		if (player.getPlayer() != null && player.getPlayer() != sender)
			messages().send(player.getPlayer(), "left", team(team));
	}

	private void set(CommandSender sender, String label, String[] args) {
		if (args.length < 3 || !SETTINGS.contains(args[1].toLowerCase())) {
			usage(sender, label, "set <team> <friendly-fire|open|display-name> <value>");
			return;
		}

		Team team = findTeam(sender, args[0]);
		if (team == null) return;

		String setting = args[1].toLowerCase();
		String value = String.join(" ", Arrays.copyOfRange(args, 2, args.length));

		if (setting.equals("display-name")) {
			team.setDisplayName(value);
		} else {
			Boolean bool = parseBoolean(value);
			if (bool == null) {
				messages().send(sender, "invalid-value", Placeholder.unparsed("value", value));
				return;
			}

			if (setting.equals("friendly-fire")) team.setFriendlyFire(bool);
			else team.setOpen(bool);
		}

		teams().saveTeams();
		messages().send(sender, "set", team(team), Placeholder.unparsed("setting", setting), Placeholder.unparsed("value", value));
	}

	private void ally(CommandSender sender, String label, String[] args, boolean allied) {
		if (args.length != 2) {
			usage(sender, label, (allied ? "ally" : "unally") + " <team> <team>");
			return;
		}

		Team first = findTeam(sender, args[0]);
		if (first == null) return;
		Team second = findTeam(sender, args[1]);
		if (second == null) return;

		if (first == second) {
			messages().send(sender, "ally-self");
			return;
		}

		TagResolver placeholders = TagResolver.resolver(
			Placeholder.parsed("first", first.getDisplayName()),
			Placeholder.parsed("second", second.getDisplayName())
		);

		if (allied && teams().areAllied(first, second)) {
			messages().send(sender, "already-allied", placeholders);
			return;
		}
		if (!teams().setAllied(first, second, allied)) {
			messages().send(sender, "not-allied", placeholders);
			return;
		}

		messages().send(sender, allied ? "allied" : "unallied", placeholders);
	}

	// Helpers

	private @Nullable Team findTeam(CommandSender sender, String name) {
		Team team = teams().getTeam(name);
		if (team == null) messages().send(sender, "unknown-team", Placeholder.unparsed("name", name));
		return team;
	}

	private @Nullable OfflinePlayer findPlayer(CommandSender sender, String name) {
		OfflinePlayer player = Bukkit.getPlayerExact(name);
		if (player == null) player = Bukkit.getOfflinePlayerIfCached(name);
		if (player == null) messages().send(sender, "unknown-player", Placeholder.unparsed("player", name));
		return player;
	}

	private static String name(OfflinePlayer player, String fallback) {
		String name = player.getName();
		return name == null ? fallback : name;
	}

	private void usage(CommandSender sender, String label, String usage) {
		messages().send(sender, "usage-command", Placeholder.unparsed("usage", "/" + label + " " + usage));
	}

	private static TagResolver team(Team team) {
		return TagResolver.resolver(
			Placeholder.parsed("team", team.getDisplayName()),
			Placeholder.unparsed("name", team.getName())
		);
	}

	private static String yesNo(boolean value) {
		return value ? "yes" : "no";
	}

	private static @Nullable Boolean parseBoolean(String value) {
		return switch (value.toLowerCase()) {
			case "true", "yes", "on" -> true;
			case "false", "no", "off" -> false;
			default -> null;
		};
	}

	// Tab completion

	@Override
	public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
		boolean manage = sender.hasPermission(MANAGE_PERMISSION);
		boolean use = sender.hasPermission(USE_PERMISSION);

		if (args.length == 1) {
			List<String> subs = new ArrayList<>();
			if (use) subs.addAll(PLAYER_COMMANDS);
			if (manage) subs.addAll(MANAGE_COMMANDS);
			return filter(subs.stream(), args[0]);
		}

		String sub = args[0].toLowerCase();
		if (MANAGE_COMMANDS.contains(sub) ? !manage : !use) return List.of();

		String last = args[args.length - 1];
		int position = args.length - 1;

		return switch (sub) {
			case "info", "delete" -> position == 1 ? filter(teamNames(), last) : List.of();
			case "join" -> position == 1 && sender instanceof Player player
				? filter(teams().getTeams().stream().filter(team -> canJoin(player, team)).map(Team::getName), last)
				: List.of();
			case "add" -> switch (position) {
				case 1 -> filter(playerNames(), last);
				case 2 -> filter(teamNames(), last);
				default -> List.of();
			};
			case "remove" -> position == 1 ? filter(playerNames(), last) : List.of();
			case "ally", "unally" -> position <= 2 ? filter(teamNames(), last) : List.of();
			case "set" -> switch (position) {
				case 1 -> filter(teamNames(), last);
				case 2 -> filter(SETTINGS.stream(), last);
				case 3 -> args[2].equalsIgnoreCase("display-name") ? List.of() : filter(Stream.of("true", "false"), last);
				default -> List.of();
			};
			default -> List.of();
		};
	}

	private Stream<String> teamNames() {
		return teams().getTeams().stream().map(Team::getName);
	}

	private static Stream<String> playerNames() {
		return Bukkit.getOnlinePlayers().stream().map(Player::getName);
	}

	private static List<String> filter(Stream<String> options, String prefix) {
		String lower = prefix.toLowerCase();
		return options.filter(option -> option.toLowerCase().startsWith(lower)).toList();
	}

}
