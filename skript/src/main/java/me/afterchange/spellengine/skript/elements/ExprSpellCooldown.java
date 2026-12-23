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
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.skript.Spells;

@Name("Spell Cooldown")
@Description({
	"The time left before entities can cast a spell again: 0 seconds when they can.",
	"With a spell that has charges, setting the cooldown uses a charge, and resetting it gives them all back."
})
@Example("set spell cooldown of \"fireball\" for player to 5 seconds")
@Example("reset spell cooldown of \"fireball\" for all players")
@Since("4.1.0")
public class ExprSpellCooldown extends SimpleExpression<Timespan> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprSpellCooldown.class, Timespan.class)
			.supplier(ExprSpellCooldown::new)
			.priority(SyntaxInfo.COMBINED)
			.addPattern("[the] [remaining] spell cooldown[s] of [the] [spell[s]] %spells/strings% for %livingentities%")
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
		List<Timespan> cooldowns = new ArrayList<>();
		List<Spell> found = Spells.find(spells, event, this::warning);
		for (LivingEntity entity : entities.getArray(event)) {
			for (Spell spell : found) cooldowns.add(new Timespan(TimePeriod.MILLISECOND, millis(spell, entity)));
		}
		return cooldowns.toArray(Timespan[]::new);
	}

	private static long millis(Spell spell, LivingEntity entity) {
		return (long) (spell.getCooldown(entity) * 1000D);
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		return switch (mode) {
			case SET, ADD, REMOVE, RESET, DELETE -> new Class<?>[]{Timespan.class};
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		long change = delta == null ? 0 : ((Timespan) delta[0]).getAs(TimePeriod.MILLISECOND);

		List<Spell> found = Spells.find(spells, event, this::warning);
		for (LivingEntity entity : entities.getArray(event)) {
			for (Spell spell : found) {
				long millis = switch (mode) {
					case ADD -> millis(spell, entity) + change;
					case REMOVE -> millis(spell, entity) - change;
					default -> change;
				};
				// 0 or less ends it. Not a cast: the cooldowns shared with other spells do not start.
				spell.setCooldown(entity, millis / 1000F, false);
			}
		}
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
		return "spell cooldown of " + spells.toString(event, debug) + " for " + entities.toString(event, debug);
	}

}
