package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.LocationUtil;

public class ShadowstepSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Float> yaw;
	private final ConfigData<Float> pitch;

	private final ConfigData<Double> distance;

	private final ConfigData<Vector> relativeOffset;

	private final String strNoLandingSpot;

	public ShadowstepSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		yaw = getConfigDataFloat("yaw", 0);
		pitch = getConfigDataFloat("pitch", 0);

		distance = getConfigDataDouble("distance", -1);

		relativeOffset = getConfigDataVector("relative-offset", new Vector(-1, 0, 0));

		strNoLandingSpot = getConfigString("str-no-landing-spot", "Cannot shadowstep there.");
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Location targetLoc = data.target().getLocation();
		targetLoc.setPitch(0);

		Vector relativeOffset = this.relativeOffset.get(data);

		double distance = this.distance.get(data);
		if (distance != -1) relativeOffset = relativeOffset.setX(distance);

		LocationUtil.applyRelativeOffset(targetLoc, relativeOffset);

		targetLoc.setPitch(pitch.get(data));
		targetLoc.setYaw(targetLoc.getYaw() + yaw.get(data));

		Block b = targetLoc.getBlock();
		if (!b.isPassable() || !b.getRelative(BlockFace.UP).isPassable()) return noTarget(strNoLandingSpot, data);

		playSpellEffects(data.caster(), targetLoc, data);
		data.caster().teleportAsync(targetLoc);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
