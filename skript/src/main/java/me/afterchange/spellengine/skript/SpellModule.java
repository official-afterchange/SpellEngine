package me.afterchange.spellengine.skript;

import org.bukkit.event.Event;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import org.skriptlang.skript.addon.AddonModule;
import org.skriptlang.skript.addon.SkriptAddon;
import org.skriptlang.skript.lang.converter.Converter;
import org.skriptlang.skript.lang.comparator.Relation;
import org.skriptlang.skript.lang.comparator.Comparators;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValue;
import org.skriptlang.skript.bukkit.lang.eventvalue.EventValueRegistry;
import org.skriptlang.skript.lang.properties.Property;
import org.skriptlang.skript.lang.properties.handlers.base.ExpressionPropertyHandler;

import ch.njol.skript.classes.Parser;
import ch.njol.skript.classes.ClassInfo;
import ch.njol.skript.lang.ParseContext;
import ch.njol.skript.registrations.Classes;
import ch.njol.skript.expressions.base.EventValueExpression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.events.SpellEvent;
import me.afterchange.spellengine.events.BuffEndEvent;
import me.afterchange.spellengine.events.BuffStartEvent;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.skript.elements.*;

/**
 * Registers the spell type, the event values and the syntax.
 */
public class SpellModule implements AddonModule {

	@Override
	public String name() {
		return "spells";
	}

	@Override
	public void init(SkriptAddon addon) {
		Classes.registerClass(new ClassInfo<>(Spell.class, "spell")
			.user("spells?")
			.name("Spell")
			.description("A SpellEngine spell. As text, it is its internal name.")
			.examples("on spell cast:", "\tif event-spell is \"fireball\":", "\t\tcancel event")
			.since("4.1.0")
			.defaultExpression(new EventValueExpression<>(Spell.class))
			.parser(new Parser<>() {

				// Written spell "fireball", and found when the script runs: a spell found when the script is
				// loaded would be gone after a reload of SpellEngine.
				@Override
				public boolean canParse(ParseContext context) {
					return false;
				}

				@Override
				public String toString(Spell spell, int flags) {
					return spell.getInternalName();
				}

				@Override
				public String toVariableNameString(Spell spell) {
					return spell.getInternalName();
				}

			})
			.property(Property.NAME,
				"The name of the spell shown to players, as text. Cannot be changed.",
				addon,
				ExpressionPropertyHandler.of(Spell::getName, String.class)
			));

		Comparators.registerComparator(Spell.class, Spell.class, (a, b) -> Relation.get(Spells.isSame(a, b)));
		Comparators.registerComparator(Spell.class, String.class, (spell, name) -> Relation.get(Spells.isNamed(spell, name)));
	}

	@Override
	public void load(SkriptAddon addon) {
		EventValueRegistry values = addon.registry(EventValueRegistry.class);
		value(values, SpellEvent.class, Spell.class, SpellEvent::getSpell);
		value(values, SpellEvent.class, Entity.class, SpellEvent::getCaster);
		value(values, SpellEvent.class, Player.class, event -> event.getCaster() instanceof Player player ? player : null);
		value(values, SpellLearnEvent.class, Spell.class, SpellLearnEvent::getSpell);
		value(values, SpellLearnEvent.class, Player.class, SpellLearnEvent::getLearner);
		value(values, SpellForgetEvent.class, Spell.class, SpellForgetEvent::getSpell);
		value(values, SpellForgetEvent.class, Player.class, SpellForgetEvent::getForgetter);

		value(values, BuffStartEvent.class, Spell.class, BuffStartEvent::getBuffSpell);
		value(values, BuffStartEvent.class, Entity.class, BuffStartEvent::getTarget);
		value(values, BuffStartEvent.class, Player.class, event -> event.getTarget() instanceof Player player ? player : null);
		value(values, BuffEndEvent.class, Spell.class, BuffEndEvent::getBuffSpell);
		value(values, BuffEndEvent.class, Entity.class, BuffEndEvent::getTarget);
		value(values, BuffEndEvent.class, Player.class, event -> event.getTarget() instanceof Player player ? player : null);
		value(values, ManaChangeEvent.class, Player.class, ManaChangeEvent::getPlayer);

		register(addon,
			EvtSpell::register,
			EffCastSpell::register,
			EffTeachSpell::register,
			CondKnowsSpell::register,
			CondHasSpellBuff::register,
			ExprSpell::register,
			ExprKnownSpells::register,
			ExprSelectedSpell::register,
			ExprSpellInfo::register,
			ExprSpellBuffs::register,
			ExprSpellBuffTime::register,
			ExprMagicItem::register,
			ExprSpellEntity::register,
			ExprSpellNumber::register,
			ExprSpellCastTime::register,
			ExprSpellArguments::register,
			ExprSpellTargetLocation::register,
			ExprManaChangeReason::register,
			ExprSpellCooldown::register,
			ExprSpellMana::register,
			ExprSpellVariable::register
		);
	}

	private static <E extends Event, V> void value(EventValueRegistry values, Class<E> event, Class<V> type, Converter<E, V> getter) {
		values.register(EventValue.simple(event, type, getter));
	}

}
