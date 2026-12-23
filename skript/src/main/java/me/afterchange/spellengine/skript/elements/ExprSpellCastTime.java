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
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.util.Timespan;
import ch.njol.skript.util.Timespan.TimePeriod;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.events.SpellCastEvent;

@Name("Spell Cast Time / Cooldown")
@Description("In the spell cast event, how long the spell takes to be cast, or the cooldown it will start. 0 seconds for none.")
@Example("""
	on spell cast of "fireball":
		if player has permission "vip":
			set spell cast cooldown to 5 seconds
			set spell cast time to 0 seconds
	""")
@Since("4.1.0")
public class ExprSpellCastTime extends SimpleExpression<Timespan> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellCastTime.class, Timespan.class)
			.supplier(ExprSpellCastTime::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPatterns("[the] spell cast time", "[the] spell cast cooldown")
			.build());
	}

	private boolean cooldown;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		cooldown = matchedPattern == 1;
		if (!getParser().isCurrentEvent(SpellCastEvent.class)) {
			Skript.error("The '" + this + "' can only be used in the spell cast event.");
			return false;
		}
		return true;
	}

	@Override
	protected Timespan[] get(Event event) {
		if (!(event instanceof SpellCastEvent cast)) return new Timespan[0];
		return new Timespan[]{cooldown
			? new Timespan(TimePeriod.MILLISECOND, (long) Math.max(0, cast.getCooldown() * 1000D))
			: new Timespan(TimePeriod.TICK, Math.max(0, cast.getCastTime()))};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		if (getParser().getHasDelayBefore().isTrue()) {
			Skript.error("The " + this + " cannot be changed after the event has passed.");
			return null;
		}
		return switch (mode) {
			case SET, ADD, REMOVE -> new Class<?>[]{Timespan.class};
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		if (!(event instanceof SpellCastEvent cast) || delta == null) return;

		long change = ((Timespan) delta[0]).getAs(TimePeriod.MILLISECOND);
		long current = getSingle(event).getAs(TimePeriod.MILLISECOND);
		long millis = Math.max(0, switch (mode) {
			case ADD -> current + change;
			case REMOVE -> current - change;
			default -> change;
		});

		if (cooldown) cast.setCooldown(millis / 1000F);
		else cast.setCastTime((int) Math.min(Integer.MAX_VALUE, millis / 50));
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<Timespan> getReturnType() {
		return Timespan.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return cooldown ? "spell cast cooldown" : "spell cast time";
	}

}
