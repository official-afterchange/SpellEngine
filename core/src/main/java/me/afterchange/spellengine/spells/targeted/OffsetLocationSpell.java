package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.Angle;
import me.afterchange.spellengine.util.world.LocationUtil;

public class OffsetLocationSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<Vector> relativeOffset;
	private final ConfigData<Vector> absoluteOffset;

	private final ConfigData<Angle> yaw;
	private final ConfigData<Angle> pitch;

	private Subspell spellToCast;
	private String spellToCastName;

	public OffsetLocationSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		relativeOffset = getConfigDataVector("relative-offset", new Vector());
		absoluteOffset = getConfigDataVector("absolute-offset", new Vector());

		yaw = getConfigDataAngle("yaw", Angle.DEFAULT);
		pitch = getConfigDataAngle("pitch", Angle.DEFAULT);

		spellToCastName = getConfigString("spell", "");
	}

	public void initialize() {
		super.initialize();

		spellToCast = initSubspell(spellToCastName,
				"OffsetLocationSpell '" + internalName + "' has an invalid spell defined!");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> entityInfo = getTargetedEntity(data);
		if (entityInfo.cancelled()) return noTarget(entityInfo);

		if (entityInfo.empty()) {
			TargetInfo<Location> locationInfo = getTargetedBlockLocation(data);
			if (locationInfo.noTarget()) return noTarget(locationInfo);
			data = locationInfo.spellData();
		} else {
			data = entityInfo.spellData();
			data = data.builder().target(null).location(data.target().getLocation()).build();
		}

		return castAtLocation(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Location location = data.location();

		Vector absoluteOffset = this.absoluteOffset.get(data);
		Vector relativeOffset = this.relativeOffset.get(data);
		Angle pitch = this.pitch.get(data);
		Angle yaw = this.yaw.get(data);

		LocationUtil.applyRelativeOffset(location, relativeOffset);
		location.add(absoluteOffset);
		location.setYaw(yaw.apply(location.getYaw()));
		location.setPitch(pitch.apply(location.getPitch()));

		data = data.location(location);

		playSpellEffects(data);
		if (spellToCast != null) spellToCast.subcast(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
