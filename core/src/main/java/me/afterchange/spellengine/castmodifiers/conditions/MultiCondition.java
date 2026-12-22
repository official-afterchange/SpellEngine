package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.function.BiFunction;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.ModifierResult;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.castmodifiers.Modifier;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.castmodifiers.IModifier;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.events.SpellEngineGenericPlayerEvent;
import me.afterchange.spellengine.runtime.MagicLog;

/*
 * Just a heads-up that for the modifier actions inside this, I recommend that you use
 * stop rather than denied most of the time, because the denied action will actually cancel
 * the event being processed whereas the stop action will just say that this specific check
 * counts as a fail.
 * 
 * in the general config, you can define a set of modifiers like this
 * 
 * general:
 *     modifiers:
 *         modifier_name:
 *             checks:
 *                 - condition condition_var action action_var
 *                 - condition condition_var action action_var
 *             pass-condition: a string value that can be one of the following ANY, ALL, XOR
 * 
 * You can also define some in the spell*.yml files as follows
 * 
 * modifiers:
 *     modifier_name:
 *         checks:
 *             - condition condition_var action action_var
 *             - condition condition_var action action_var
 *         pass-condition: a string value that can be one of the following ANY, ALL, XOR
 *
 * to reference the modifier collection, you just slip this into your modifiers listed on a spell
 * - collection <modifier_name> action action_var
 * where <modifier_name> is the name that you assigned to the modifier collection as shown above
 */
@Name("collection")
public class MultiCondition extends Condition implements IModifier {
	
	private String configPrefix = "general.modifiers.";
	private List<Modifier> modifiers;
	
	//the condition on which this condition as a whole may pass
	private PassCondition passCondition = PassCondition.ALL;
	
	// The collections being loaded: one using itself, directly or through others, would load forever.
	private static final Set<String> LOADING = new HashSet<>();

	@Override
	public boolean initialize(@NotNull String var) {
		if (!LOADING.add(var.toLowerCase())) {
			MagicLog.error("The modifier collection '" + var + "' uses itself, directly or through another collection.");
			return false;
		}

		try {
			return load(var);
		} finally {
			LOADING.remove(var.toLowerCase());
		}
	}

	private boolean load(String var) {
		configPrefix += var;
		MagicConfig config = services.getMagicConfig();
		if (!(config.contains(configPrefix) && config.isSection(configPrefix))) return false;
		
		List<String> modifierStrings = config.getStringList(configPrefix + ".checks", null);
		if (modifierStrings == null) return false;
		
		String passConditionString = config.getString(configPrefix + ".pass-condition", "ALL").toUpperCase();
		try {
			passCondition = PassCondition.valueOf(passConditionString);
		} catch (IllegalArgumentException badPassCondition) {
			MagicLog.error("Invalid value for \"pass-condition\" of \"" + passConditionString + "\".");
			// To preserve old behavior, just default it to "ALL"
			MagicLog.error("Defaulting pass-condition to \"ALL\"");
			passCondition = PassCondition.ALL;
		}
		
		modifiers = new ArrayList<>();
		for (String modString : modifierStrings) {
			Modifier m = new Modifier();
			m.process(modString);

			if (m.isInitialized()) modifiers.add(m);
			else {
				String extra = "";
				if (m.getCustomActionData() != null) extra = ": " + m.getCustomActionData().getInvalidText();
				MagicLog.error("Problem in reading predefined modifier '" + modString + "' from '" + var + "'" + extra);
			}
		}
		
		if (modifiers == null || modifiers.isEmpty()) {
			MagicLog.error("Could not load any modifier checks for predefined modifier \"" + var + '\"');
			return false;
		}
		
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return evaluate(m -> m.check(caster), caster, null);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return evaluate(m -> m.check(caster, target), caster, null);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return evaluate(m -> m.check(caster, location), caster, null);
	}

