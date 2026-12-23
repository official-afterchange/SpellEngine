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
import me.afterchange.spellengine.events.BuffEndEvent;
import me.afterchange.spellengine.events.BuffStartEvent;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.events.SpellEngineLoadedEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.events.SpellSelectionChangeEvent;
import me.afterchange.spellengine.skript.Spells;
import me.afterchange.spellengine.spells.targeted.PotionEffectSpell;

/**
 * The events. Those about a spell have the same optional filter: <code>on spell cast of "fireball" or "heal":</code>.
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
		event(registry, "Spell Target Location", SpellTargetLocationEvent.class, "spell target[ing] location",
			"Called when a spell picks a location as a target. The spell target location can be changed. If cancelled, the spell does nothing there.",
			"""
				on spell target location of "blink":
					if spell target location is within {arena::1} and {arena::2}:
						cancel event
				""");
		event(registry, "Spell Buff Start", BuffStartEvent.class, "spell buff start[ing]",
			"Called when an entity gets a spell buff. Cannot be cancelled. The event-entity is the one with the buff.",
			"""
				on spell buff start of "shield":
					send "You are protected." to player
				""");
		event(registry, "Spell Buff End", BuffEndEvent.class, "spell buff end[ing]",
			"Called when an entity loses a spell buff, whatever the reason. Cannot be cancelled.",
			"""
				on spell buff end of "shield":
					send "You are no longer protected." to player
				""");
		event(registry, "Spell Select", SpellSelectionChangeEvent.class, "spell select[ion|ing]",
			"Called when a player is about to select another spell on their cast item. Can be cancelled. There is no event-spell when they select none.",
			"""
				on spell select:
					send action bar name of event-spell to player
				""");
		register(registry, "Spell Mana Change", ManaChangeEvent.class, "spell mana change",
			"Called when the mana of a player is about to change, also when it regenerates. The new spell mana can be changed.",
			"""
				on spell mana change:
					if spell mana change reason is "regen":
						if player is sneaking:
							add 5 to new spell mana
				""");
		register(registry, "SpellEngine Load", SpellEngineLoadedEvent.class, "spell[ ]engine load[ed]",
			"Called when SpellEngine has loaded its spells: just after the server starts, and at each /se reload.",
			"""
				on spellengine load:
					send "%size of all loaded spells% spells are ready." to console
				""");
	}

	private static void event(SyntaxRegistry registry, String name, Class<? extends Event> event, String pattern, String description, String example) {
		register(registry, name, event, pattern + " [of %-strings%]", description, example);
	}

	private static void register(SyntaxRegistry registry, String name, Class<? extends Event> event, String pattern, String description, String example) {
		registry.register(BukkitSyntaxInfos.Event.KEY, BukkitSyntaxInfos.Event.builder(EvtSpell.class, name)
			.supplier(EvtSpell::new)
			.addEvent(event)
			.addPattern(pattern)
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
		// The events about no spell take no names.
		names = args.length == 0 ? null : (Literal<String>) args[0];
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
