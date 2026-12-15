package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.RayTraceResult;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.LocationUtil;

public class TeleportSpell extends TargetedSpell implements TargetedEntitySpell, TargetedLocationSpell {

	private final ConfigData<Float> yaw;
	private final ConfigData<Float> pitch;

	private final ConfigData<Double> distance;

	private final ConfigData<Vector> relativeOffset;

	private final ConfigData<Boolean> targetLocation;

	private final String strCantTeleport;

	public TeleportSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		yaw = getConfigDataFloat("yaw", 0);
		pitch = getConfigDataFloat("pitch", 0);

		distance = getConfigDataDouble("distance", data -> (double) getRange(data));

		relativeOffset = getConfigDataVector("relative-offset", new Vector(0, 0.1, 0));

		targetLocation = getConfigDataBoolean("target-location", false);

		strCantTeleport = getConfigString("str-cant-teleport", "");
	}

	@Override
	public CastResult cast(SpellData data) {
		if (targetLocation.get(data)) return castLooking(data);

		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	private CastResult castLooking(SpellData data) {
		Location eye = data.caster().getEyeLocation();
		double distance = this.distance.get(data);

		Location targetLoc;
		RayTraceResult result = rayTraceBlocks(data, distance);
		if (result != null && result.getHitBlock() != null) {
			// Stand on top of the block being looked at.
			Block block = result.getHitBlock();
			double top = block.isPassable() ? block.getY() : block.getBoundingBox().getMaxY();
			targetLoc = new Location(block.getWorld(), block.getX() + 0.5, top, block.getZ() + 0.5);
		} else {
			targetLoc = eye.clone().add(eye.getDirection().multiply(distance));
		}

		SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, data, targetLoc);
		if (!event.callEvent()) return noTarget(strCantTeleport, event);

		return castAtLocation(event.getSpellData());
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Location startLoc = data.caster().getLocation();
		Location targetLoc = data.location();
		targetLoc.setDirection(startLoc.getDirection());

		if (!applyOffsets(targetLoc, startLoc, data)) return noTarget(strCantTeleport, data);
		if (!targetLoc.clone().add(0, 1, 0).getBlock().isPassable()) return noTarget(strCantTeleport, data);

		data = data.location(targetLoc);
		playSpellEffects(EffectPosition.CASTER, data.caster(), data);
		playSpellEffects(EffectPosition.TARGET, targetLoc, data);
		playSpellEffectsTrail(startLoc, targetLoc, data);

		data.caster().teleportAsync(targetLoc);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		Location targetLoc = data.target().getLocation();
		Location startLoc = data.caster().getLocation();

		if (!applyOffsets(targetLoc, startLoc, data)) return noTarget(strCantTeleport, data);

		playSpellEffects(EffectPosition.CASTER, data.caster(), data);
		playSpellEffects(EffectPosition.TARGET, data.target(), data);
		playSpellEffectsTrail(startLoc, targetLoc, data);

		data.caster().teleportAsync(targetLoc);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private boolean applyOffsets(Location targetLoc, Location startLoc, SpellData data) {
		Vector relativeOffset = this.relativeOffset.get(data);
		targetLoc.add(0, relativeOffset.getY(), 0);
		LocationUtil.applyRelativeOffset(targetLoc, relativeOffset.setY(0));

		targetLoc.setPitch(startLoc.getPitch() - pitch.get(data));
		targetLoc.setYaw(startLoc.getYaw() + yaw.get(data));

		return targetLoc.getBlock().isPassable();
	}

}
