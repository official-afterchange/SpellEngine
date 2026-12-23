package me.afterchange.spellengine.skript.elements;

import java.util.List;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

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
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.events.SpellLearnEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.events.SpellLearnEvent.LearnSource;
import me.afterchange.spellengine.skript.Spells;

@Name("Teach / Forget Spell")
@Description({
	"Teaches spells to players, or makes them forget spells. It is saved in their spellbook.",
	"A player who cannot learn a spell (its prerequisites, a spell that precludes it, or the learn permission) does not learn it."
})
@Example("teach spell \"fireball\" to player")
@Example("make player forget \"fireball\" and \"heal\"")
@Since("4.1.0")
public class EffTeachSpell extends Effect {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EFFECT, SyntaxInfo.builder(EffTeachSpell.class)
			.supplier(EffTeachSpell::new)
			.addPatterns(
				"teach [the] [spell[s]] %spells/strings% to %players%",
				"make %players% forget [the] [spell[s]] %spells/strings%"
			)
			.build());
	}

	private Expression<?> spells;
	private Expression<Player> players;
	private boolean forget;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		forget = matchedPattern == 1;
		spells = expressions[forget ? 1 : 0];
		players = (Expression<Player>) expressions[forget ? 0 : 1];
		return true;
	}

	@Override
	protected void execute(Event event) {
		List<Spell> found = Spells.find(spells, event, this::warning);
		for (Player player : players.getArray(event)) {
			Spellbook spellbook = Spells.spellbook(player);
			if (spellbook == null) continue;

			boolean changed = false;
			for (Spell spell : found) changed |= forget ? forget(player, spellbook, spell) : teach(player, spellbook, spell);
			if (changed) spellbook.save();
		}
	}

	private static boolean teach(Player player, Spellbook spellbook, Spell spell) {
		if (spellbook.hasSpell(spell) || !spellbook.canLearn(spell)) return false;
		if (!new SpellLearnEvent(spell, player, LearnSource.OTHER, null).callEvent()) return false;
		spellbook.addSpell(spell);
		return true;
	}

	private static boolean forget(Player player, Spellbook spellbook, Spell spell) {
		if (!spellbook.hasSpell(spell)) return false;
		if (!new SpellForgetEvent(spell, player).callEvent()) return false;
		spellbook.removeSpell(spell);
		return true;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (forget) return "make " + players.toString(event, debug) + " forget " + spells.toString(event, debug);
		return "teach " + spells.toString(event, debug) + " to " + players.toString(event, debug);
	}

}
