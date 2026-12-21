package me.afterchange.spellengine.spells.targeted;

import java.util.*;

import org.jetbrains.annotations.Nullable;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import net.kyori.adventure.text.format.NamedTextColor;

import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.util.SharedResource;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.glow.GlowManager;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.util.managers.LockOnManager;
import me.afterchange.spellengine.util.managers.LockOnManager.Lock;
import me.afterchange.spellengine.util.managers.LockOnManager.Reason;

/**
 * Locks the caster on a target, like the lock-on of action games: the target nearest to where the caster looks.
 * While it lasts, the caster's camera follows the target, the target glows for the caster, and the targeted spells
 * of the caster aim at it. Cast again to lock the next target, or to let go when there is none.
 */
public class LockOnSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Double> maxAngle;
	private final ConfigData<Double> maxDistance;
	private final ConfigData<Integer> loseSightTime;
	private final ConfigData<Integer> relockTime;
	private final ConfigData<Double> relockAngle;
	private final ConfigData<Integer> duration;
	private final ConfigData<Boolean> cameraFollow;
	private final ConfigData<Double> cameraSpeed;
	private final ConfigData<Double> cameraDeadZone;
	private final ConfigData<Boolean> glow;
	private final ConfigData<NamedTextColor> glowColor;

	private final String spellOnLockName;
	private final String spellOnUnlockName;
	private Subspell spellOnLock;
	private Subspell spellOnUnlock;

	private final SharedResource<GlowManager> sharedGlow = GlowSpell.GLOW_MANAGER;
	private boolean glowAcquired;

	public LockOnSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		maxAngle = getConfigDataDouble("max-angle", 30);
		maxDistance = getConfigDataDouble("max-distance", 32);
		loseSightTime = getConfigDataInt("lose-sight-time", 40);
		relockTime = getConfigDataInt("relock-time", 200);
		relockAngle = getConfigDataDouble("relock-angle", 50);
		duration = getConfigDataInt("duration", 0);
		cameraFollow = getConfigDataBoolean("camera-follow", true);
		cameraSpeed = getConfigDataDouble("camera-speed", 0.35);
		cameraDeadZone = getConfigDataDouble("camera-dead-zone", 2);
		glow = getConfigDataBoolean("glow", true);
		glowColor = getConfigDataNamedTextColor("glow-color", NamedTextColor.RED);

		spellOnLockName = getConfigString("spell-on-lock", "");
		spellOnUnlockName = getConfigString("spell-on-unlock", "");
	}

	@Override
	public void initialize() {
		super.initialize();

		String error = "LockOnSpell '" + internalName + "' has an invalid '%s' defined!";
		spellOnLock = initSubspell(spellOnLockName, error.formatted("spell-on-lock"), true);
		spellOnUnlock = initSubspell(spellOnUnlockName, error.formatted("spell-on-unlock"), true);
	}

	@Override
	public CastResult cast(SpellData data) {
		LockOnManager manager = services.getLockOnManager();
		if (manager == null) return noTarget(data);

		LivingEntity caster = data.caster();
		// A lost target can be locked again by hand: only the target in view is skipped.
		LivingEntity current = manager.getTarget(caster);

		TargetInfo<LivingEntity> info = findTarget(data, current);
		if (info.cancelled()) return noTarget(info);

		if (info.noTarget()) {
			// Cast again with no other target in view: let go.
			if (manager.unlock(caster, Reason.RELEASED)) return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
			return noTarget(info);
		}

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		LockOnManager manager = services.getLockOnManager();
		if (manager == null || !data.hasTarget() || data.target().equals(data.caster())) return noTarget(data);

		LivingEntity caster = data.caster(), target = data.target();

		boolean glow = this.glow.get(data);
		NamedTextColor glowColor = this.glowColor.get(data);

		LockOnManager.Settings settings = new LockOnManager.Settings(
			maxDistance.get(data),
			Math.max(0, loseSightTime.get(data)),
			Math.max(0, relockTime.get(data)),
			relockAngle.get(data),
			Math.max(0, duration.get(data)),
			cameraFollow.get(data) && caster instanceof Player,
			cameraSpeed.get(data),
			Math.max(0, cameraDeadZone.get(data)),
			new LockOnManager.Handler() {
				@Override
				public void onEnd(Lock lock, Reason reason) {
					onUnlock(lock, reason, data);
				}

				@Override
				public void onLost(Lock lock, Reason reason) {
					removeGlow(lock);
				}

				@Override
				public void onRelock(Lock lock) {
					if (glow) applyGlow(lock, glowColor);
				}
			}
		);
		Lock lock = manager.lock(caster, target, settings, this);
		if (glow) applyGlow(lock, glowColor);

		if (spellOnLock != null) spellOnLock.subcast(data);
		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private void applyGlow(Lock lock, NamedTextColor color) {
		if (!(lock.getCaster() instanceof Player player)) return;

		GlowManager glowManager = glow();
		if (glowManager != null) glowManager.applyGlow(player, lock.getTarget(), glowKey(player), color, 100, 0);
	}

	private void removeGlow(Lock lock) {
		GlowManager glowManager = glowAcquired ? glowManager() : null;
		if (glowManager != null && lock.getCaster() instanceof Player player)
			glowManager.removeGlow(player, lock.getTarget(), glowKey(player));
	}

	private void onUnlock(Lock lock, Reason reason, SpellData data) {
		LivingEntity caster = lock.getCaster(), target = lock.getTarget();
		removeGlow(lock);

		// On a reload or a shutdown, the spells to cast may be gone already.
		if (reason == Reason.TURNED_OFF || spellOnUnlock == null || !caster.isValid()) return;
		spellOnUnlock.subcast(target.isValid() ? data : data.noTarget());
	}

	/**
	 * The target to lock: valid and in sight, within {@code range} and {@code max-angle} of where the caster looks,
	 * nearest to the middle of the screen first. The current target is skipped, to go to the next one.
	 */
	private TargetInfo<LivingEntity> findTarget(SpellData data, @Nullable LivingEntity current) {
		LivingEntity caster = data.caster();
		Location eye = caster.getEyeLocation();
		Vector direction = eye.getDirection();

		double range = getRange(data);
		double maxAngle = Math.toRadians(Math.clamp(this.maxAngle.get(data), 0, 180));

		Map<LivingEntity, Double> angles = new HashMap<>();
		for (Entity entity : caster.getWorld().getNearbyEntities(eye, range, range, range)) {
			if (!(entity instanceof LivingEntity target) || target.equals(caster) || target.equals(current)) continue;
			if (!validTargetList.canTarget(caster, target)) continue;

			Vector toTarget = target.getLocation().add(0, target.getHeight() / 2, 0).toVector().subtract(eye.toVector());
			if (toTarget.lengthSquared() > range * range) continue;

			double angle = toTarget.lengthSquared() == 0 ? 0 : direction.angle(toTarget);
			if (angle > maxAngle) continue;
			if (!caster.hasLineOfSight(target)) continue;

			angles.put(target, angle);
		}

		List<LivingEntity> candidates = new ArrayList<>(angles.keySet());
		candidates.sort(Comparator.comparingDouble(angles::get));

		for (LivingEntity target : candidates) {
			TargetInfo<LivingEntity> info = checkTarget(data, target);
			if (info != null) return info;
		}

		return new TargetInfo<>(null, data, false);
	}

	private static NamespacedKey glowKey(LivingEntity caster) {
		return new NamespacedKey(SpellEngine.getInstance(), "lock-on-" + caster.getUniqueId());
	}

	private @Nullable GlowManager glow() {
		if (!glowAcquired) {
			glowAcquired = true;
			GlowManager manager = sharedGlow.acquire(() -> {
				GlowManager created = services.getVolatileCodeHandler().getGlowManager();
				if (created != null) created.load();
				return created;
			});
			if (manager == null) MagicLog.error("LockOnSpell '" + internalName + "': glowing is not available on this server version.");
		}
		return glowManager();
	}

	private @Nullable GlowManager glowManager() {
		return sharedGlow.get();
	}

	@Override
	protected void turnOff() {
		LockOnManager manager = services.getLockOnManager();
		if (manager != null) manager.unlockAll(this);

		if (glowAcquired) {
			sharedGlow.release();
			glowAcquired = false;
		}
	}

}
