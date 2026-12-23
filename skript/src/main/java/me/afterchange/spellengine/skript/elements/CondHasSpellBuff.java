package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.skript.Spells;

@Name("Has Spell Buff")
@Description("Checks whether buff spells are active on entities.")
@Example("if player has spell buff \"shield\":")
@Example("if victim doesn't have the spell buff \"shield\":")
@Since("4.1.0")
public class CondHasSpellBuff extends Condition {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.CONDITION, SyntaxInfo.builder(CondHasSpellBuff.class)
			.supplier(CondHasSpellBuff::new)
			.addPatterns(
				"%livingentities% (has|have) [the] spell buff[s] %spells/strings%",
				"%livingentities% (do not|don't|does not|doesn't) have [the] spell buff[s] %spells/strings%"
			)
			.build());
	}

	private Expression<LivingEntity> entities;
	private Expression<?> spells;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		entities = (Expression<LivingEntity>) expressions[0];
		spells = expressions[1];
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return entities.check(event, entity -> spells.check(event,
			object -> Spells.find(object) instanceof BuffSpell buff && buff.isActiveAndNotExpired(entity), isNegated()));
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return entities.toString(event, debug) + (isNegated() ? " don't have" : " have") + " spell buff " + spells.toString(event, debug);
	}

}
