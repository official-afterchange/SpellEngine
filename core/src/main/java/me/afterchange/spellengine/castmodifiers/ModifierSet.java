package me.afterchange.spellengine.castmodifiers;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.events.*;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.ModifierResult;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;

public class ModifierSet {

	private final List<Modifier> modifiers;

	public ModifierSet(List<String> data) {
		this(data, null, false);
	}

	public ModifierSet(List<String> data, Spell spell) {
		this(data, spell, false);
	}

	public ModifierSet(List<String> data, boolean isFromManaSystem) {
		this(data, null, isFromManaSystem);
	}

	private ModifierSet(List<String> data, Spell spell, boolean isFromManaSystem) {
		modifiers = new ArrayList<>();
		for (String s : data) {
			Modifier m = new Modifier();
			m.process(s);

			if (!m.isInitialized()) {
				String extra = "";
				if (m.getCustomActionData() != null) extra = ": " + m.getCustomActionData().getInvalidText();
				String conditionName = s.trim().split(" ", 2)[0].replace("_", "");
				if (!conditionName.isEmpty()) extra += SpellEngine.services().getConditionManager().getMissingAddonHint(conditionName);

				if (isFromManaSystem) MagicLog.error("Mana system has a problem with modifier '" + s + "'" + extra);
				else if (spell != null) MagicLog.error("Spell '" + spell.getInternalName() + "' has a problem with modifier '" + s + "'" + extra);
				else MagicLog.error("Problem with modifier: '" + s + "'" + extra);
				continue;
			}

			if (m.getStrModifierFailed() == null && spell != null)
				m.setStrModifierFailed(spell.getStrModifierFailed());

			modifiers.add(m);

			if (isFromManaSystem) MagicLog.debug(3, "    Modifier added for mana system: " + s);
			else if (spell != null) MagicLog.debug(3, "    Modifier added for spell '" + spell.getInternalName() + "': " + s);
			else MagicLog.debug(3, "    Modifier added: " + s);
		}
	}

	public void apply(SpellCastEvent event) {
		for (Modifier modifier : modifiers) {
			boolean cont = modifier.apply(event);
			if (cont) continue;

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), event.getCaster(), event.getSpellData());
			break;
		}
	}

	public void apply(ManaChangeEvent event) {
		for (Modifier modifier : modifiers) {
			boolean cont = modifier.apply(event);
			if (cont) continue;

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), event.getPlayer(), SpellEngine.NULL_ARGS);
			break;
		}
	}

	public void apply(SpellTargetEvent event) {
		for (Modifier modifier : modifiers) {
			boolean cont = modifier.apply(event);
			if (cont) continue;

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), event.getCaster(), event.getSpellData());
			break;
		}
	}

	public void apply(SpellEngineGenericPlayerEvent event) {
		for (Modifier modifier : modifiers) {
			boolean cont = modifier.apply(event);
			if (cont) continue;

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), event.getPlayer(), SpellEngine.NULL_ARGS);
			break;
		}
	}

	public void apply(SpellTargetLocationEvent event) {
		for (Modifier modifier : modifiers) {
			boolean cont = modifier.apply(event);
			if (cont) continue;

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), event.getCaster(), event.getSpellData());
			break;
		}
	}

	public ModifierResult apply(LivingEntity caster, SpellData data) {
		for (Modifier modifier : modifiers) {
			ModifierResult result = modifier.apply(caster, data);
			if (result.check()) {
				data = result.data();
				continue;
			}

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), caster, result.data());
			return result;
		}

		return new ModifierResult(data, true);
	}

	public ModifierResult apply(LivingEntity caster, LivingEntity target, SpellData data) {
		for (Modifier modifier : modifiers) {
			ModifierResult result = modifier.apply(caster, target, data);
			if (result.check()) {
				data = result.data();
				continue;
			}

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), caster, result.data());
			return result;
		}

		return new ModifierResult(data, true);
	}

	public ModifierResult apply(LivingEntity caster, Location target, SpellData data) {
		for (Modifier modifier : modifiers) {
			ModifierResult result = modifier.apply(caster, target, data);
			if (result.check()) {
				data = result.data();
				continue;
			}

			if (modifier.getStrModifierFailed() != null) MessageUtil.sendMessage(modifier.getStrModifierFailed(), caster, result.data());
			return result;
		}

		return new ModifierResult(data, true);
	}

	public boolean check(LivingEntity livingEntity) {
		for (Modifier modifier : modifiers) {
			boolean pass = modifier.check(livingEntity);
			if (!pass) return false;
		}
		return true;
	}

	public boolean check(LivingEntity livingEntity, LivingEntity entity) {
		for (Modifier modifier : modifiers) {
			boolean pass = modifier.check(livingEntity, entity);
			if (!pass) return false;
		}
		return true;
	}

	public boolean check(LivingEntity livingEntity, Location location) {
		for (Modifier modifier : modifiers) {
			boolean pass = modifier.check(livingEntity, location);
			if (!pass) return false;
		}
		return true;
	}

}
