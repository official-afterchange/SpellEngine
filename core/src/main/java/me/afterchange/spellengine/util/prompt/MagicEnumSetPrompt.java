package me.afterchange.spellengine.util.prompt;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;

import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.FixedSetPrompt;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.ConversationContext;

@SuppressWarnings("removal")
public class MagicEnumSetPrompt extends FixedSetPrompt {

	private static Map<String, List<String>> enumToNames = null;
	private static boolean initialized = false;
	
	private String promptText;
	
	private MagicPromptResponder responder;
	
	public MagicEnumSetPrompt(List<String> options) {
		super();
		super.fixedSet = new ArrayList<>(options);
	}
	
	public MagicEnumSetPrompt(String... options) {
		super(options);
	}
	
	private static void initializeEnumToNameMap() {
		if (initialized) return;
		if (enumToNames == null) enumToNames = new ConcurrentHashMap<>();
		initialized = true;
	}
	
	public static void unload() {
		if (!initialized) return;
		enumToNames.clear();
		initialized = false;
	}
	
	@Override
	@NotNull
	public String getPromptText(@NotNull ConversationContext context) {
		return promptText;
	}

	@Override
	protected Prompt acceptValidatedInput(@NotNull ConversationContext context, @NotNull String input) {
		return responder.acceptValidatedInput(context, input);
	}
	
	public static MagicEnumSetPrompt fromConfigSection(ConfigurationSection section) {
		// Get the options
		String enumClassName = section.getString("enum-class");
		Class<? extends Enum<?>> enumClass;
		try {
			Class<?> clazz = Class.forName(enumClassName);
			if (!clazz.isEnum()) throw new ClassCastException(clazz.getName() + " is not an enum!");
			@SuppressWarnings("unchecked") // Checked by isEnum() above.
			Class<? extends Enum<?>> checked = (Class<? extends Enum<?>>) clazz;
			enumClass = checked;
		} catch (ClassNotFoundException e) {
			SpellEngine.error("Error trying to produce MagicEnumSetPrompt", e);
			return null;
		}
		
		List<String> parsedValues = getEnumValues(enumClass);
		
		MagicEnumSetPrompt ret = new MagicEnumSetPrompt(parsedValues);
		ret.responder = new MagicPromptResponder(section);
		ret.promptText = Util.colorize(section.getString("prompt-text", ""));
		return ret;
	}
	
	private static List<String> getEnumValues(Class<? extends Enum<?>> clazz) {
		initializeEnumToNameMap();
		
		if (!enumToNames.containsKey(clazz.getName())) {
			Enum<?>[] values = clazz.getEnumConstants();
			if (values == null || values.length == 0) {
				enumToNames.put(clazz.getName(), new ArrayList<>());
			} else {
				List<String> parsedValues = new ArrayList<>();
				for (Enum<?> e: values) {
					parsedValues.add(e.name());
				}
				enumToNames.put(clazz.getName(), parsedValues);
			}
		}
		
		return new ArrayList<>(enumToNames.get(clazz.getName()));
	}
	
}
