package me.afterchange.spellengine.skript.elements;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxInfo;
import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.lang.SkriptParser.ParseResult;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.skript.Spells;

@Name("Magic Item")
@Description("The magic items of the SpellEngine configuration with these names. The case of the name matters.")
@Example("give magic item \"wand\" to player")
@Example("if player's tool is magic item \"wand\":")
@Since("4.1.0")
public class ExprMagicItem extends SimpleExpression<ItemStack> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, SyntaxInfo.Expression.builder(ExprMagicItem.class, ItemStack.class)
			.supplier(ExprMagicItem::new)
			.priority(SyntaxInfo.COMBINED)
			.addPattern("[the] magic item[s] [named] %strings%")
			.build());
	}

	private Expression<String> names;

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		names = (Expression<String>) expressions[0];
		return true;
	}

	@Override
	protected ItemStack[] get(Event event) {
		if (!SpellEngine.isLoaded()) {
			warning(Spells.NOT_LOADED);
			return new ItemStack[0];
		}

		List<ItemStack> items = new ArrayList<>();
		for (String name : names.getArray(event)) {
			ItemStack item = MagicItems.getItemByInternalName(name);
			if (item != null) items.add(item);
			else warning("There is no magic item named '" + name + "'.");
		}
		return items.toArray(ItemStack[]::new);
	}

	@Override
	public boolean isSingle() {
		return names.isSingle();
	}

	@Override
	public Class<ItemStack> getReturnType() {
		return ItemStack.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "magic item " + names.toString(event, debug);
	}

}
