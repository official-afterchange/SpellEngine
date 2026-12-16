package me.afterchange.spellengine.util.text;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;

public class ComponentUtil {

	private ComponentUtil() {
	}

	private static final Pattern WEIRD_HEX_PATTERN = Pattern.compile("[&§]x(([&§][0-9a-f]){6})", Pattern.CASE_INSENSITIVE);
	private static final Pattern COLOR_PATTERN = Pattern.compile("[&§]([0-9a-fk-or])", Pattern.CASE_INSENSITIVE);
	private static final Pattern HEX_PATTERN = Pattern.compile("[&§](#[0-9a-f]{6})", Pattern.CASE_INSENSITIVE);
	private static final Pattern ALTERNATE_CODE_PATTERN = Pattern.compile("&([0-9a-fk-orx])", Pattern.CASE_INSENSITIVE);

	private static final char SECTION_CHAR = LegacyComponentSerializer.SECTION_CHAR;

	// Legacy formatting codes mapped to MiniMessage tags
	private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
		Map.entry('0', "black"), Map.entry('1', "dark_blue"), Map.entry('2', "dark_green"), Map.entry('3', "dark_aqua"),
		Map.entry('4', "dark_red"), Map.entry('5', "dark_purple"), Map.entry('6', "gold"), Map.entry('7', "gray"),
		Map.entry('8', "dark_gray"), Map.entry('9', "blue"), Map.entry('a', "green"), Map.entry('b', "aqua"),
		Map.entry('c', "red"), Map.entry('d', "light_purple"), Map.entry('e', "yellow"), Map.entry('f', "white"),
		Map.entry('k', "obfuscated"), Map.entry('l', "bold"), Map.entry('m', "strikethrough"), Map.entry('n', "underlined"),
		Map.entry('o', "italic"), Map.entry('r', "reset")
	);

	private static final MiniMessage STRICT_SERIALIZER = MiniMessage.builder().strict(true).build();

	public static String flattenLineBreaks(String raw) {
		return raw.replaceAll("\n", "\\\\n");
	}

	public static Component getLegacyFromString(String input) {
		if (input.isEmpty()) return Component.text("");
		Component component = LegacyComponentSerializer.builder()
				.hexColors()
				.useUnusualXRepeatedCharacterHexFormat()
				.character(SECTION_CHAR)
				.build()
				.deserialize(colorize(input));
		return component.decoration(TextDecoration.ITALIC, component.hasDecoration(TextDecoration.ITALIC));
	}

	public static String getMiniMessageFromLegacy(String input) {
		StringBuilder builder = new StringBuilder();

		Matcher matcher = WEIRD_HEX_PATTERN.matcher(input);
		while (matcher.find()) {
			matcher.appendReplacement(builder, "<#" + matcher.group(1).replaceAll("[§&]", "") + ">");
		}
		matcher.appendTail(builder);

		matcher = HEX_PATTERN.matcher(builder.toString());
		builder.setLength(0);
		while (matcher.find()) {
			matcher.appendReplacement(builder, "<" + matcher.group(1) + ">");
		}
		matcher.appendTail(builder);

		matcher = COLOR_PATTERN.matcher(builder.toString());
		builder.setLength(0);
		while (matcher.find()) {
			String tag = LEGACY_TAGS.get(Character.toLowerCase(matcher.group(1).charAt(0)));
			if (tag == null) continue;

			matcher.appendReplacement(builder, "<" + tag + ">");
		}
		matcher.appendTail(builder);

		return builder.toString();
	}

	public static String getLegacyFromComponent(Component component) {
		if (component == null) return "";
		return LegacyComponentSerializer.legacySection().serialize(component);
	}

	public static String getLegacyFromMiniMessage(String input) {
		if (input.isEmpty()) return "";
		return getLegacyFromComponent(getMiniMessage(input));
	}

	public static String getPlainString(String string) {
		if (string == null) return null;

		return PlainTextComponentSerializer.plainText().serialize(getMiniMessage(string));
	}

	public static String getPlainString(Component component) {
		if (component == null) return "";
		return PlainTextComponentSerializer.plainText().serialize(component);
	}

	public static Component getPlainComponent(Component input) {
		if (input == null) return Component.empty();
		return Component.text(PlainTextComponentSerializer.plainText().serialize(input));
	}

	public static Component getPlainComponentFromString(String input) {
		if (input.isEmpty()) return Component.empty();
		Component component = MiniMessage.miniMessage().deserialize(getMiniMessageFromLegacy(input));

		// Convert mini message component to a plain string and deserialize string to plain component.
		return PlainTextComponentSerializer.plainText().deserialize(PlainTextComponentSerializer.plainText().serialize(component));
	}

	public static Component getSmoothComponent(Component component) {
		return Component.empty().style(Style.style()
				.decoration(TextDecoration.BOLD, false)
				.decoration(TextDecoration.ITALIC, false)
				.decoration(TextDecoration.STRIKETHROUGH, false)
				.decoration(TextDecoration.OBFUSCATED, false)
				.decoration(TextDecoration.UNDERLINED, false)
				.build()).append(component).compact();
	}

	public static Component getMessageText(String input) {
		if (input == null) return null;

		return MiniMessage.miniMessage().deserialize(SpellEngine.services().getSettings().getTextFormat(), Placeholder.parsed("text", getMiniMessageFromLegacy(input)));
	}

	public static Component getMessageText(ComponentLike input) {
		if (input == null) return null;

		return MiniMessage.miniMessage().deserialize(SpellEngine.services().getSettings().getTextFormat(), Placeholder.component("text", input));
	}

	public static Component getMiniMessage(String input) {
		if (input == null) return null;
		if (input.isEmpty()) return Component.empty();

		return MiniMessage.miniMessage().deserialize(getMiniMessageFromLegacy(input));
	}

	public static Component getMiniMessage(String input, SpellData data, String... replacements) {
		return getMiniMessage(MessageUtil.doReplacements(input, data.caster(), data, replacements));
	}

	public static Component getMiniMessage(String input, LivingEntity recipient, SpellData data) {
		return getMiniMessage(MessageUtil.doReplacements(input, recipient, data));
	}

	public static Component getItemMiniMessage(String input) {
		if (input == null) return null;
		return getMiniMessage(input).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
	}

	public static Component getItemMiniMessage(String input, SpellData data, String... replacements) {
		return getItemMiniMessage(MessageUtil.doReplacements(input, data.caster(), data, replacements));
	}

	public static Component getItemMiniMessage(String input, LivingEntity recipient, SpellData data) {
		return getItemMiniMessage(MessageUtil.doReplacements(input, recipient, data));
	}

	public static Component getMiniMessageWithVars(Player player, String input) {
		if (input.isEmpty()) return Component.text("");
		return getMiniMessage(MessageUtil.doReplacements(input, player, SpellData.NULL));
	}

	public static Component getMiniMessageWithArgsAndVars(Player player, String input, String[] args) {
		if (input.isEmpty()) return Component.text("");
		return getMiniMessage(MessageUtil.doReplacements(input, player, SpellData.NULL.args(args)));
	}

	public static String getStringFromComponent(Component component) {
		return component == null ? "" : MiniMessage.miniMessage().serialize(component);
	}

	public static String getStrictString(Component component) {
		return component == null ? "" : STRICT_SERIALIZER.serialize(component);
	}

	public static String getStrictString(String string) {
		if (string == null) return null;

		return STRICT_SERIALIZER.serialize(getMiniMessage(string));
	}

	public static NamedTextColor getLegacyColor(@Nullable String color, @NotNull NamedTextColor def) {
		return switch (color) {
			case "0" -> NamedTextColor.BLACK;
			case "1" -> NamedTextColor.DARK_BLUE;
			case "2" -> NamedTextColor.DARK_GREEN;
			case "3" -> NamedTextColor.DARK_AQUA;
			case "4" -> NamedTextColor.DARK_RED;
			case "5" -> NamedTextColor.DARK_PURPLE;
			case "6" -> NamedTextColor.GOLD;
			case "7" -> NamedTextColor.GRAY;
			case "8" -> NamedTextColor.DARK_GRAY;
			case "9" -> NamedTextColor.BLUE;
			case "a" -> NamedTextColor.GREEN;
			case "b" -> NamedTextColor.AQUA;
			case "c" -> NamedTextColor.RED;
			case "d" -> NamedTextColor.LIGHT_PURPLE;
			case "e" -> NamedTextColor.YELLOW;
			case "f" -> NamedTextColor.WHITE;
			case null, default -> def;
		};
	}

	/**
	 * Replaces '&' formatting codes (e.g. "&a", "&l") with section sign codes.
	 */
	public static String translateAlternateColorCodes(String string) {
		return ALTERNATE_CODE_PATTERN.matcher(string).replaceAll(match -> SECTION_CHAR + match.group(1).toLowerCase());
	}

	public static String colorize(String string) {
		if (string.isEmpty()) return "";

		Matcher matcher = ColorUtil.HEX_PATTERN.matcher(translateAlternateColorCodes(string));
		StringBuilder builder = new StringBuilder();
		while (matcher.find()) {
			String code = matcher.group(1);

			StringBuilder magic = new StringBuilder();
			magic.append(SECTION_CHAR).append('x');
			for (int i = 1; i < code.length(); i++) magic.append(SECTION_CHAR).append(code.charAt(i));

			matcher.appendReplacement(builder, magic.toString());
		}

		return matcher.appendTail(builder).toString();
	}

}
