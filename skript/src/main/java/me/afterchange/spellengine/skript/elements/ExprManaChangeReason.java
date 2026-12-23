package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.skript.Skript;
import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.events.ManaChangeEvent;

@Name("Spell Mana Change Reason")
@Description("In the spell mana change event, why the mana changes: \"regen\", \"spell cost\", \"potion\" or \"other\".")
@Example("""
	on spell mana change:
		if spell mana change reason is "spell cost":
			send action bar "%new spell mana% mana left" to player
	""")
@Since("4.1.0")
public class ExprManaChangeReason extends SimpleExpression<String> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprManaChangeReason.class, String.class)
			.supplier(ExprManaChangeReason::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPattern("[the] spell mana change reason")
			.build());
	}

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		if (!getParser().isCurrentEvent(ManaChangeEvent.class)) {
			Skript.error("The 'spell mana change reason' can only be used in the spell mana change event.");
			return false;
		}
		return true;
	}

	@Override
	protected String[] get(Event event) {
		if (!(event instanceof ManaChangeEvent change)) return new String[0];
		return new String[]{change.getReason().name().toLowerCase().replace('_', ' ')};
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell mana change reason";
	}

}
