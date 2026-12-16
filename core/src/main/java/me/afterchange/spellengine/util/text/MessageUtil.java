package me.afterchange.spellengine.util.text;

import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import me.clip.placeholderapi.PlaceholderAPI;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.variables.variabletypes.GlobalVariable;
import me.afterchange.spellengine.variables.variabletypes.GlobalStringVariable;
import me.afterchange.spellengine.variables.variabletypes.PlayerStringVariable;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.Util;

/**
 * Message sending and formatting: argument, variable, PlaceholderAPI and target name replacements.
 */
public final class MessageUtil {

	private MessageUtil() {
	}

	public static void sendMessage(Player recipient, String message) {
		sendMessage(message, recipient, SpellData.NULL);
	}

	/**
	 * Sends a message to a player. This method also does color replacement and has multi-line functionality.
	 *
	 * @param recipient the living entity to send the message to
	 * @param message   the message to send
	 * @param args      spell arguments
	 */
	public static void sendMessage(String message, LivingEntity recipient, String[] args) {
		sendMessage(message, recipient, SpellData.NULL.args(args));
	}

	/**
	 * Sends a message to a player, first making the specified replacements. This method also does color replacement and has multi-line functionality.
	 *
	 * @param recipient    the player to send the message to
	 * @param message      the message to send
	 * @param replacements the replacements to be made, in pairs
	 */
	public static void sendMessageAndFormat(Player recipient, String message, String... replacements) {
		sendMessage(message, recipient, SpellData.NULL, replacements);
	}

	/**
	 * Sends a message to a player, first making the specified replacements.This method also does color replacement and has multi-line functionality.
	 *
	 * @param message      the message to send
	 * @param recipient    the player to send the message to
	 * @param args         the arguments of associated spell cast
	 * @param replacements the replacements to be made, in pairs
	 */
	public static void sendMessageAndFormat(String message, LivingEntity recipient, String[] args, String... replacements) {
		sendMessage(message, recipient, SpellData.NULL.args(args), replacements);
	}

	/**
	 * Sends a message to a player, first by applying replacement using {@link MessageUtil#doReplacements}, then converting
	 * to a component using {@link Util#getMiniMessage}.
	 *
	 * @param message      the message to send
	 * @param recipient    the player to send the message to
	 * @param data         the data of associated spell cast
	 * @param replacements the replacements to be made, in pairs
	 */
	public static void sendMessage(String message, LivingEntity recipient, SpellData data, String... replacements) {
		if (!(recipient instanceof Player) || message == null || message.isEmpty()) return;

		message = doReplacements(message, recipient, data, replacements);

		recipient.sendMessage(ComponentUtil.getMessageText(message));
	}

	private static final Pattern chatVarMatchPattern = Pattern.compile("%var:(\\w+)(?::(\\d+))?%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doSubjectVariableReplacements(Player player, String string) {
		if (string == null || string.isEmpty() || SpellEngine.services().getVariableManager() == null) return string;

		Matcher matcher = chatVarMatchPattern.matcher(string);
		StringBuilder builder = new StringBuilder();

		while (matcher.find()) {
			String varName = matcher.group(1), place = matcher.group(2);

			Variable variable = SpellEngine.services().getVariableManager().getVariable(varName);
			if (variable == null) {
				matcher.appendReplacement(builder, "0");
				continue;
			}

			String value;
			if (place != null) {
				if (variable instanceof GlobalStringVariable || variable instanceof PlayerStringVariable) {
					value = TxtUtil.getStringNumber(variable.getStringValue(player), Integer.parseInt(place));
				} else {
					value = TxtUtil.getStringNumber(variable.getValue(player), Integer.parseInt(place));
				}
			} else {
				value = variable.getStringValue(player);
			}

			matcher.appendReplacement(builder, Matcher.quoteReplacement(value));
		}

		return matcher.appendTail(builder).toString();
	}

	private static final Pattern chatPlayerVarMatchPattern = Pattern.compile("%playervar:([^:]+):(\\w+)(?::(\\d+))?%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doVariableReplacements(Player player, String string) {
		string = doSubjectVariableReplacements(player, string);
		if (string == null || string.isEmpty() || SpellEngine.services().getVariableManager() == null) return string;

		Matcher matcher = chatPlayerVarMatchPattern.matcher(string);
		StringBuilder builder = new StringBuilder();

		while (matcher.find()) {
			String variableOwnerName = matcher.group(1), varName = matcher.group(2), place = matcher.group(3);

			Variable variable = SpellEngine.services().getVariableManager().getVariable(varName);
			if (variable == null) {
				matcher.appendReplacement(builder, "0");
				continue;
			}

			String value;
			if (place != null) {
				if (variable instanceof GlobalStringVariable || variable instanceof PlayerStringVariable) {
					value = TxtUtil.getStringNumber(variable.getStringValue(variableOwnerName), Integer.parseInt(place));
				} else {
					value = TxtUtil.getStringNumber(variable.getValue(variableOwnerName), Integer.parseInt(place));
				}
			} else {
				value = variable.getStringValue(variableOwnerName);
			}

			matcher.appendReplacement(builder, Matcher.quoteReplacement(value));
		}

		return matcher.appendTail(builder).toString();
	}

