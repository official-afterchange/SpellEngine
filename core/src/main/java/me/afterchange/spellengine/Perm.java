package me.afterchange.spellengine;

import org.jetbrains.annotations.NotNull;

import org.bukkit.permissions.Permissible;

import org.incendo.cloud.permission.Permission;

public enum Perm implements Permission {
	
	SILENT("spellengine.silent"),
	NO_REAGENTS("spellengine.noreagents"),
	NO_COOLDOWN("spellengine.nocooldown"),
	NO_CAST_TIME("spellengine.nocasttime"),
	NO_TARGET("spellengine.notarget"),
	ADVANCED_SPELLBOOK("spellengine.advanced.spellbook"),
	ADVANCED_IMBUE("spellengine.advanced.imbue"),
	CAST("spellengine.cast."),
	LEARN("spellengine.learn."),
	GRANT("spellengine.grant."),
	TEMPGRANT("spellengine.tempgrant."),
	TEACH("spellengine.teach."),
	ADVANCED("spellengine.advanced."),
	ADVANCED_LIST("spellengine.advanced.list"),
	ADVANCED_FORGET("spellengine.advanced.forget"),
	ADVANCED_SCROLL("spellengine.advanced.scroll"),
	UPDATE("spellengine.update"),

	// Command permissions.
	COMMAND_HELP("spellengine.command.help"),
	COMMAND_RELOAD("spellengine.command.reload"),
	COMMAND_RELOAD_SPELLBOOK("spellengine.command.reload.spellbook"),
	COMMAND_RELOAD_EFFECTLIB("spellengine.command.reload.effectlib"),
	COMMAND_VALIDATE("spellengine.command.validate"),
	COMMAND_STORAGE_MIGRATE("spellengine.command.storage.migrate"),
	COMMAND_RESET_COOLDOWN("spellengine.command.resetcd"),
	COMMAND_MANA_SHOW("spellengine.command.mana.show"),
	COMMAND_MANA_RESET("spellengine.command.mana.reset"),
	COMMAND_MANA_SET_MAX("spellengine.command.mana.setmax"),
	COMMAND_MANA_ADD("spellengine.command.mana.add"),
	COMMAND_MANA_SET("spellengine.command.mana.set"),
	COMMAND_MANA_UPDATE_RANK("spellengine.command.mana.updaterank"),
	COMMAND_VARIABLE_SHOW("spellengine.command.variable.show"),
	COMMAND_VARIABLE_MODIFY("spellengine.command.variable.modify"),
	COMMAND_MAGIC_ITEM("spellengine.command.magicitem"),
	COMMAND_UTIL_LIST_GOALS("spellengine.command.util.listgoals"),
	COMMAND_PROFILE_REPORT("spellengine.command.profilereport"),
	COMMAND_DEBUG("spellengine.command.debug"),
	COMMAND_TASKINFO("spellengine.command.taskinfo"),
	COMMAND_CAST_POWER("spellengine.command.cast.power"),
	COMMAND_CAST_SELF("spellengine.command.cast.self"),
	COMMAND_CAST_SELF_HELPER("spellengine.command.cast.self.helper"),
	COMMAND_CAST_AS("spellengine.command.cast.as"),
	COMMAND_CAST_ON("spellengine.command.cast.on"),
	COMMAND_CAST_AT("spellengine.command.cast.at"),

	;

	private final String node;
	private final boolean requireOp;
	private final boolean requireNode;

	Perm(String node) {
		this(node, false);
	}

	Perm(String node, boolean requireOp) {
		this.node = node;
		this.requireOp = requireOp;
		requireNode = node != null;
	}

	public String getNode() {
		return node;
	}

	@Override
	public String toString() {
		return node;
	}

	public String getNode(Spell spell) {
		return node + spell.getPermissionName();
	}

	public boolean requiresOp() {
		return requireOp;
	}

	public boolean requiresNode() {
		return requireNode;
	}
	
	public boolean has(Permissible permissible) {
		if (requiresOp() && !permissible.isOp()) return false;
		if (requiresNode() && !permissible.hasPermission(getNode())) return false;
		return true;
	}
	
	public boolean has(Permissible permissible, Spell spell) {
		if (requiresOp() && !permissible.isOp()) return false;
		if (requiresNode() && !permissible.hasPermission(getNode(spell))) return false;
		return true;
	}

	@Override
	public @NotNull String permissionString() {
		return node;
	}

}
