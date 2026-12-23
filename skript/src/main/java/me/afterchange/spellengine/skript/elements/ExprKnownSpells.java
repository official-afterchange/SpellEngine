package me.afterchange.spellengine.skript.elements;

import java.util.Set;
import java.util.LinkedHashSet;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.skript.expressions.base.PropertyExpression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.skript.Spells;

@Name("Known Spells")
@Description("The spells in the spellbook of players. Helper spells are left out. Use the teach and forget effects to change them.")
@Example("send \"You know %size of known spells of player% spells\" to player")
@Since("4.1.0")
public class ExprKnownSpells extends PropertyExpression<Player, Spell> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, infoBuilder(ExprKnownSpells.class, Spell.class, "known spells", "players", false)
			.supplier(ExprKnownSpells::new)
			.build());
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		setExpr((Expression<? extends Player>) expressions[0]);
		return true;
	}

	@Override
	protected Spell[] get(Event event, Player[] players) {
		Set<Spell> known = new LinkedHashSet<>();
		for (Player player : players) {
			Spellbook spellbook = Spells.spellbook(player);
			if (spellbook == null) continue;
			for (Spell spell : spellbook.getSpells()) {
				if (!spell.isHelperSpell()) known.add(spell);
			}
		}
		return known.toArray(Spell[]::new);
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<Spell> getReturnType() {
		return Spell.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "known spells of " + getExpr().toString(event, debug);
	}

}
