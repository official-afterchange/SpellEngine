package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxRegistry;
import org.skriptlang.skript.bukkit.registration.BukkitSyntaxInfos;

import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.SkriptEvent;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.skript.Spells;
import me.afterchange.spellengine.spells.targeted.PotionEffectSpell;

/**
 * The spell events, all with the same optional filter: <code>on spell cast of "fireball" or "heal":</code>.
 */
public class EvtSpell extends SkriptEvent {

	public static void register(SyntaxRegistry registry) {
		event(registry, "Spell Cast", SpellCastEvent.class, "spell cast[ing]",
			"Called when an entity is about to cast a spell. Not called when it cannot: cooldown, missing reagents, no-magic zone... "
				+ "Can be cancelled, then nothing is used up.",
			"""
				on spell cast of "fireball":
					if player's world is "spawn":
						cancel event
						send "Not here!" to player
				""");
		event(registry, "Spell Cast Complete", SpellCastedEvent.class, "spell cast[ing] (complet(e[d]|ion)|finish[ed])",
			"Called after a spell was cast, at the end of its cast time. Cannot be cancelled.",
			"""
				on spell cast complete:
					add 1 to {casts::%uuid of player%}
				""");
		event(registry, "Spell Target", SpellTargetEvent.class, "spell target[ing]",
			"Called when a spell picks an entity as a target. If cancelled, the spell does not affect it.",
			"""
				on spell target:
					if spell target is a villager:
						cancel event
				""");
		event(registry, "Spell Damage", SpellApplyDamageEvent.class, "spell damag(e|ing)",
			"Called when a spell is about to damage an entity. The spell damage can be changed. Cannot be cancelled: set the spell damage to 0.",
			"""
				on spell damage:
					if spell target is a zombie:
						set spell damage to spell damage * 2
				""");
		event(registry, "Spell Learn", SpellLearnEvent.class, "spell learn[ing]",
			"Called when a player is about to learn a spell. Can be cancelled.",
			"""
				on spell learn:
					send "You learned %name of event-spell%!" to player
				""");
		event(registry, "Spell Forget", SpellForgetEvent.class, "spell forget[ting]",
			"Called when a player is about to forget a spell. Can be cancelled. There is no event-spell when they forget all of them at once.",
			"""
				on spell forget of "fireball":
					cancel event
				""");
	}

	private static void event(SyntaxRegistry registry, String name, Class<? extends Event> event, String pattern, String description, String example) {
		registry.register(BukkitSyntaxInfos.Event.KEY, BukkitSyntaxInfos.Event.builder(EvtSpell.class, name)
			.supplier(EvtSpell::new)
			.addEvent(event)
			.addPattern(pattern + " [of %-strings%]")
			.addDescription(description)
			.addExample(example)
			.addSince("4.1.0")
			.build());
	}

	@Nullable
	private Literal<String> names;
	private String event;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Literal<?>[] args, int matchedPattern, ParseResult parseResult) {
		names = (Literal<String>) args[0];
		event = parseResult.expr;
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (!happens(event)) return false;
		if (names == null) return true;

		Spell spell = Spells.of(event);
		if (spell == null) return false;
		for (String name : names.getAll(event)) {
			if (Spells.isNamed(spell, name)) return true;
		}
		return false;
	}

	/**
	 * SpellEngine also calls its events for casts that fail, and for things that are not what their name says.
	 */
	private static boolean happens(Event event) {
		return switch (event) {
			// "on cancelled spell cast" listens to the cancelled ones, whose state is CANCELLED.
			case SpellCastEvent cast -> cast.isCancelled() || cast.getSpellCastState() == SpellCastState.NORMAL;
			// ALREADY_HANDLED: the spell did nothing (no target...), and used nothing up.
			case SpellCastedEvent casted -> casted.getSpellCastState() == SpellCastState.NORMAL
				&& casted.getPostCastAction() != PostCastAction.ALREADY_HANDLED;
			// Its "damage" is the level of a poison or wither effect, and changing it does nothing.
			case SpellApplyDamageEvent damage -> !(damage.getSpell() instanceof PotionEffectSpell);
			default -> true;
		};
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return this.event;
	}

}
