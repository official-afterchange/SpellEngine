package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.util.managers.VariableManager;

public class SaveLocationSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<String> variableWorld;

	private final ConfigData<String> variableX;
	private final ConfigData<String> variableY;
	private final ConfigData<String> variableZ;

	private final ConfigData<String> variableYaw;
	private final ConfigData<String> variablePitch;

	public SaveLocationSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		variableWorld = getConfigDataString("variable-world", null);

		variableX = getConfigDataString("variable-x", null);
		variableY = getConfigDataString("variable-y", null);
		variableZ = getConfigDataString("variable-z", null);

		variableYaw = getConfigDataString("variable-yaw", null);
		variablePitch = getConfigDataString("variable-pitch", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Location> info = getTargetedBlockLocation(data);
		if (info.noTarget()) return noTarget(info);

		return castAtLocation(info.spellData());
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		VariableManager manager = SpellEngine.getVariableManager();
		Location loc = data.location();

		manager.set(variableWorld.get(data), caster, loc.getWorld().getName());

		manager.set(variableX.get(data), caster, loc.x());
		manager.set(variableY.get(data), caster, loc.y());
		manager.set(variableZ.get(data), caster, loc.z());

		manager.set(variableYaw.get(data), caster, loc.getYaw());
		manager.set(variablePitch.get(data), caster, loc.getPitch());

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
