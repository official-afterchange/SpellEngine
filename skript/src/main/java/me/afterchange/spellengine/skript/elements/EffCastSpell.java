package me.afterchange.spellengine.skript.elements;

import java.util.List;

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
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SyntaxStringBuilder;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.skript.Spells;

@Name("Cast Spell")
@Description({
	"Makes entities cast spells, as if they did it themselves: the cooldown, the reagents, the cast time and the permissions apply.",
	"A targeted spell picks its target where the entity looks."
})
@Example("make player cast spell \"fireball\"")
@Example("make event-entity cast \"heal\" with power 2")
@Since("4.1.0")
public class EffCastSpell extends Effect {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EFFECT, SyntaxInfo.builder(EffCastSpell.class)
			.supplier(EffCastSpell::new)
			.addPattern("make %livingentities% cast [the] [spell[s]] %spells/strings% [with [a] [spell] power [of] %-number%]")
			.build());
	}

	private Expression<LivingEntity> casters;
	private Expression<?> spells;
	@Nullable
	private Expression<Number> power;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		casters = (Expression<LivingEntity>) expressions[0];
		spells = expressions[1];
		power = (Expression<Number>) expressions[2];
		return true;
	}

	@Override
	protected void execute(Event event) {
		float value = 1;
		if (power != null) {
			Number number = power.getSingle(event);
			if (number == null) return;
			value = number.floatValue();
		}

		List<Spell> found = Spells.find(spells, event, this::warning);
		for (LivingEntity caster : casters.getArray(event)) {
			for (Spell spell : found) spell.hardCast(new SpellData(caster, value));
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		SyntaxStringBuilder builder = new SyntaxStringBuilder(event, debug).append("make", casters, "cast", spells);
		if (power != null) builder.append("with power", power);
		return builder.toString();
	}

}
