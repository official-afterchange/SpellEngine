package me.afterchange.spellengine.spells.instant;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.util.CastResult;
import me.afterchange.spellengine.util.MagicConfig;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.variables.variabletypes.GlobalStringVariable;
import me.afterchange.spellengine.variables.variabletypes.PlayerStringVariable;

public class CommandStorageSpell extends InstantSpell {

	private final ConfigData<String> tag;
	private final ConfigData<String> variable;
	private final ConfigData<NamespacedKey> containerId;

	public CommandStorageSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		tag = getConfigDataString("tag", null);
		variable = getConfigDataString("variable", null);

		containerId = getConfigDataNamespacedKey("container-id", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		VariableManager manager = SpellEngine.getVariableManager();

		String tag = this.tag.get(data);
		NamespacedKey containerId = this.containerId.get(data);
		Variable variable = manager.getVariable(this.variable.get(data));

		if (tag == null || containerId == null || variable == null)
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		if (variable instanceof GlobalStringVariable || variable instanceof PlayerStringVariable) {
			String value = SpellEngine.getVolatileCodeHandler().getCommandStorageString(containerId, tag);
			if (value != null) manager.set(variable, caster, value);
		} else {
			Double value = SpellEngine.getVolatileCodeHandler().getCommandStorageDouble(containerId, tag);
			if (value != null) manager.set(variable, caster, value);
		}

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
