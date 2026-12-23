package me.afterchange.spellengine.skript.elements;

import java.util.List;

import org.bukkit.event.Event;
import org.bukkit.Location;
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
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.skript.Spells;

@Name("Cast Spell")
@Description({
	"Makes entities cast spells, as if they did it themselves: the cooldown, the reagents, the cast time and the permissions apply.",
	"Without a target, a targeted spell picks its target where the entity looks. With one, the range, the line of sight and the target "
		+ "options of the spell are not checked, and there is no cast time.",
	"Without a caster, the spell is cast at once at the target: no cooldown, no reagents, and no spell cast or spell target event."
})
@Example("make player cast spell \"fireball\"")
@Example("make event-entity cast \"heal\" with power 2")
@Example("make last spawned zombie cast \"fireball\" at player")
@Example("cast spell \"explosion\" at player's location")
@Since("4.1.0")
public class EffCastSpell extends Effect {

	public static void register(SyntaxRegistry registry) {
		String options = " [with [a] [spell] power [of] %-number%] [with [the] [spell] argument[s] %-strings%]";
		registry.register(SyntaxRegistry.EFFECT, SyntaxInfo.builder(EffCastSpell.class)
			.supplier(EffCastSpell::new)
			.addPatterns(
				"make %livingentities% cast [the] [spell[s]] %spells/strings% [(at|on) %-livingentity/location%]" + options,
				"cast [the] [spell[s]] %spells/strings% (at|on) %livingentity/location%" + options
			)
			.build());
	}

	@Nullable
	private Expression<LivingEntity> casters;
	private Expression<?> spells;
	@Nullable
	private Expression<?> target;
	@Nullable
	private Expression<Number> power;
	@Nullable
	private Expression<String> arguments;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		int i = 0;
		if (matchedPattern == 0) casters = (Expression<LivingEntity>) expressions[i++];
		spells = expressions[i++];
		target = expressions[i++];
		power = (Expression<Number>) expressions[i++];
		arguments = (Expression<String>) expressions[i];
		return true;
	}

	@Override
	protected void execute(Event event) {
		// Something given but not set: do nothing, rather than cast in another way than the script says.
		Object target = this.target == null ? null : this.target.getSingle(event);
		if (this.target != null && target == null) return;
		Number power = this.power == null ? Float.valueOf(1) : this.power.getSingle(event);
		if (power == null) return;
		String[] arguments = this.arguments == null ? null : this.arguments.getArray(event);

		List<Spell> found = Spells.find(spells, event, this::warning);
		LivingEntity[] casters = this.casters == null ? new LivingEntity[]{null} : this.casters.getArray(event);
		for (LivingEntity caster : casters) {
			for (Spell spell : found) {
				SpellData data = new SpellData(caster, power.floatValue(), arguments);
				if (target == null) spell.hardCast(data);
				else castAt(spell, data, target);
			}
		}
	}

	private void castAt(Spell spell, SpellData data, Object target) {
		if (target instanceof LivingEntity entity && spell instanceof TargetedEntitySpell targeted) {
			data = data.target(entity);
			if (data.caster() == null) {
				targeted.castAtEntity(data);
				return;
			}

			SpellCastEvent castEvent = start(spell, data);
			if (castEvent == null) return;
			SpellTargetEvent targetEvent = new SpellTargetEvent(spell, castEvent.getSpellData());
			if (targetEvent.callEvent()) spell.postCast(castEvent, targeted.castAtEntity(targetEvent.getSpellData()));
			else spell.postCast(castEvent, PostCastAction.ALREADY_HANDLED);
			return;
		}

		if (spell instanceof TargetedLocationSpell targeted) {
			data = data.location(target instanceof LivingEntity entity ? entity.getLocation() : ((Location) target).clone());
			if (data.caster() == null) {
				targeted.castAtLocation(data);
				return;
			}

			SpellCastEvent castEvent = start(spell, data);
			if (castEvent == null) return;
			SpellTargetLocationEvent targetEvent = new SpellTargetLocationEvent(spell, castEvent.getSpellData());
			if (targetEvent.callEvent()) spell.postCast(castEvent, targeted.castAtLocation(targetEvent.getSpellData()));
			else spell.postCast(castEvent, PostCastAction.ALREADY_HANDLED);
			return;
		}

		warning("The spell '" + spell.getInternalName() + "' cannot be cast at " + (target instanceof LivingEntity ? "an entity" : "a location") + ".");
	}

	/**
	 * @return the event of the cast, or null if the caster cannot cast the spell, which they are told
	 */
	@Nullable
	private static SpellCastEvent start(Spell spell, SpellData data) {
		SpellCastEvent event = spell.preCast(data);
		if (event.getSpellCastState() == SpellCastState.NORMAL) return event;
		spell.postCast(event, PostCastAction.HANDLE_NORMALLY);
		return null;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		SyntaxStringBuilder builder = new SyntaxStringBuilder(event, debug);
		if (casters != null) builder.append("make", casters);
		builder.append("cast", spells);
		if (target != null) builder.append("at", target);
		if (power != null) builder.append("with power", power);
		if (arguments != null) builder.append("with arguments", arguments);
		return builder.toString();
	}

}