	private static final Pattern chatTargetedVarMatchPattern = Pattern.compile("%(castervar|targetvar):(\\w+)(?::(\\d+))?%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doTargetedVariableReplacements(Player caster, Player target, String string) {
		if (string == null || string.isEmpty() || SpellEngine.services().getVariableManager() == null) return string;

		Matcher matcher = chatTargetedVarMatchPattern.matcher(string);
		StringBuilder builder = new StringBuilder();
		Player varOwner;

		while (matcher.find()) {
			String varName = matcher.group(2);
			Variable variable = SpellEngine.services().getVariableManager().getVariable(varName);
			if (variable == null) {
				matcher.appendReplacement(builder, "0");
				continue;
			}

			varOwner = matcher.group(1).equalsIgnoreCase("targetvar") ? target : caster;
			if (varOwner == null) continue;

			String value, place = matcher.group(3);
			if (place != null) {
				if (variable instanceof GlobalStringVariable || variable instanceof PlayerStringVariable) {
					value = TxtUtil.getStringNumber(variable.getStringValue(varOwner), Integer.parseInt(place));
				} else {
					value = TxtUtil.getStringNumber(variable.getValue(varOwner), Integer.parseInt(place));
				}
			} else {
				value = variable.getStringValue(varOwner);
			}

			matcher.appendReplacement(builder, Matcher.quoteReplacement(value));
		}

		return matcher.appendTail(builder).toString();
	}

	public static String doArgumentAndVariableSubstitution(String string, Player player, String[] args) {
		return doVariableReplacements(player, doArgumentSubstitution(string, args));
	}

	public static String doReplacements(String message, SpellData data, String... replacements) {
		return doReplacements(message, data.recipient(), data, replacements);
	}

	/**
	 * Formats the string, with the following replacements in order:
	 *
	 * <ul>
	 *    <li>Argument substitution {@link MessageUtil#doArgumentSubstitution} ()}</li>
	 *    <li>Variable replacements {@link MessageUtil#doVariableReplacements(String, LivingEntity, LivingEntity, LivingEntity)} ()}</li>
	 *    <li>PlaceholderAPI replacements {@link MessageUtil#doPlaceholderReplacements} ()}</li>
	 *    <li>Specified replacements {@link MessageUtil#formatMessage} ()}</li>
	 * <ul/>
	 *
	 * @param message      the message to send
	 * @param recipient    the player to send the message to
	 * @param data         the data of associated spell cast
	 * @param replacements the replacements to be made, in pairs
	 */
	public static String doReplacements(String message, LivingEntity recipient, SpellData data, String... replacements) {
		if (message == null || message.isEmpty()) return message;

		data = data.recipient(recipient);

		message = doArgumentSubstitution(message, data.args());
		message = doVariableReplacements(message, recipient, data.caster(), data.target());
		message = doPlaceholderReplacements(message, recipient, data.caster(), data.target());
		message = formatMessage(message, data, replacements);

		return message;
	}

	private static final Pattern ARGUMENT_PATTERN = Pattern.compile("%arg:(\\d+)(?::([^%]+))?%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doArgumentSubstitution(String string, String[] args) {
		if (string == null || string.isEmpty()) return string;

		Matcher matcher = ARGUMENT_PATTERN.matcher(string);
		StringBuilder builder = new StringBuilder();

		while (matcher.find()) {
			int argIndex = Integer.parseInt(matcher.group(1)) - 1;

			String newValue = matcher.group(2);
			if (newValue == null) newValue = "";
			if (args != null && argIndex >= 0 && argIndex < args.length) newValue = args[argIndex];

			matcher.appendReplacement(builder, Matcher.quoteReplacement(newValue));
		}

		return matcher.appendTail(builder).toString();
	}

