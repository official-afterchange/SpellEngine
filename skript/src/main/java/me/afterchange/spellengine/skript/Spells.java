package me.afterchange.spellengine.skript;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import ch.njol.skript.lang.Expression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.events.SpellEvent;
import me.afterchange.spellengine.events.BuffEndEvent;
import me.afterchange.spellengine.events.BuffStartEvent;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;

/**
 * Finds the spells the scripts name.
 */
public final class Spells {

	public static final String NOT_LOADED = "SpellEngine is not loaded yet, or is reloading: its spells, items and variables cannot be used.";

	private Spells() {}

	/**
	 * @param object a spell, or the internal or in-game name of one
	 * @return the spell of the current load, or null. A script may keep a spell in a variable over a
	 * <code>/se reload</code>, which makes every spell again: the old one must not be used.
	 */
	@Nullable
	public static Spell find(@Nullable Object object) {
		if (!SpellEngine.isLoaded()) return null;
		return switch (object) {
			case Spell spell -> SpellEngine.services().getSpellRegistry().getByInternalName(spell.getInternalName());
			case String name -> SpellEngine.services().getSpellRegistry().getByName(name);
			case null, default -> null;
		};
	}

	/**
	 * @param warning told about each name that is not a spell
	 * @return the spells the expression gives, without the unknown ones
	 */
	public static List<Spell> find(Expression<?> expression, Event event, Consumer<String> warning) {
		Object[] objects = expression.getArray(event);
		List<Spell> spells = new ArrayList<>(objects.length);
		if (!SpellEngine.isLoaded()) {
			warning.accept(NOT_LOADED);
			return spells;
		}

		for (Object object : objects) {
			Spell spell = find(object);
			if (spell != null) spells.add(spell);
			else warning.accept("There is no spell named '" + (object instanceof Spell old ? old.getInternalName() : object) + "'.");
		}
		return spells;
	}

	/**
	 * @return whether the name is the internal name or the in-game name of the spell, in any case
	 */
	public static boolean isNamed(Spell spell, String name) {
		return spell.getInternalName().equalsIgnoreCase(name) || name.equalsIgnoreCase(spell.getName());
	}

	/**
	 * @return whether both are the same spell, even from two loads of SpellEngine
	 */
	public static boolean isSame(Spell first, Spell second) {
		return first.getInternalName().equalsIgnoreCase(second.getInternalName());
	}

	/**
	 * @return the spell of a SpellEngine event, or null
	 */
	@Nullable
	public static Spell of(Event event) {
		return switch (event) {
			case SpellEvent spellEvent -> spellEvent.getSpell();
			case SpellLearnEvent learnEvent -> learnEvent.getSpell();
			// Null when a player forgets every spell at once.
			case SpellForgetEvent forgetEvent -> forgetEvent.getSpell();
			case BuffStartEvent startEvent -> startEvent.getBuffSpell();
			case BuffEndEvent endEvent -> endEvent.getBuffSpell();
			default -> null;
		};
	}

	@Nullable
	public static Spellbook spellbook(Player player) {
		return SpellEngine.isLoaded() && player.isOnline() ? SpellEngine.services().getSpellbook(player) : null;
	}

}
