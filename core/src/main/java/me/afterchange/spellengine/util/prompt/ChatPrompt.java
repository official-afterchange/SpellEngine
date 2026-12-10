package me.afterchange.spellengine.util.prompt;

import java.util.Set;
import java.util.HashSet;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.jetbrains.annotations.Nullable;

import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.SpellEngine;

/**
 * A question asked in chat: the player's next chat message is the answer, stored in a variable once it is valid.
 *
 * @param prefix         text put before the question and the echoed answer
 * @param text           the question
 * @param variable       the variable the answer is stored in, or {@code null}
 * @param validator      whether an answer is valid: an invalid answer asks the question again
 * @param localEcho      whether the player sees their answer in chat
 * @param timeoutTicks   ticks without an answer before the prompt ends, or {@code 0} for no timeout
 * @param escapeSequence an answer that ends the prompt without storing anything, or {@code null}
 */
public record ChatPrompt(String prefix, String text, @Nullable String variable, Predicate<String> validator,
						 boolean localEcho, int timeoutTicks, @Nullable String escapeSequence) {

	/**
	 * Reads a prompt from a {@code conversation} section.
	 *
	 * @param section   the {@code conversation} section
	 * @param spellName the spell the section belongs to, for error messages
	 * @return the prompt, or {@code null} if the section is missing or invalid (an error is logged)
	 */
	@Nullable
	public static ChatPrompt fromConfig(@Nullable ConfigurationSection section, String spellName) {
		if (section == null) {
			SpellEngine.error("ConversationSpell '" + spellName + "' has no 'conversation' section.");
			return null;
		}

		ConfigurationSection promptSection = section.getConfigurationSection("first-prompt");
		if (promptSection == null) {
			SpellEngine.error("ConversationSpell '" + spellName + "' has no 'conversation.first-prompt' section.");
			return null;
		}

		Predicate<String> validator = readValidator(promptSection, spellName);
		if (validator == null) return null;

		String escapeSequence = section.getString("escape-sequence", null);
		if (escapeSequence != null && escapeSequence.isEmpty()) escapeSequence = null;

		return new ChatPrompt(
			section.getString("prefix", ""),
			promptSection.getString("prompt-text", ""),
			promptSection.getString("variable-name", null),
			validator,
			section.getBoolean("local-echo", true),
			Math.max(section.getInt("timeout-seconds", 30), 0) * 20,
			escapeSequence
		);
	}

	@Nullable
	private static Predicate<String> readValidator(ConfigurationSection section, String spellName) {
		String type = section.getString("prompt-type", "");
		String error = "ConversationSpell '" + spellName + "': ";

		switch (type.toLowerCase()) {
			case "regex" -> {
				String regex = section.getString("regexp", "");
				if (regex.isEmpty()) {
					SpellEngine.error(error + "the regex prompt has no 'regexp'.");
					return null;
				}

				try {
					Pattern pattern = Pattern.compile(regex);
					return input -> pattern.matcher(input).matches();
				} catch (PatternSyntaxException e) {
					SpellEngine.error(error + "invalid 'regexp' '" + regex + "': " + e.getDescription());
					return null;
				}
			}
			case "fixed-set" -> {
				Set<String> options = new HashSet<>(section.getStringList("options"));
				if (options.isEmpty()) {
					SpellEngine.error(error + "the fixed-set prompt has no 'options'.");
					return null;
				}
				return options::contains;
			}
			case "enum" -> {
				String className = section.getString("enum-class", "");
				Class<?> enumClass;
				try {
					enumClass = Class.forName(className);
				} catch (ClassNotFoundException e) {
					SpellEngine.error(error + "'enum-class' '" + className + "' was not found.");
					return null;
				}

				Object[] constants = enumClass.getEnumConstants();
				if (constants == null) {
					SpellEngine.error(error + "'enum-class' '" + className + "' is not an enum.");
					return null;
				}

				Set<String> names = new HashSet<>();
				for (Object constant : constants) names.add(((Enum<?>) constant).name());
				return names::contains;
			}
			default -> {
				SpellEngine.error(error + "invalid 'prompt-type' '" + type + "': use regex, fixed-set or enum.");
				return null;
			}
		}
	}

}