	@Override
	public boolean apply(SpellCastEvent event) {
		return evaluate(m -> m.apply(event), event.getCaster(), event.getSpellData());
	}

	@Override
	public boolean apply(ManaChangeEvent event) {
		return evaluate(m -> m.apply(event), event.getPlayer(), null);
	}

	@Override
	public boolean apply(SpellTargetEvent event) {
		return evaluate(m -> m.apply(event), event.getCaster(), event.getSpellData());
	}

	@Override
	public boolean apply(SpellTargetLocationEvent event) {
		return evaluate(m -> m.apply(event), event.getCaster(), event.getSpellData());
	}

	@Override
	public boolean apply(SpellEngineGenericPlayerEvent event) {
		return evaluate(m -> m.apply(event), event.getPlayer(), null);
	}

	@Override
	public ModifierResult apply(LivingEntity caster, SpellData data) {
		return evaluate((m, d) -> m.apply(caster, d), caster, data);
	}

	@Override
	public ModifierResult apply(LivingEntity caster, LivingEntity target, SpellData data) {
		return evaluate((m, d) -> m.apply(caster, target, d), caster, data);
	}

	@Override
	public ModifierResult apply(LivingEntity caster, Location target, SpellData data) {
		return evaluate((m, d) -> m.apply(caster, target, d), caster, data);
	}

	/**
	 * Checks the modifiers in order, until the pass condition is decided.
	 *
	 * @param recipient who gets the failure messages
	 */
	private boolean evaluate(Predicate<Modifier> check, LivingEntity recipient, SpellData data) {
		return evaluate((m, d) -> new ModifierResult(d, check.test(m)), recipient, data).check();
	}

	/**
	 * Checks the modifiers in order, each with the data the previous ones gave, until the pass condition is decided.
	 * The messages of the failed checks are sent only if the collection fails as a whole: a collection that passes
	 * (with ANY, for example) used to send them although the spell went ahead.
	 *
	 * @param recipient who gets the failure messages
	 */
	private ModifierResult evaluate(BiFunction<Modifier, SpellData, ModifierResult> check, LivingEntity recipient, SpellData data) {
		int pass = 0;
		int fail = 0;
		List<String> failMessages = new ArrayList<>();

		for (Modifier m : modifiers) {
			ModifierResult result = check.apply(m, data);
			data = result.data();

			if (result.check()) pass++;
			else {
				fail++;
				String msg = m.getStrModifierFailed();
				if (msg != null) failMessages.add(msg);
			}

			if (!passCondition.shouldContinue(pass, fail)) break;
		}

		boolean passed = passCondition.hasPassed(pass, fail);
		if (!passed) {
			for (String msg : failMessages) MessageUtil.sendMessage(msg, recipient, data);
		}
		return new ModifierResult(data, passed);
	}

	public enum PassCondition {
		
		ALL{

			@Override
			public boolean hasPassed(int passes, int fails) {
				return fails == 0;
			}

			@Override
			public boolean shouldContinue(int passes, int fails) {
				return fails == 0;
			}
			
		},
		
		ANY {
			@Override
			public boolean hasPassed(int passes, int fails) {
				return passes > 0;
			}

			@Override
			public boolean shouldContinue(int passes, int fails) {
				return passes == 0;
			}
		},

		NONE {
			@Override
			public boolean hasPassed(int passes, int fails) {
				return passes == 0;
			}

			@Override
			public boolean shouldContinue(int passes, int fails) {
				return passes == 0;
			}
		},

		XOR {

			@Override
			public boolean hasPassed(int passes, int fails) {
				return passes == 1;
			}

			@Override
			public boolean shouldContinue(int passes, int fails) {
				return passes <= 1;
			}
			
		}
		
		;
		
		PassCondition() {
			
		}
		
		public abstract boolean hasPassed(int passes, int fails);
		public abstract boolean shouldContinue(int passes, int fails);
		
	}
	
}
