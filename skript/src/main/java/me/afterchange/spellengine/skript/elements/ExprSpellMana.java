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
	"The SpellEngine mana of players, the most they can have, or how much they regain at each regeneration. Not set when the mana system is off.",
	"The mana stays between 0 and the maximum. A changed maximum or regeneration is lost at a restart, at a /se reload, and when the mana rank of the player changes."
})
@Example("remove 20 from spell mana of player")
@Example("set spell mana of player to max spell mana of player")
@Since("4.1.0")
public class ExprSpellMana extends SimplePropertyExpression<Player, Integer> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, infoBuilder(ExprSpellMana.class, Integer.class, "[max:max[imum]] spell mana [regen:regen[eration]]", "players", false)
			.supplier(ExprSpellMana::new)
			.build());
	}

	private boolean max;
	private boolean regen;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		max = parseResult.hasTag("max");
		regen = parseResult.hasTag("regen");
		if (max && regen) return false;
		return super.init(expressions, matchedPattern, isDelayed, parseResult);
	}

	@Nullable
	private static ManaHandler mana() {
		return SpellEngine.isLoaded() ? SpellEngine.services().getManaHandler() : null;
	}

	private int amount(ManaHandler mana, Player player) {
		if (regen) return mana.getRegenAmount(player);
		return max ? mana.getMaxMana(player) : mana.getMana(player);
	}

	@Override
	@Nullable
	public Integer convert(Player player) {
		ManaHandler mana = mana();
		if (mana == null) return null;
		return amount(mana, player);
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
			int current = amount(mana, player);
			// The cast keeps a huge number in the bounds of an integer.
			int value = (int) switch (mode) {
				case ADD -> current + change;
				case REMOVE -> current - change;
				default -> change;
			};
			// The regeneration can be negative: the mana then goes down.
			if (regen) {
				mana.setRegenAmount(player, value);
				continue;
			}

			value = Math.max(0, value);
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
		return regen ? "spell mana regen" : max ? "max spell mana" : "spell mana";
	}

}
