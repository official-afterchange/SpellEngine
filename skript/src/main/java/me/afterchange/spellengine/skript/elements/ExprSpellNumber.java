package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.skript.Skript;
import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Events;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;

@Name("Spell Power / Damage")
@Description({
	"The power of the spell, in the spell cast and target events, or the damage it is about to deal, in the spell damage event.",
	"The damage is the one before the armor and the other protections of the target."
})
@Example("""
	on spell cast:
		if player is sneaking:
			set spell power to 1.5
	""")
@Example("""
	on spell damage of "fireball":
		add 2 to spell damage
	""")
@Events({"Spell Cast", "Spell Target", "Spell Damage"})
@Since("4.1.0")
public class ExprSpellNumber extends SimpleExpression<Number> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellNumber.class, Number.class)
			.supplier(ExprSpellNumber::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPatterns("[the] spell power", "[the] spell damage")
			.build());
	}

	private boolean damage;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		damage = matchedPattern == 1;
		if (damage && !getParser().isCurrentEvent(SpellApplyDamageEvent.class)) {
			Skript.error("The 'spell damage' can only be used in the spell damage event.");
			return false;
		}
		if (!damage && !getParser().isCurrentEvent(SpellCastEvent.class, SpellTargetEvent.class)) {
			Skript.error("The 'spell power' can only be used in the spell cast and spell target events.");
			return false;
		}
		return true;
	}

	@Override
	protected Number[] get(Event event) {
		return switch (event) {
			case SpellApplyDamageEvent damageEvent when damage -> new Number[]{damageEvent.getFinalDamage()};
			case SpellCastEvent castEvent when !damage -> new Number[]{castEvent.getPower()};
			case SpellTargetEvent targetEvent when !damage -> new Number[]{targetEvent.getPower()};
			default -> new Number[0];
		};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		if (getParser().getHasDelayBefore().isTrue()) {
			Skript.error("The " + this + " cannot be changed after the event has passed.");
			return null;
		}
		return switch (mode) {
			case SET, ADD, REMOVE -> new Class<?>[]{Number.class};
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		Number current = getSingle(event);
		if (current == null || delta == null) return;

		double change = ((Number) delta[0]).doubleValue();
		double value = Math.max(0, switch (mode) {
			case ADD -> current.doubleValue() + change;
			case REMOVE -> current.doubleValue() - change;
			default -> change;
		});

		switch (event) {
			// The event only takes modifiers: the flat one makes up the difference.
			case SpellApplyDamageEvent damageEvent -> damageEvent.applyFlatDamageModifier(value - current.doubleValue());
			case SpellCastEvent castEvent -> castEvent.setPower((float) value);
			case SpellTargetEvent targetEvent -> targetEvent.setPower((float) value);
			default -> {}
		}
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<Number> getReturnType() {
		return Number.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return damage ? "spell damage" : "spell power";
	}

}
