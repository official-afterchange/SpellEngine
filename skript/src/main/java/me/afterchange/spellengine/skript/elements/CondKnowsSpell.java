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
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.skript.Spells;

@Name("Knows Spell")
@Description("Checks whether players know spells: learned, or granted by a permission. An unknown spell name is a spell nobody knows.")
@Example("if player knows spell \"fireball\":")
@Example("if player doesn't know \"heal\":")
@Since("4.1.0")
public class CondKnowsSpell extends Condition {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.CONDITION, SyntaxInfo.builder(CondKnowsSpell.class)
			.supplier(CondKnowsSpell::new)
			.addPatterns(
				"%players% know[s] [the] [spell[s]] %spells/strings%",
				"%players% (do not|don't|does not|doesn't) know [the] [spell[s]] %spells/strings%"
			)
			.build());
	}

	private Expression<Player> players;
	private Expression<?> spells;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		players = (Expression<Player>) expressions[0];
		spells = expressions[1];
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return players.check(event, player -> {
			Spellbook spellbook = Spells.spellbook(player);
			return spells.check(event, object -> {
				Spell spell = Spells.find(object);
				return spellbook != null && spell != null && spellbook.hasSpell(spell);
			}, isNegated());
		});
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return players.toString(event, debug) + (isNegated() ? " don't know " : " know ") + spells.toString(event, debug);
	}

}
