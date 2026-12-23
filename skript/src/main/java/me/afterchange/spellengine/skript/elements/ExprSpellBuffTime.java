package me.afterchange.spellengine.skript.elements;

import java.util.List;
import java.util.ArrayList;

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
import ch.njol.skript.util.Timespan;
import ch.njol.skript.util.Timespan.TimePeriod;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.skript.Spells;

@Name("Spell Buff Time")
@Description("The time left before spell buffs end on entities. Not set when the entity does not have the buff, 0 seconds when it has no time limit.")
@Example("send \"Shield: %spell buff time of \"shield\" on player%\" to player")
@Since("4.1.0")
public class ExprSpellBuffTime extends SimpleExpression<Timespan> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellBuffTime.class, Timespan.class)
			.supplier(ExprSpellBuffTime::new)
			.priority(SyntaxInfo.COMBINED)
			.addPattern("[the] [remaining] spell buff time[s] of [the] [spell[s]] %spells/strings% (on|for) %livingentities%")
			.build());
	}

	private Expression<?> spells;
	private Expression<LivingEntity> entities;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		spells = expressions[0];
		entities = (Expression<LivingEntity>) expressions[1];
		return true;
	}

	@Override
	protected Timespan[] get(Event event) {
		List<Timespan> times = new ArrayList<>();
		List<Spell> found = Spells.find(spells, event, this::warning);
		for (LivingEntity entity : entities.getArray(event)) {
			for (Spell spell : found) {
				if (!(spell instanceof BuffSpell buff) || !buff.isActiveAndNotExpired(entity)) continue;
				times.add(new Timespan(TimePeriod.MILLISECOND, (long) Math.max(0, buff.getDuration(entity) * 1000D)));
			}
		}
		return times.toArray(Timespan[]::new);
	}

	@Override
	public boolean isSingle() {
		return spells.isSingle() && entities.isSingle();
	}

	@Override
	public Class<Timespan> getReturnType() {
		return Timespan.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell buff time of " + spells.toString(event, debug) + " on " + entities.toString(event, debug);
	}

}
