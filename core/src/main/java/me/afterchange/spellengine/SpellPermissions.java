package me.afterchange.spellengine;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.PluginManager;
import org.bukkit.permissions.PermissionDefault;

import me.afterchange.spellengine.util.config.MagicConfig;

/**
 * Registers the permissions of every spell (grant, tempgrant, learn, cast, teach), their {@code *} parents,
 * and the advanced, op and command permissions.
 */
final class SpellPermissions {

	private SpellPermissions() {
	}

	/**
	 * The options of general.yml read here, for a load that registers no permission.
	 */
	static final List<String> OPTIONS = List.of("ops-ignore-reagents", "ops-ignore-cooldowns", "ops-ignore-cast-times");

	static void register(List<Spell> spells, MagicConfig config, boolean defaultAllPermsFalse, boolean tempGrantPermsEnabled) {
		List<Permission> permissions = new ArrayList<>();
		Map<String, Boolean> grantChildren = new HashMap<>();
		Map<String, Boolean> learnChildren = new HashMap<>();
		Map<String, Boolean> castChildren = new HashMap<>();
		Map<String, Boolean> teachChildren = new HashMap<>();
		Map<String, Boolean> advancedChildren = new HashMap<>();

		PermissionDefault defaultValue = defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE;

		// Spell permissions
		spells.stream()
			.filter(Predicate.not(Spell::isHelperSpell))
			.collect(Collectors.toMap(s -> s.getPermissionName().toLowerCase(), Spell::isAlwaysGranted, Boolean::logicalOr))
			.forEach((permissionName, alwaysGranted) -> {
				if (permissionName.equals("*")) return;

				if (!alwaysGranted) {
					String grant = Perm.GRANT + permissionName;

					permissions.add(new Permission(grant, PermissionDefault.FALSE));
					grantChildren.put(grant, true);
				}

				if (tempGrantPermsEnabled)
					permissions.add(new Permission(Perm.TEMPGRANT + permissionName, PermissionDefault.FALSE));

				String learn = Perm.LEARN + permissionName;
				permissions.add(new Permission(learn, defaultValue));
				learnChildren.put(learn, true);

				String cast = Perm.CAST + permissionName;
				permissions.add(new Permission(cast, defaultValue));
				castChildren.put(cast, true);

				String teach = Perm.TEACH + permissionName;
				permissions.add(new Permission(teach, defaultValue));
				teachChildren.put(teach, true);
			});

		// Advanced permissions
		permissions.add(new Permission(Perm.ADVANCED_LIST.getNode(), PermissionDefault.FALSE));
		advancedChildren.put(Perm.ADVANCED_LIST.getNode(), true);

		permissions.add(new Permission(Perm.ADVANCED_FORGET.getNode(), PermissionDefault.FALSE));
		advancedChildren.put(Perm.ADVANCED_FORGET.getNode(), true);

		permissions.add(new Permission(Perm.ADVANCED_SCROLL.getNode(), PermissionDefault.FALSE));
		advancedChildren.put(Perm.ADVANCED_SCROLL.getNode(), true);

		boolean opsIgnoreReagents = config.getBoolean("general.ops-ignore-reagents", false);
		boolean opsIgnoreCooldowns = config.getBoolean("general.ops-ignore-cooldowns", false);
		boolean opsIgnoreCastTimes = config.getBoolean("general.ops-ignore-cast-times", false);

		// Op permissions
		permissions.add(new Permission(
			Perm.NO_REAGENTS.getNode(),
			"Allows casting without needing reagents",
			opsIgnoreReagents ? PermissionDefault.OP : PermissionDefault.FALSE
		));

		permissions.add(new Permission(
			Perm.NO_COOLDOWN.getNode(),
			"Allows casting without being affected by cooldowns",
			opsIgnoreCooldowns ? PermissionDefault.OP : PermissionDefault.FALSE
		));

		permissions.add(new Permission(
			Perm.NO_CAST_TIME.getNode(),
			"Allows casting without being affected by cast times",
			opsIgnoreCastTimes ? PermissionDefault.OP : PermissionDefault.FALSE
		));

		permissions.add(new Permission(
			Perm.NO_TARGET.getNode(),
			"Prevents being targeted by any targeted spells",
			PermissionDefault.FALSE
		));

		permissions.add(new Permission(
			Perm.SILENT.getNode(),
			"Prevents cast messages from being broadcast to players",
			PermissionDefault.FALSE
		));

		// Command permissions
		permissions.add(new Permission(Perm.COMMAND_HELP.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_RELOAD.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_VALIDATE.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_RELOAD_SPELLBOOK.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_RELOAD_EFFECTLIB.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_STORAGE_MIGRATE.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_RESET_COOLDOWN.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_SHOW.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_RESET.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_SET_MAX.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_ADD.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_SET.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MANA_UPDATE_RANK.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_VARIABLE_SHOW.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_VARIABLE_MODIFY.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_MAGIC_ITEM.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_UTIL_LIST_GOALS.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_PROFILE_REPORT.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_DEBUG.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_TASKINFO.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_CAST_POWER.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_CAST_SELF.getNode(), PermissionDefault.TRUE));
		permissions.add(new Permission(Perm.COMMAND_CAST_AS.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_CAST_ON.getNode(), PermissionDefault.OP));
		permissions.add(new Permission(Perm.COMMAND_CAST_AT.getNode(), PermissionDefault.OP));

		permissions.add(new Permission(Perm.GRANT + "*", PermissionDefault.FALSE, grantChildren));
		permissions.add(new Permission(Perm.LEARN + "*", defaultValue, learnChildren));
		permissions.add(new Permission(Perm.CAST + "*", defaultValue, castChildren));
		permissions.add(new Permission(Perm.TEACH + "*", defaultValue, teachChildren));
		permissions.add(new Permission(Perm.ADVANCED + "*", defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.OP, advancedChildren));

		PluginManager pluginManager = Bukkit.getPluginManager();
		permissions.forEach(pluginManager::removePermission);
		//noinspection UnstableApiUsage
		pluginManager.addPermissions(permissions);
	}

	/**
	 * Removes the {@code *} permissions, so the next load can give them the new spells as children.
	 */
	static void removeStarPermissions() {
		PluginManager pluginManager = Bukkit.getPluginManager();
		pluginManager.removePermission(Perm.GRANT + "*");
		pluginManager.removePermission(Perm.CAST + "*");
		pluginManager.removePermission(Perm.LEARN + "*");
		pluginManager.removePermission(Perm.TEACH + "*");
	}

}
