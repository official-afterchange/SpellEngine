package me.afterchange.spellengine.skript.elements;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.event.Event;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.skript.Spells;

@Name("Spell Description / Tags")
@Description("The description of spells (their description option), or their tags. Not set when they have none.")
@Example("send spell description of \"fireball\" to player")
@Example("if spell tags of event-spell contains \"fire\":")
@Since("4.1.0")
public class ExprSpellInfo extends SimpleExpression<String> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellInfo.class, String.class)
			.supplier(ExprSpellInfo::new)
			.priority(SyntaxInfo.COMBINED)
			.addPatterns("[the] spell description[s] of %spells/strings%", "[the] spell tags of %spells/strings%")
			.build());
	}

	private Expression<?> spells;
	private boolean tags;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		spells = expressions[0];
		tags = matchedPattern == 1;
		return true;
	}

	@Override
	protected String[] get(Event event) {
		List<String> texts = new ArrayList<>();
		for (Spell spell : Spells.find(spells, event, this::warning)) {
			if (tags) texts.addAll(spell.getTags());
			else if (spell.getDescription() != null && !spell.getDescription().isEmpty()) texts.add(spell.getDescription());
		}
		return texts.toArray(String[]::new);
	}

	@Override
	public boolean isSingle() {
		return !tags && spells.isSingle();
	}

	@Override
	public Class<String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (tags ? "spell tags of " : "spell description of ") + spells.toString(event, debug);
	}

}
