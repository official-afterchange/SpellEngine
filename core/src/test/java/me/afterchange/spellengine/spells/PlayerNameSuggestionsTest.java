package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.incendo.cloud.CommandManager;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;
import org.incendo.cloud.internal.CommandRegistrationHandler;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Forget, scroll and teach suggest spells after a player name only when the command would find that player:
 * a name several online players start with suggests player names instead.
 */
class PlayerNameSuggestionsTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-food:
			    spell-class: ".instant.FoodSpell"
			test-forget:
			    spell-class: ".command.ForgetSpell"
			test-scroll:
			    spell-class: ".command.ScrollSpell"
			test-teach:
			    spell-class: ".command.TeachSpell"
			""");

		PlayerMock bob = server.addPlayer("Bob");
		server.addPlayer("Bobby");
		SpellEngine.services().getSpellbook(bob).addSpell(spell("test-food", Spell.class));
	}

	@Test
	void forgetSuggestsSpellsOnlyForASingleMatch() {
		assertSuggestions("test-forget");
	}

	@Test
	void scrollSuggestsSpellsOnlyForASingleMatch() {
		assertSuggestions("test-scroll");
	}

	@Test
	void teachSuggestsSpellsOnlyForASingleMatch() {
		assertSuggestions("test-teach");
	}

	private void assertSuggestions(String spellName) {
		List<String> ambiguous = suggest(spellName, "Bo t");
		assertTrue(ambiguous.contains("Bob") && ambiguous.contains("Bobby"), "Bo matches Bob and Bobby: " + ambiguous);
		assertFalse(suggestsFood(ambiguous), "Bo matches Bob and Bobby: " + ambiguous);

		assertTrue(suggestsFood(suggest(spellName, "Bob t")));
	}

	private static boolean suggestsFood(List<String> suggestions) {
		return suggestions.stream().anyMatch(s -> s.endsWith("test-food"));
	}

	@SuppressWarnings("unchecked")
	private List<String> suggest(String spellName, String input) {
		BlockingSuggestionProvider.Strings<CommandSourceStack> provider = (BlockingSuggestionProvider.Strings<CommandSourceStack>) spell(spellName, Spell.class);
		CommandContext<CommandSourceStack> context = new CommandContext<>(new ConsoleSource(server.getConsoleSender()), new TestCommandManager());

		return StreamSupport.stream(provider.stringSuggestions(context, CommandInput.of(input)).spliterator(), false).toList();
	}

	private static class TestCommandManager extends CommandManager<CommandSourceStack> {

		TestCommandManager() {
			super(ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler());
		}

		@Override
		public boolean hasPermission(CommandSourceStack sender, String permission) {
			return true;
		}

	}

	private record ConsoleSource(CommandSender getSender) implements CommandSourceStack {

		@Override
		public Location getLocation() {
			return null;
		}

		@Override
		public Entity getExecutor() {
			return null;
		}

		@Override
		public Player getPlayerOrThrow() {
			throw new UnsupportedOperationException();
		}

		@Override
		public Entity getEntityOrThrow() {
			throw new UnsupportedOperationException();
		}

		@Override
		public CommandSourceStack withLocation(Location location) {
			return this;
		}

		@Override
		public CommandSourceStack withExecutor(Entity executor) {
			return this;
		}

	}

}
