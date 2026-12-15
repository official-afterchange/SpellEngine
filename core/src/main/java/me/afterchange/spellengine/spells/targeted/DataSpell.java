package me.afterchange.spellengine.spells.targeted;

import java.util.function.Function;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.data.DataLocation;
import me.afterchange.spellengine.util.data.DataLivingEntity;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.variables.variabletypes.GlobalVariable;
import me.afterchange.spellengine.variables.variabletypes.GlobalStringVariable;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class DataSpell extends TargetedSpell implements TargetedEntitySpell, TargetedLocationSpell {

	private final ConfigData<String> dataElement;
	private final ConfigData<String> variableName;

	public DataSpell(MagicConfig config, String spellName) {
		super(config, spellName);
		
		variableName = getConfigDataString("variable-name", "");
		dataElement = getConfigDataString("data-element", "uuid");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.cancelled()) return noTarget(info);

		if (!info.empty()) return castAtEntity(info.spellData());

		TargetInfo<Location> locationInfo = getTargetedBlockLocation(data);
		if (locationInfo.noTarget()) return noTarget(locationInfo);

		return castAtLocation(locationInfo.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		Function<? super LivingEntity, String> dataElement = DataLivingEntity.getDataFunction(this.dataElement.get(data));
		if (dataElement == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		return applyValue(data, dataElement.apply(data.target()));
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Function<Location, String> dataElement = DataLocation.getDataFunction(this.dataElement.get(data));
		if (dataElement == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		return applyValue(data, dataElement.apply(data.location()));
	}

	private CastResult applyValue(SpellData data, String value) {
		Variable variable = SpellEngine.getVariableManager().getVariable(variableName.get(data));
		if (variable == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Player caster = data.caster() instanceof Player player ? player : null;
		if (caster == null && !(variable instanceof GlobalVariable) && !(variable instanceof GlobalStringVariable))
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		SpellEngine.getVariableManager().set(variable, caster == null ? null : caster.getName(), value);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
