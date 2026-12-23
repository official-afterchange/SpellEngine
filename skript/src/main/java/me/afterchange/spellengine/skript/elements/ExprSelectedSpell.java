package me.afterchange.spellengine.skript.elements;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.expressions.base.SimplePropertyExpression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.skript.Spells;

@Name("Selected Spell")
@Description("The spell selected on the item in the main hand of players. Not set when the item casts nothing.")
@Example("send \"Selected: %name of selected spell of player%\" to player")
@Since("4.1.0")
public class ExprSelectedSpell extends SimplePropertyExpression<Player, Spell> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, infoBuilder(ExprSelectedSpell.class, Spell.class, "selected spell[s]", "players", false)
			.supplier(ExprSelectedSpell::new)
			.build());
	}

	@Override
	@Nullable
	public Spell convert(Player player) {
		Spellbook spellbook = Spells.spellbook(player);
		return spellbook == null ? null : spellbook.getActiveSpell(player.getInventory().getItemInMainHand());
	}

	@Override
	public Class<Spell> getReturnType() {
		return Spell.class;
	}

	@Override
	protected String getPropertyName() {
		return "selected spell";
	}

}
