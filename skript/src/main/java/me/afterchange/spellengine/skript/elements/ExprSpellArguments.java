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

import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;

@Name("Spell Arguments")
@Description("In the spell cast and spell target events, the arguments the spell was cast with, for example by /cast.")
@Example("""
	on spell cast of "home":
		send "Going to %first element of spell arguments%" to player
	""")
@Since("4.1.0")
public class ExprSpellArguments extends SimpleExpression<String> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellArguments.class, String.class)
			.supplier(ExprSpellArguments::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPattern("[the] spell arguments")
			.build());
	}

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		if (!getParser().isCurrentEvent(SpellCastEvent.class, SpellCastedEvent.class, SpellTargetEvent.class, SpellTargetLocationEvent.class)) {
			Skript.error("The 'spell arguments' can only be used in the spell cast and spell target events.");
			return false;
		}
		return true;
	}

	@Override
	protected String[] get(Event event) {
		String[] arguments = switch (event) {
			case SpellCastEvent cast -> cast.getSpellArgs();
			case SpellCastedEvent casted -> casted.getSpellArgs();
			case SpellTargetEvent target -> target.getSpellArgs();
			case SpellTargetLocationEvent target -> target.getSpellArgs();
			default -> null;
		};
		return arguments == null ? new String[0] : arguments.clone();
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<String> getReturnType() {
		return String.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell arguments";
	}

}
