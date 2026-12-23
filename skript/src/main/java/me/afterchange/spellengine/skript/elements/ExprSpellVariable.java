package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.variables.variabletypes.PlayerVariable;
import me.afterchange.spellengine.variables.variabletypes.GlobalStringVariable;
import me.afterchange.spellengine.variables.variabletypes.PlayerStringVariable;

@Name("Spell Variable")
@Description({
	"A variable of SpellEngine: a number, or a text for the string types. Give the player, except for a global variable.",
	"The variable must exist in the configuration of SpellEngine, or be a meta variable. Some meta variables cannot be changed."
})
@Example("add 1 to spell variable \"kills\" of player")
@Example("if spell variable \"event_running\" is 1:")
@Since("4.1.0")
public class ExprSpellVariable extends SimpleExpression<Object> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellVariable.class, Object.class)
			.supplier(ExprSpellVariable::new)
			.priority(SyntaxInfo.COMBINED)
			.addPattern("[the] spell variable %string% [(of|for) %-player%]")
			.build());
	}

	private Expression<String> name;
	@Nullable
	private Expression<Player> player;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		name = (Expression<String>) expressions[0];
		player = (Expression<Player>) expressions[1];
		return true;
	}

	/**
	 * A variable, and the player whose value is used: null for a global one.
	 */
	private record Target(VariableManager manager, Variable variable, @Nullable Player player) {

		private String playerName() {
			return player == null ? "" : player.getName();
		}

		private boolean isText() {
			return variable instanceof PlayerStringVariable || variable instanceof GlobalStringVariable;
		}

		private Object value() {
			return isText() ? variable.getStringValue(playerName()) : variable.getValue(playerName());
		}

	}

	@Nullable
	private Target target(Event event) {
		String name = this.name.getSingle(event);
		Player player = this.player == null ? null : this.player.getSingle(event);
		// The player given is not set: not the same as none given.
		if (name == null || (this.player != null && player == null)) return null;

		VariableManager manager = SpellEngine.isLoaded() ? SpellEngine.services().getVariableManager() : null;
		if (manager == null) {
			warning("SpellEngine is not loaded yet, or is reloading: its variables cannot be used.");
			return null;
		}

		Variable variable = manager.getVariable(name);
		if (variable == null) {
			warning("There is no SpellEngine variable named '" + name + "'.");
			return null;
		}
		if (player == null && variable instanceof PlayerVariable) {
			warning("The SpellEngine variable '" + name + "' has a value for each player: write 'spell variable \"" + name + "\" of player'.");
			return null;
		}
		return new Target(manager, variable, player);
	}

	@Override
	protected Object[] get(Event event) {
		Target target = target(event);
		return target == null ? new Object[0] : new Object[]{target.value()};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		return switch (mode) {
			case SET -> new Class<?>[]{Number.class, String.class};
			case ADD, REMOVE -> new Class<?>[]{Number.class};
			case RESET, DELETE -> new Class<?>[0];
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		Target target = target(event);
		if (target == null) return;

		VariableManager manager = target.manager();
		Variable variable = target.variable();
		if (mode == ChangeMode.RESET || mode == ChangeMode.DELETE) {
			manager.reset(variable, target.player());
			return;
		}
		if (delta == null) return;

		if (target.isText()) {
			if (mode == ChangeMode.SET) manager.set(variable, target.playerName(), String.valueOf(delta[0]));
			else warning("The SpellEngine variable '" + name.getSingle(event) + "' is a text: a number cannot be added to it or removed from it.");
			return;
		}
		if (!(delta[0] instanceof Number number)) {
			warning("The SpellEngine variable '" + name.getSingle(event) + "' is a number: it cannot be set to '" + delta[0] + "'.");
			return;
		}

		double change = number.doubleValue();
		manager.set(variable, target.playerName(), switch (mode) {
			case ADD -> variable.getValue(target.playerName()) + change;
			case REMOVE -> variable.getValue(target.playerName()) - change;
			default -> change;
		});
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<Object> getReturnType() {
		return Object.class;
	}

	@Override
	public Class<?>[] possibleReturnTypes() {
		return new Class<?>[]{Number.class, String.class};
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell variable " + name.toString(event, debug) + (player == null ? "" : " of " + player.toString(event, debug));
	}

}
