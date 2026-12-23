package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.entity.LivingEntity;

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
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.events.SpellEvent;
import me.afterchange.spellengine.events.BuffEndEvent;
import me.afterchange.spellengine.events.BuffStartEvent;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;

@Name("Spell Caster / Target")
@Description("The entity casting the spell, in the spell cast, target, damage and buff events, or its target, in the spell target and damage events.")
@Example("""
	on spell damage:
		send "%spell caster% hit you with %event-spell%!" to spell target
	""")
@Events({"Spell Cast", "Spell Cast Complete", "Spell Target", "Spell Target Location", "Spell Damage", "Spell Buff Start", "Spell Buff End"})
@Since("4.1.0")
public class ExprSpellEntity extends SimpleExpression<LivingEntity> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellEntity.class, LivingEntity.class)
			.supplier(ExprSpellEntity::new)
			.priority(SyntaxInfo.SIMPLE)
			.addPatterns("[the] spell caster", "[the] spell target")
			.build());
	}

	private boolean target;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		target = matchedPattern == 1;
		if (target && !getParser().isCurrentEvent(SpellTargetEvent.class, SpellApplyDamageEvent.class)) {
			Skript.error("The 'spell target' can only be used in the spell target and spell damage events.");
			return false;
		}
		if (!target && !getParser().isCurrentEvent(SpellCastEvent.class, SpellCastedEvent.class, SpellTargetEvent.class,
			SpellTargetLocationEvent.class, SpellApplyDamageEvent.class, BuffStartEvent.class, BuffEndEvent.class)) {
			Skript.error("The 'spell caster' can only be used in the spell cast, spell target, spell damage and spell buff events.");
			return false;
		}
		return true;
	}

	@Override
	protected LivingEntity @Nullable [] get(Event event) {
		LivingEntity entity = switch (event) {
			case SpellTargetEvent targetEvent when target -> targetEvent.getTarget();
			case SpellApplyDamageEvent damageEvent when target -> damageEvent.getTarget();
			case SpellEvent spellEvent when !target -> spellEvent.getCaster();
			case BuffStartEvent buffEvent when !target -> buffEvent.getCaster();
			case BuffEndEvent buffEvent when !target -> buffEvent.getCaster();
			default -> null;
		};
		// A spell can be cast by no one, from a location.
		return entity == null ? new LivingEntity[0] : new LivingEntity[]{entity};
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<LivingEntity> getReturnType() {
		return LivingEntity.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return target ? "the spell target" : "the spell caster";
	}

}
