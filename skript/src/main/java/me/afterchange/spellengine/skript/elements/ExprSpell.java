package me.afterchange.spellengine.skript.elements;

import java.util.Set;
import java.util.LinkedHashSet;

import org.bukkit.event.Event;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.util.Priority;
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
import ch.njol.skript.expressions.base.PropertyExpression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellRegistry;
import me.afterchange.spellengine.skript.Spells;

@Name("Spell")
@Description("The spells with these names (internal or in-game, in any case), all the spells of the server, or the ones with any of these tags.")
@Example("set {_spell} to spell \"fireball\"")
@Example("loop all loaded spells:")
@Example("teach spells tagged \"fire\" to player")
@Since("4.1.0")
public class ExprSpell extends SimpleExpression<Spell> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpell.class, Spell.class)
			.supplier(ExprSpell::new)
			// Read after the others, such as "spell description of %spells%", which also is "spell" and a text. With the
			// same priority, Skript picks one at random at each start.
			.priority(Priority.after(PropertyExpression.DEFAULT_PRIORITY))
			.addPatterns("[the] spell[s] [named] %strings%", "all [[of] the] loaded spells", "[the] [loaded] spells tagged [with] %strings%")
			.build());
	}

	@Nullable
	private Expression<String> names;
	@Nullable
	private Expression<String> tags;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		if (matchedPattern == 0) names = (Expression<String>) expressions[0];
		if (matchedPattern == 2) tags = (Expression<String>) expressions[0];
		return true;
	}

	@Override
	protected Spell[] get(Event event) {
		if (names != null) return Spells.find(names, event, this::warning).toArray(Spell[]::new);
		if (!SpellEngine.isLoaded()) return new Spell[0];

		SpellRegistry registry = SpellEngine.services().getSpellRegistry();
		if (tags == null) return registry.getSpells().toArray(Spell[]::new);

		Set<Spell> tagged = new LinkedHashSet<>();
		for (String tag : tags.getArray(event)) tagged.addAll(registry.getSpellsByTag().get(tag));
		return tagged.toArray(Spell[]::new);
	}

	@Override
	public boolean isSingle() {
		return names != null && names.isSingle();
	}

	@Override
	public Class<Spell> getReturnType() {
		return Spell.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (tags != null) return "spells tagged " + tags.toString(event, debug);
		return names == null ? "all loaded spells" : "spell " + names.toString(event, debug);
	}

}