	private static final Pattern VARIABLE_PATTERN = Pattern.compile("%(var|castervar|targetvar|playervar:([^:]+)):(\\w+)(?::(\\d+))?%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doVariableReplacements(String message, LivingEntity recipient, LivingEntity caster, LivingEntity target) {
		if (message == null || message.isEmpty()) return message;

		String playerRecipient = recipient instanceof Player player ? player.getName() : null;
		String playerCaster = caster instanceof Player player ? player.getName() : null;
		String playerTarget = target instanceof Player player ? player.getName() : null;

		Matcher matcher = VARIABLE_PATTERN.matcher(message);
		StringBuilder builder = new StringBuilder();

		while (matcher.find()) {
			String placeString = matcher.group(4);

			Variable variable = SpellEngine.services().getVariableManager().getVariable(matcher.group(3));
			if (variable == null) continue;

			int place = -1;
			if (placeString != null) {
				try {
					place = Integer.parseInt(placeString);
				} catch (NumberFormatException ignored) {
					continue;
				}
			}

			String player = switch (matcher.group(1).toLowerCase()) {
				case "var" -> playerRecipient;
				case "castervar" -> playerCaster;
				case "targetvar" -> playerTarget;
				default -> matcher.group(2);
			};

			if (player == null && !(variable instanceof GlobalVariable) && !(variable instanceof GlobalStringVariable))
				continue;

			String value;
			if (place != -1) {
				if (variable instanceof GlobalStringVariable || variable instanceof PlayerStringVariable)
					value = TxtUtil.getStringNumber(variable.getStringValue(player), place);
				else value = TxtUtil.getStringNumber(variable.getValue(player), place);
			} else value = variable.getStringValue(player);

			matcher.appendReplacement(builder, Matcher.quoteReplacement(value));
		}

		return matcher.appendTail(builder).toString();
	}

	private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("%(papi|casterpapi|targetpapi|playerpapi:([^:]+)):([^%]+)%", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	public static String doPlaceholderReplacements(String message, LivingEntity recipient, LivingEntity caster, LivingEntity target) {
		if (message == null || message.isEmpty() || !Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI"))
			return message;

		Player playerRecipient = recipient instanceof Player player ? player : null;
		Player playerCaster = caster instanceof Player player ? player : null;
		Player playerTarget = target instanceof Player player ? player : null;

		Matcher matcher = PLACEHOLDER_PATTERN.matcher(message);
		StringBuilder builder = new StringBuilder();

		while (matcher.find()) {
			OfflinePlayer owner = switch (matcher.group(1).toLowerCase()) {
				case "papi" -> playerRecipient;
				case "casterpapi" -> playerCaster;
				case "targetpapi" -> playerTarget;
				// Only players the server knows: an unknown name would be looked up at Mojang, blocking the main thread.
				default -> Bukkit.getOfflinePlayerIfCached(matcher.group(2));
			};

			String placeholder = '%' + matcher.group(3) + '%';
			matcher.appendReplacement(builder, Matcher.quoteReplacement(PlaceholderAPI.setPlaceholders(owner, placeholder)));
		}

		return matcher.appendTail(builder).toString();
	}

	/**
	 * Formats a string by performing the specified replacements.
	 * @param message the string to format
	 * @param replacements the replacements to make, in pairs.
	 * @return the formatted string
	 */
	public static String formatMessage(String message, String... replacements) {
		return formatMessage(message, SpellData.NULL, replacements);
	}

	private static final Pattern TARGET_NAME_PATTERN = Pattern.compile("%[art]");

	/**
	 * Formats a string by performing the specified replacements.
	 *
	 * @param message      the string to format
	 * @param data         the data of an associated spell cast
	 * @param replacements the replacements to make, in pairs.
	 * @return the formatted string
	 */
	public static String formatMessage(String message, SpellData data, String... replacements) {
		if (message == null || message.isEmpty()) return "";

		List<String> replacementList = new ArrayList<>();
		if (replacements != null) replacementList.addAll(Arrays.asList(replacements));

		if (data.hasRecipient()) {
			replacementList.add("%r_uuid");
			replacementList.add(data.recipient().getUniqueId().toString());

			replacementList.add("%r");
			replacementList.add(getTargetName(data.recipient()));
		}

		if (data.hasCaster()) {
			replacementList.add("%a_uuid");
			replacementList.add(data.caster().getUniqueId().toString());

			replacementList.add("%a");
			replacementList.add(getTargetName(data.caster()));
		}

		if (data.hasTarget()) {
			replacementList.add("%t_uuid");
			replacementList.add(data.target().getUniqueId().toString());

			replacementList.add("%t");
			replacementList.add(getTargetName(data.target()));
		}

		for (int i = 0; i < replacementList.size() - 1; i += 2) {
			String pattern = replacementList.get(i), replacement = replacementList.get(i + 1);
			if (pattern == null) continue;

			message = message.replace(pattern, replacement == null ? "" : replacement);
		}

		return message;
	}

	public static boolean requireReplacement(String message) {
		Matcher matcher = ARGUMENT_PATTERN.matcher(message);
		if (matcher.find()) return true;

		matcher = VARIABLE_PATTERN.matcher(message);
		if (matcher.find()) return true;

		matcher = PLACEHOLDER_PATTERN.matcher(message);
		if (matcher.find()) return true;

		matcher = TARGET_NAME_PATTERN.matcher(message);
		return matcher.find();
	}

	public static String getTargetName(Entity target) {
		if (target instanceof Player) return target.getName();

		if (target.customName() != null) return ComponentUtil.getStrictString(target.customName());

		EntityType type = target.getType();
		String name = SpellEngine.services().getSettings().getEntityNames().get(type);
		if (name != null) return name;

		return ComponentUtil.getStrictString(target.name());
	}

}
