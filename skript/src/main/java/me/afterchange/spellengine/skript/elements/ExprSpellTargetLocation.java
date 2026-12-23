package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.Location;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.skript.Skript;
import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.events.SpellTargetLocationEvent;

@Name("Spell Target Location")
@Description("In the spell target location event, the location the spell picked. It can be set.")
@Example("""
	on spell target location of "meteor":
		set spell target location to location 5 above spell target location
	""")
@Since("4.1.0")
public class ExprSpellTargetLocation extends SimpleExpression<Location> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellTargetLocation.class, Location.class)
			.supplier(ExprSpellTargetLocation::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPattern("[the] spell target location")
			.build());
	}

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		if (!getParser().isCurrentEvent(SpellTargetLocationEvent.class)) {
			Skript.error("The 'spell target location' can only be used in the spell target location event.");
			return false;
		}
		return true;
	}

	@Override
	protected Location[] get(Event event) {
		if (!(event instanceof SpellTargetLocationEvent target) || target.getTargetLocation() == null) return new Location[0];
		return new Location[]{target.getTargetLocation().clone()};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		if (getParser().getHasDelayBefore().isTrue()) {
			Skript.error("The " + this + " cannot be changed after the event has passed.");
			return null;
		}
		return mode == ChangeMode.SET ? new Class<?>[]{Location.class} : null;
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		if (event instanceof SpellTargetLocationEvent target && delta != null) target.setTargetLocation(((Location) delta[0]).clone());
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<Location> getReturnType() {
		return Location.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell target location";
	}

}
