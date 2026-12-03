package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;

public class TeleportSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Float> yaw;
	private final ConfigData<Float> pitch;

	private final ConfigData<Vector> relativeOffset;

	private final String strCantTeleport;

	public TeleportSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		yaw = getConfigDataFloat("yaw", 0);
		pitch = getConfigDataFloat("pitch", 0);

		relativeOffset = getConfigDataVector("relative-offset", new Vector(0, 0.1, 0));

		strCantTeleport = getConfigString("str-cant-teleport", "");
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
		Location startLoc = data.caster().getLocation();

		Vector relativeOffset = this.relativeOffset.get(data);
		targetLoc.add(0, relativeOffset.getY(), 0);
		Util.applyRelativeOffset(targetLoc, relativeOffset.setY(0));

		targetLoc.setPitch(startLoc.getPitch() - pitch.get(data));
		targetLoc.setYaw(startLoc.getYaw() + yaw.get(data));

		if (!targetLoc.getBlock().isPassable()) return noTarget(strCantTeleport, data);

		playSpellEffects(EffectPosition.CASTER, data.caster(), data);
		playSpellEffects(EffectPosition.TARGET, data.target(), data);
		playSpellEffectsTrail(startLoc, targetLoc, data);

		data.caster().teleportAsync(targetLoc);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
