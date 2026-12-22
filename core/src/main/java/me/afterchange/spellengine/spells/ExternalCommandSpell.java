package me.afterchange.spellengine.spells;

import me.afterchange.spellengine.util.SharedResource;
import java.util.List;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.command.CommandSender;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.util.messagelistener.MessageListener;
import me.afterchange.spellengine.util.messagelistener.MessageListenerFactory;
import me.afterchange.spellengine.util.messagelistener.MessageListener.ListenerData;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.ValidTargetList;
import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class ExternalCommandSpell extends TargetedSpell implements TargetedEntitySpell {

	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<MessageListener> MESSAGE_LISTENER = new SharedResource<>(MessageListener::turnOff);

	private final List<String> commandToBlock;
	private final List<String> commandToExecute;
	private final List<String> commandToExecuteLater;
	private final List<String> temporaryPermissions;

	private final ConfigData<Integer> commandDelay;

	private final boolean requirePlayerTarget;
	private final ConfigData<Boolean> blockChatOutput;
	private final ConfigData<Boolean> doVariableReplacement;
	private final ConfigData<Boolean> executeAsTargetInstead;
	private final ConfigData<Boolean> executeOnConsoleInstead;
	private final ConfigData<Boolean> useTargetVariablesInstead;

	private final String strCantUseCommand;

	private final ConfigData<String> storeChatOutput;
	private final ConfigData<String> strBlockedOutput;

	private final ConfigData<Boolean> allowTargetSelectors;
	private final String strSelectorNotAllowed;

	public ExternalCommandSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		commandToBlock = getConfigStringList("command-to-block", null);
		commandToExecute = getConfigStringList("command-to-execute", null);
		commandToExecuteLater = getConfigStringList("command-to-execute-later", null);
		temporaryPermissions = getConfigStringList("temporary-permissions", null);

		commandDelay = getConfigDataInt("command-delay", 0);

		if (config.contains(internalKey + "temporary-op"))
			MagicLog.error("ExternalCommandSpell '" + internalName + "' uses 'temporary-op', which was removed: it made the player"
				+ " an operator, and a crash at that moment left them one. Use 'temporary-permissions' with the permissions the commands need.");
		blockChatOutput = getConfigDataBoolean("block-chat-output", false);
		requirePlayerTarget = getConfigBoolean("require-player-target", false);
		doVariableReplacement = getConfigDataBoolean("do-variable-replacement", false);
		executeAsTargetInstead = getConfigDataBoolean("execute-as-target-instead", false);
		executeOnConsoleInstead = getConfigDataBoolean("execute-on-console-instead", false);
		useTargetVariablesInstead = getConfigDataBoolean("use-target-variables-instead", false);

		strNoTarget = getConfigString("str-no-target", "No target found.");
		strCantUseCommand = getConfigString("str-cant-use-command", "&4You don't have permission to do that.");

		strBlockedOutput = getConfigDataString("str-blocked-output", "");

		allowTargetSelectors = getConfigDataBoolean("allow-target-selectors", false);
		strSelectorNotAllowed = getConfigString("str-selector-not-allowed", "&4You cannot use target selectors (@) here.");
		storeChatOutput = getConfigDataString("store-chat-output", null);

		if (requirePlayerTarget) validTargetList = new ValidTargetList(true, false);

		MESSAGE_LISTENER.acquire(MessageListenerFactory::create);
	}

	/**
	 * Stops blocking and recording the player's chat output on the next tick. Commands dispatched while a command
	 * runs (such as {@code /c <spell>}) are queued by the server until it ends, so their output comes after this cast.
	 */
	private static void stopListening(Player player) {
		MessageListener listener = MESSAGE_LISTENER.get();
		MagicScheduler.runLater(() -> listener.removePlayer(player), 1);
	}

	private static boolean hasTargetSelector(SpellData data) {
		if (!data.hasArgs()) return false;
		for (String arg : data.args()) {
			if (arg != null && arg.contains("@")) return true;
		}
		return false;
	}

	@Override
	public void turnOff() {
		MESSAGE_LISTENER.release();
	}

	/**
	 * Runs a command, giving a player the {@code temporary-permissions} it lacks for this command only. The
	 * permissions are taken back as soon as the command returns, so that neither a reload nor a crash can leave
	 * them, and so that the commands after a {@code DELAY} get them too.
	 */
	private void dispatch(CommandSender sender, String command) {
		PermissionAttachment attachment = null;
		if (sender instanceof Player && temporaryPermissions != null) {
			for (String perm : temporaryPermissions) {
				perm = perm.trim();
				if (perm.isEmpty() || sender.hasPermission(perm)) continue;

				if (attachment == null) attachment = sender.addAttachment(SpellEngine.getInstance());
				attachment.setPermission(perm, true);
			}
		}

		try {
			Bukkit.dispatchCommand(sender, command);
		} finally {
			if (attachment != null) attachment.remove();
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		if (requirePlayerTarget) {
			TargetInfo<Player> info = getTargetedPlayer(data);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();
		}

		process(data.caster(), data.target(), data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		process(data.caster(), data.target(), data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		if (!requirePlayerTarget) {
			process(sender, null, new SpellData(null, 1f, args));
			return true;
		}
		return false;
	}

	private void process(CommandSender sender, LivingEntity target, SpellData data) {
		// A player's arguments go into the commands: a selector such as @a would make them act on every player.
		if (sender instanceof Player player && hasTargetSelector(data) && !allowTargetSelectors.get(data)) {
			sendMessage(strSelectorNotAllowed, player, data);
			return;
		}

		boolean executeAsTargetInstead = this.executeAsTargetInstead.get(data);
		boolean executeOnConsoleInstead = this.executeOnConsoleInstead.get(data);

		// Get actual sender
		CommandSender actualSender;
		if (executeAsTargetInstead) actualSender = target;
		else if (executeOnConsoleInstead) actualSender = Bukkit.getConsoleSender();
		else actualSender = sender;
		if (actualSender == null) return;

		// Perform commands
		Player listening = null;
		try {
			if (commandToExecute != null && !commandToExecute.isEmpty()) {
				if (sender instanceof Player player) {
					listening = player;
					ListenerData listenerData = new ListenerData(
							blockChatOutput.get(data),
							strBlockedOutput.get(data),
							storeChatOutput.get(data)
					);
					MESSAGE_LISTENER.get().addPlayer(player, listenerData);
				}

				int delay = 0;
				LivingEntity varOwner, varTarget;
				if (useTargetVariablesInstead.get(data)) {
					varOwner = target;
					varTarget = sender instanceof LivingEntity le ? le : null;
				} else {
					varOwner = sender instanceof LivingEntity le ? le : null;
					varTarget = target;
				}
				SpellData varData = data.builder().caster(varOwner).target(varTarget).build();

				boolean doVariableReplacement = this.doVariableReplacement.get(data);
				for (String comm : commandToExecute) {
					if (comm == null || comm.isEmpty()) continue;
					if (doVariableReplacement)
						comm = MessageUtil.doReplacements(comm, varOwner, varData);
					if (data.hasArgs()) {
						for (int i = 0; i < data.args().length; i++) {
							comm = comm.replace("%" + (i + 1), data.args()[i]);
						}
					}
					if (comm.startsWith("DELAY ")) {
						String[] split = comm.split(" ");
						delay += Integer.parseInt(split[1]);
					} else if (delay > 0) {
						final CommandSender s = actualSender;
						final String c = comm;
						MagicScheduler.runLater(() -> dispatch(s, c), delay);
					} else {
						dispatch(actualSender, comm);
					}
				}
			}
		} catch (Exception e) {
			MagicLog.error("ExternalCommandSpell '" + internalName + "' failed to run its commands.", e);
		} finally {
			// Even after an error: the player's chat would otherwise stay blocked.
			if (listening != null) stopListening(listening);
		}

		// Effects
		if (sender instanceof BlockCommandSender commandBlock) {
			playSpellEffects(EffectPosition.CASTER, commandBlock.getBlock().getLocation(), data);
		} else playSpellEffects(data);

		// Add delayed command
		if (commandToExecuteLater != null && !commandToExecuteLater.isEmpty() && !commandToExecuteLater.get(0).isEmpty()) {
			MagicScheduler.runLater(new DelayedCommand(sender, target, data, executeAsTargetInstead, executeOnConsoleInstead), commandDelay.get(data));
		}
	}

	@EventHandler
	public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
		if (event.getPlayer().isOp()) return;
		if (commandToBlock == null) return;
		if (commandToBlock.isEmpty()) return;
		String msg = event.getMessage().toLowerCase(Locale.ROOT);
		for (String comm : commandToBlock) {
			comm = comm.trim().toLowerCase(Locale.ROOT);
			if (comm.startsWith("/")) comm = comm.substring(1);
			if (comm.isEmpty()) continue;
			// The command itself, not another one starting with its name (blocking "home" keeps "/homes").
			if (!msg.equals("/" + comm) && !msg.startsWith("/" + comm + " ")) continue;

			event.setCancelled(true);
			sendMessage(strCantUseCommand, event.getPlayer(), SpellData.NULL);
			return;
		}
	}

	public boolean requiresPlayerTarget() {
		return requirePlayerTarget;
	}

	private class DelayedCommand implements Runnable {

		private final CommandSender sender;
		private final LivingEntity target;
		private final SpellData data;

		private final boolean executeOnConsoleInstead;
		private final boolean executeAsTargetInstead;

		private DelayedCommand(CommandSender sender, LivingEntity target, SpellData data, boolean executeAsTargetInstead, boolean executeOnConsoleInstead) {
			this.sender = sender;
			this.target = target;
			this.data = data;

			this.executeAsTargetInstead = executeAsTargetInstead;
			this.executeOnConsoleInstead = executeOnConsoleInstead;
		}

		@Override
		public void run() {
			// Get actual sender
			CommandSender actualSender;
			if (executeAsTargetInstead) actualSender = target;
			else if (executeOnConsoleInstead) actualSender = Bukkit.getConsoleSender();
			else actualSender = sender;
			if (actualSender == null) return;

			// Run commands
			try {
				if (sender instanceof Player player) {
					ListenerData listenerData = new ListenerData(
							blockChatOutput.get(data),
							strBlockedOutput.get(data),
							storeChatOutput.get(data)
					);
					MESSAGE_LISTENER.get().addPlayer(player, listenerData);
				}

				LivingEntity varOwner, varTarget;
				if (useTargetVariablesInstead.get(data)) {
					varOwner = target;
					varTarget = sender instanceof LivingEntity le ? le : null;
				} else {
					varOwner = sender instanceof LivingEntity le ? le : null;
					varTarget = target;
				}
				SpellData varData = data.builder().caster(varOwner).target(varTarget).build();

				boolean doVariableReplacement = ExternalCommandSpell.this.doVariableReplacement.get(data);
				for (String comm : commandToExecuteLater) {
					if (comm == null || comm.isEmpty()) continue;

					if (doVariableReplacement)
						comm = MessageUtil.doReplacements(comm, varOwner, varData);
					if (data.hasArgs()) {
						for (int i = 0; i < data.args().length; i++) {
							comm = comm.replace("%" + (i + 1), data.args()[i]);
						}
					}

					dispatch(actualSender, comm);
				}
			} catch (Exception e) {
				MagicLog.error("ExternalCommandSpell '" + internalName + "' failed to run its commands.", e);
			} finally {
				// Even after an error: the player's chat would otherwise stay blocked.
				if (sender instanceof Player player) stopListening(player);
			}

			// Graphical effect
			if (sender == null) return;
			if (sender instanceof LivingEntity caster) playSpellEffects(EffectPosition.DISABLED, caster, data);
			else if (sender instanceof BlockCommandSender commandBlock)
				playSpellEffects(EffectPosition.DISABLED, commandBlock.getBlock().getLocation(), data);
		}

	}

}
