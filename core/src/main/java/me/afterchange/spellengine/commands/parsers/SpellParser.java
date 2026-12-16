package me.afterchange.spellengine.commands.parsers;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Predicate;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.standard.StringParser;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.commands.exceptions.GenericCommandException;
import me.afterchange.spellengine.util.text.ComponentUtil;

public class SpellParser<C> implements ArgumentParser<C, Spell>, BlockingSuggestionProvider.Strings<C> {

	public static <C> ParserDescriptor<C, Spell> spellParser() {
		return ParserDescriptor.of(new SpellParser<>(), Spell.class);
	}

	private final StringParser<C> stringParser = new StringParser<>(StringParser.StringMode.QUOTED);

	@Override
	public @NotNull ArgumentParseResult<@NotNull Spell> parse(@NotNull CommandContext<@NotNull C> context, @NotNull CommandInput input) {
		ArgumentParseResult<String> result = stringParser.parse(context, input);

		return result.parsedValue()
			.map(SpellEngine.services().getSpellRegistry()::getByName)
			.map(ArgumentParseResult::success)
			.orElseGet(() -> ArgumentParseResult.failure(new GenericCommandException(SpellEngine.services().getSettings().getUnknownSpellMessage())));
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<C> commandContext, @NotNull CommandInput input) {
		return suggest();
	}

	public static <C> @NotNull List<@NotNull String> suggest() {
		return SpellEngine.services().getSpellRegistry().getSpells().stream()
			.filter(Spell::canCastByCommand)
			.map(spell -> ComponentUtil.getPlainString(ComponentUtil.getMiniMessage(spell.getName())))
			.map(SpellParser::escapeIfRequired)
			.toList();
	}

	public static <C> @NotNull List<@NotNull String> suggest(@NotNull Predicate<Spell> predicate) {
		return SpellEngine.services().getSpellRegistry().getSpells().stream()
			.filter(Spell::canCastByCommand)
			.filter(predicate)
			.map(spell -> ComponentUtil.getPlainString(ComponentUtil.getMiniMessage(spell.getName())))
			.map(SpellParser::escapeIfRequired)
			.toList();
	}

	public static String escapeIfRequired(@NotNull String string) {
		for (char c : string.toCharArray())
			if (shouldQuote(c))
				return '"' + string.replace("\"", "\\\"") + '"';

		return string;
	}

	private static boolean shouldQuote(char c) {
		return switch (c) {
			case ' ', '"', '\'', '[', ']', '{', '}' -> true;
			default -> false;
		};
	}

}
