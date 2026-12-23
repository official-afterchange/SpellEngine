package me.afterchange.spellengine.skript.elements;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.event.Event;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.Nullable;

import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.doc.Example;
import ch.njol.skript.doc.Description;
import ch.njol.skript.classes.Changer.ChangeMode;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.skript.expressions.base.PropertyExpression;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.managers.BuffManager;
import me.afterchange.spellengine.skript.Spells;

@Name("Spell Buffs")
@Description("The buff spells active on entities. Removing one, or clearing them, turns them off. To add one, cast it on the entity.")
@Example("remove \"shield\" from spell buffs of player")
@Example("clear spell buffs of player")
@Since("4.1.0")
public class ExprSpellBuffs extends PropertyExpression<LivingEntity, Spell> {

	public static void register(SyntaxRegistry registry) {
		registry.register(SyntaxRegistry.EXPRESSION, infoBuilder(ExprSpellBuffs.class, Spell.class, "[active] spell buffs", "livingentities", false)
			.supplier(ExprSpellBuffs::new)
			.build());
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, ParseResult parseResult) {
		setExpr((Expression<? extends LivingEntity>) expressions[0]);
		return true;
	}

	/**
	 * @return a copy: turning a buff off changes the set of the manager
	 */
	private static List<BuffSpell> buffs(LivingEntity entity) {
		BuffManager manager = SpellEngine.isLoaded() ? SpellEngine.services().getBuffManager() : null;
		return manager == null ? List.of() : new ArrayList<>(manager.getActiveBuffs(entity));
	}

	@Override
	protected Spell[] get(Event event, LivingEntity[] entities) {
		List<Spell> buffs = new ArrayList<>();
		for (LivingEntity entity : entities) buffs.addAll(buffs(entity));
		return buffs.toArray(Spell[]::new);
	}

	@Override
	public Class<?> @Nullable [] acceptChange(ChangeMode mode) {
		return switch (mode) {
			case REMOVE, REMOVE_ALL -> new Class<?>[]{Spell[].class, String[].class};
			case DELETE, RESET -> new Class<?>[0];
			default -> null;
		};
	}

	@Override
	public void change(Event event, Object @Nullable [] delta, ChangeMode mode) {
		for (LivingEntity entity : getExpr().getArray(event)) {
			if (delta == null) {
				buffs(entity).forEach(buff -> buff.turnOff(entity));
				continue;
			}
			for (Object object : delta) {
				Spell spell = Spells.find(object);
				if (spell instanceof BuffSpell buff) buff.turnOff(entity);
				else warning("There is no buff spell named '" + (object instanceof Spell other ? other.getInternalName() : object) + "'.");
			}
		}
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<Spell> getReturnType() {
		return Spell.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "spell buffs of " + getExpr().toString(event, debug);
	}

}
