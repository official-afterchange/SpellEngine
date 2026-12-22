package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class HoldRightSpell extends TargetedSpell implements TargetedEntitySpell, TargetedLocationSpell {

	private final Map<UUID, CastData> casting;

	private final ConfigData<Integer> resetTime;

	private final ConfigData<Float> maxDuration;
	private final ConfigData<Float> maxDistance;

	private final ConfigData<Boolean> targetEntity;
	private final ConfigData<Boolean> targetLocation;

	private Subspell spellToCast;
	private final String spellToCastName;

	public HoldRightSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		resetTime = getConfigDataInt("reset-time", 250);

		maxDuration = getConfigDataFloat("max-duration", 0F);
		maxDistance = getConfigDataFloat("max-distance", 0F);

		targetEntity = getConfigDataBoolean("target-entity", true);
		targetLocation = getConfigDataBoolean("target-location", false);

		spellToCastName = getConfigString("spell", "");

		casting = new HashMap<>();
	}

	@Override
	public void initialize() {
		super.initialize();

		spellToCast = initSubspell(spellToCastName,
				"HoldRightSpell '" + internalName + "' has an invalid spell defined!");
	}

	@Override
	public CastResult cast(SpellData data) {
		CastData castData = casting.get(data.caster().getUniqueId());
		if (castData != null && castData.isValid()) {
			castData.cast();
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		if (targetEntity.get(data)) {
			TargetInfo<LivingEntity> info = getTargetedEntity(data);
			if (info.noTarget()) return noTarget(info);

			castData = new CastData(info.spellData());
		} else if (targetLocation.get(data)) {
			TargetInfo<Location> info = getTargetedBlockLocation(data, 0.5, 0.5, 0.5, false);
			if (info.noTarget()) return noTarget(info);

			castData = new CastData(info.spellData());
		} else castData = new CastData(data);

		castData.cast();
		casting.put(data.caster().getUniqueId(), castData);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!data.hasCaster() || !targetLocation.get(data)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		CastData castData = casting.get(data.caster().getUniqueId());
		if (castData != null && castData.isValid()) {
			castData.cast();
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		castData = new CastData(data);
		castData.cast();
		casting.put(data.caster().getUniqueId(), castData);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!data.hasCaster() || !targetEntity.get(data)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		CastData castData = casting.get(data.caster().getUniqueId());
		if (castData != null && castData.isValid()) {
			castData.cast();
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		castData = new CastData(data);
		castData.cast();
		casting.put(data.caster().getUniqueId(), castData);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	// The cast in progress holds the player and the target: let them go with the player.
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		casting.remove(event.getPlayer().getUniqueId());
	}

	private class CastData {

		private final SpellData data;

		private final float maxDistance;
		private final float maxDuration;
		private final int resetTime;

		private final long start = System.currentTimeMillis();
		private long lastCast = 0;

		private CastData(SpellData data) {
			this.data = data;

			maxDistance = HoldRightSpell.this.maxDistance.get(data);
			maxDuration = HoldRightSpell.this.maxDuration.get(data);
			resetTime = HoldRightSpell.this.resetTime.get(data);
		}

		private boolean isValid() {
			if (lastCast < System.currentTimeMillis() - resetTime) return false;
			// A target that died, or logged out, ends the hold.
			if (data.hasTarget() && !data.target().isValid()) return false;
			if (maxDuration > 0 && System.currentTimeMillis() - start > maxDuration * TimeUtil.MILLISECONDS_PER_SECOND)
				return false;

			if (maxDistance > 0) {
				Location l = data.location();
				if (data.target() != null) l = data.target().getLocation();
				if (l == null) return false;
				if (!l.getWorld().equals(data.caster().getWorld())) return false;

				return l.distanceSquared(data.caster().getLocation()) <= maxDistance * maxDistance;
			}

			return true;
		}

		private void cast() {
			lastCast = System.currentTimeMillis();

			if (spellToCast != null) spellToCast.subcast(data);
			playSpellEffects(data);
		}

	}

}
