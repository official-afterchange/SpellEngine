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
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;

@Name("Spell Power / Damage / Mana")
@Description({
	"Numbers of the events, which can be changed:",
	"the power of the spell and its mana cost, in the spell cast event (the power also in the spell target events),",
	"the damage it is about to deal, in the spell damage event, before the armor and the other protections of the target,",
	"and the new mana, in the spell mana change event. The old mana cannot be changed."
})
@Example("""
	on spell cast:
		if player is sneaking:
			set spell power to 1.5
			add 10 to spell mana cost
	""")
@Example("""
	on spell damage of "fireball":
		add 2 to spell damage
	""")
@Events({"Spell Cast", "Spell Target", "Spell Target Location", "Spell Damage", "Spell Mana Change"})
@Since("4.1.0")
public class ExprSpellNumber extends SimpleExpression<Number> {

	private enum Type {

		POWER("spell power", "spell cast and spell target events", SpellCastEvent.class, SpellTargetEvent.class, SpellTargetLocationEvent.class),
		MANA_COST("spell mana cost", "spell cast event", SpellCastEvent.class),
		DAMAGE("spell damage", "spell damage event", SpellApplyDamageEvent.class),
		OLD_MANA("old spell mana", "spell mana change event", ManaChangeEvent.class),
		NEW_MANA("new spell mana", "spell mana change event", ManaChangeEvent.class);

		private final String name;
		private final String where;
		private final Class<? extends Event>[] events;

		@SafeVarargs
		Type(String name, String where, Class<? extends Event>... events) {
			this.name = name;
			this.where = where;
			this.events = events;
		}

	}

	public static void register(SyntaxRegistry registry) {
		var builder = SyntaxInfo.Expression.builder(ExprSpellNumber.class, Number.class)
			.supplier(ExprSpellNumber::new)
			.priority(SyntaxInfo.SIMPLE);
		for (Type type : Type.values()) builder.addPattern("[the] " + type.name);
		registry.register(SyntaxRegistry.EXPRESSION, builder.build());
	}

	private Type type;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		type = Type.values()[matchedPattern];
		if (getParser().isCurrentEvent(type.events)) return true;
		Skript.error("The '" + type.name + "' can only be used in the " + type.where + ".");
		return false;
	}

	@Override
	protected Number[] get(Event event) {
		Number number = switch (event) {
			case SpellCastEvent cast -> type == Type.POWER ? cast.getPower() : (Number) cast.getReagents().getMana();
			case SpellTargetEvent target -> target.getPower();
			case SpellTargetLocationEvent target -> target.getPower();
			case SpellApplyDamageEvent damage -> damage.getFinalDamage();
			case ManaChangeEvent change -> type == Type.OLD_MANA ? change.getOldAmount() : change.getNewAmount();
			default -> null;
		};
		return number == null ? new Number[0] : new Number[]{number};
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		if (type == Type.OLD_MANA) return null;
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
			case SpellCastEvent cast when type == Type.MANA_COST -> {
				cast.getReagents().setMana((int) value);
				// So that the caster is checked again: they may not have that much mana.
				cast.setReagentsChanged(true);
			}
			case SpellCastEvent cast -> cast.setPower((float) value);
			case SpellTargetEvent target -> target.setPower((float) value);
			case SpellTargetLocationEvent target -> target.setPower((float) value);
			// The event only takes modifiers: the flat one makes up the difference.
			case SpellApplyDamageEvent damage -> damage.applyFlatDamageModifier(value - current.doubleValue());
			case ManaChangeEvent mana -> mana.setNewAmount((int) value);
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
		return type.name;
	}

}
