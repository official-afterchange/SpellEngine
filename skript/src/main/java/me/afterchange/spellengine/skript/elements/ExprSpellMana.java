package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.skript.expressions.base.SimplePropertyExpression;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.mana.ManaChangeReason;

@Name("Spell Mana")
@Description({
	"The SpellEngine mana of players, or the most they can have. Not set when the mana system is off.",
	"The mana stays between 0 and the maximum. A changed maximum is not saved: it is back to the one of the mana rank when the player joins again."
})
@Example("remove 20 from spell mana of player")
@Example("set spell mana of player to max spell mana of player")
@Since("4.1.0")
public class ExprSpellMana extends SimplePropertyExpression<Player, Integer> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, infoBuilder(ExprSpellMana.class, Integer.class, "[max:max[imum]] spell mana", "players", false)
			.supplier(ExprSpellMana::new)
			.build());
	}

	private boolean max;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		max = parseResult.hasTag("max");
		return super.init(expressions, matchedPattern, isDelayed, parseResult);
	}

	@Nullable
	private static ManaHandler mana() {
		return SpellEngine.isLoaded() ? SpellEngine.services().getManaHandler() : null;
	}

	@Override
	@Nullable
	public Integer convert(Player player) {
		ManaHandler mana = mana();
		if (mana == null) return null;
		return max ? mana.getMaxMana(player) : mana.getMana(player);
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		return switch (mode) {
			case SET, ADD, REMOVE -> new Class<?>[]{Number.class};
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		if (delta == null) return;
		ManaHandler mana = mana();
		if (mana == null) {
			warning("The mana system of SpellEngine is off: the mana cannot be changed.");
			return;
		}

		double change = ((Number) delta[0]).doubleValue();
		for (Player player : getExpr().getArray(event)) {
			int current = max ? mana.getMaxMana(player) : mana.getMana(player);
			// The cast keeps a huge number in the bounds of an integer.
			int value = (int) Math.max(0, switch (mode) {
				case ADD -> current + change;
				case REMOVE -> current - change;
				default -> change;
			});

			if (max) {
				mana.setMaxMana(player, value);
				mana.showMana(player);
			} else mana.setMana(player, value, ManaChangeReason.OTHER);
		}
	}

	@Override
	public Class<Integer> getReturnType() {
		return Integer.class;
	}

	@Override
	protected String getPropertyName() {
		return max ? "max spell mana" : "spell mana";
	}

}
