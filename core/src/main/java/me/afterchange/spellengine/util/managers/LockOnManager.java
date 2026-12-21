package me.afterchange.spellengine.util.managers;

import java.util.*;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.volatilecode.VolatileCodeHandle;

/**
 * The lock-ons of a load: which target each caster has locked, with {@code .targeted.LockOnSpell}. While a caster has
 * a lock, the targeted spells they cast aim at it (see {@code use-lock-on}). Each tick, a lock turns the caster's
 * camera towards the target. A target that goes too far or out of sight is lost: it is locked again if it comes back
 * in view within {@code relock-time}, else the lock ends.
 */
public class LockOnManager {

	/**
	 * Why a lock ended, or was lost.
	 */
	public enum Reason {

		/** The caster locked another target, or cast the spell again without one. */
		RELEASED,

		/** The target died, left, or is no longer valid. */
		TARGET_LOST,

		/** The caster died or left. */
		CASTER_LOST,

		/** The target went beyond {@code max-distance}, or to another world. */
		TOO_FAR,

		/** The target was out of sight for {@code lose-sight-time}. */
		OUT_OF_SIGHT,

		/** The lock lasted its {@code duration}. */
		EXPIRED,

		/** The spell was turned off, by a reload or another plugin. */
		TURNED_OFF

	}

	/**
	 * What a lock does, from the options of the spell that made it.
	 *
	 * @param maxDistance    the target is lost beyond it; 0 for no limit
	 * @param loseSightTime  in ticks, how long the target can be out of sight before it is lost
	 * @param relockTime     in ticks, how long a lost target is locked again when it comes back; 0 ends the lock at once
	 * @param relockAngle    in degrees, how close to where the caster looks a lost target must come back
	 * @param duration       in ticks, how long the lock lasts; 0 for no limit
	 * @param cameraFollow   whether the camera of a player caster is turned towards the target
	 * @param cameraSpeed    the part of the angle to the target the camera turns each tick, from 0 to 1
	 * @param cameraDeadZone in degrees, the camera is not turned while the target is this close to the middle of the view
	 * @param handler        told when the lock is lost, locked again, or ends
	 */
	public record Settings(double maxDistance, int loseSightTime, int relockTime, double relockAngle, int duration,
						   boolean cameraFollow, double cameraSpeed, double cameraDeadZone, @NotNull Handler handler) {
	}

	public interface Handler {

		/**
		 * The lock ended, and was removed.
		 */
		void onEnd(@NotNull Lock lock, @NotNull Reason reason);

		/**
		 * The target is lost ({@link Reason#TOO_FAR} or {@link Reason#OUT_OF_SIGHT}): the lock waits for it to come back.
		 */
		default void onLost(@NotNull Lock lock, @NotNull Reason reason) {
		}

		/**
		 * The lost target came back in view, and is locked again.
		 */
		default void onRelock(@NotNull Lock lock) {
		}

	}

	public static final class Lock {

		private final LivingEntity caster;
		private final LivingEntity target;
		private final Settings settings;
		private final Object owner;

		private final long start;
		private long outOfSightSince = -1;

		private Reason lostReason;
		private long lostSince;

		private Lock(LivingEntity caster, LivingEntity target, Settings settings, Object owner, long start) {
			this.caster = caster;
			this.target = target;
			this.settings = settings;
			this.owner = owner;
			this.start = start;
		}

		public @NotNull LivingEntity getCaster() {
			return caster;
		}

		public @NotNull LivingEntity getTarget() {
			return target;
		}

		public @NotNull Settings getSettings() {
			return settings;
		}

		/**
		 * @return what made the lock, usually its spell
		 */
		public @NotNull Object getOwner() {
			return owner;
		}

		/**
		 * @return whether the target is lost: the lock waits for it to come back in view
		 */
		public boolean isLost() {
			return lostReason != null;
		}

	}

	private final Supplier<VolatileCodeHandle> volatileCode;
	private final Map<UUID, Lock> locks = new HashMap<>();

	private long tick;
	private int taskId = -1;

	/**
	 * @param volatileCode the volatile code of the load, to turn the cameras
	 */
	public LockOnManager(@NotNull Supplier<VolatileCodeHandle> volatileCode) {
		this.volatileCode = volatileCode;
	}

	/**
	 * @return the target the caster has locked, or null, also while that target is lost
	 */
	public @Nullable LivingEntity getTarget(@Nullable LivingEntity caster) {
		Lock lock = getLock(caster);
		return lock == null || lock.isLost() ? null : lock.target;
	}

	/**
	 * @return the lock of the caster, even while its target is lost, or null
	 */
	public @Nullable Lock getLock(@Nullable LivingEntity caster) {
		return caster == null ? null : locks.get(caster.getUniqueId());
	}

	public @NotNull Collection<Lock> getLocks() {
		return Collections.unmodifiableCollection(locks.values());
	}

	/**
	 * Locks a target for the caster. A lock the caster had ends first, as {@link Reason#RELEASED}.
	 *
	 * @return the new lock
	 */
	public @NotNull Lock lock(@NotNull LivingEntity caster, @NotNull LivingEntity target, @NotNull Settings settings, @NotNull Object owner) {
		unlock(caster, Reason.RELEASED);

		Lock lock = new Lock(caster, target, settings, owner, tick);
		locks.put(caster.getUniqueId(), lock);

		if (taskId == -1) taskId = MagicScheduler.runRepeating(this::tick, 1, 1);
		return lock;
	}

	/**
	 * Ends the lock of the caster, if they have one.
	 *
	 * @return whether they had one
	 */
	public boolean unlock(@NotNull LivingEntity caster, @NotNull Reason reason) {
		Lock lock = locks.remove(caster.getUniqueId());
		if (lock == null) return false;

		end(lock, reason);
		return true;
	}

	/**
	 * Ends every lock made by this owner, as {@link Reason#TURNED_OFF}.
	 */
	public void unlockAll(@NotNull Object owner) {
		for (Lock lock : List.copyOf(locks.values())) {
			if (lock.owner != owner) continue;

			locks.remove(lock.caster.getUniqueId());
			end(lock, Reason.TURNED_OFF);
		}
	}

	private void end(Lock lock, Reason reason) {
		if (locks.isEmpty()) stopTask();
		lock.settings.handler().onEnd(lock, reason);
	}

	private void tick() {
		tick++;

		for (Lock lock : List.copyOf(locks.values())) {
			if (locks.get(lock.caster.getUniqueId()) != lock) continue;

			Reason reason = update(lock);
			if (reason != null) {
				locks.remove(lock.caster.getUniqueId());
				end(lock, reason);
				continue;
			}

			if (!lock.isLost() && lock.settings.cameraFollow() && lock.caster instanceof Player player) turnCamera(player, lock);
		}
	}

	/**
	 * Loses the target, locks it again, or ends the lock.
	 *
	 * @return why the lock ends, or null if it goes on
	 */
	private @Nullable Reason update(Lock lock) {
		LivingEntity caster = lock.caster, target = lock.target;
		Settings settings = lock.settings;

		if (!caster.isValid() || caster.isDead()) return Reason.CASTER_LOST;
		if (!target.isValid() || target.isDead()) return Reason.TARGET_LOST;
		if (target instanceof Player player && !player.isOnline()) return Reason.TARGET_LOST;

		if (settings.duration() > 0 && tick - lock.start >= settings.duration()) return Reason.EXPIRED;

		boolean inReach = caster.getWorld().equals(target.getWorld()) && (settings.maxDistance() <= 0
			|| caster.getLocation().distanceSquared(target.getLocation()) <= settings.maxDistance() * settings.maxDistance());
		boolean inSight = inReach && caster.hasLineOfSight(target);

		if (lock.isLost()) {
			if (inSight && angleToTarget(caster, target) <= settings.relockAngle()) {
				lock.lostReason = null;
				lock.outOfSightSince = -1;
				settings.handler().onRelock(lock);
				return null;
			}

			if (tick - lock.lostSince >= settings.relockTime()) return lock.lostReason;
			return null;
		}

		Reason lost = null;
		if (!inReach) {
			lost = Reason.TOO_FAR;
		} else if (inSight) {
			lock.outOfSightSince = -1;
		} else {
			if (lock.outOfSightSince == -1) lock.outOfSightSince = tick;
			if (tick - lock.outOfSightSince >= settings.loseSightTime()) lost = Reason.OUT_OF_SIGHT;
		}
		if (lost == null) return null;

		if (settings.relockTime() <= 0) return lost;

		lock.lostReason = lost;
		lock.lostSince = tick;
		settings.handler().onLost(lock, lost);
		return null;
	}

	/**
	 * Turns the camera of the caster part of the way to the target, by angles the client adds to its own rotation, so
	 * the camera does not pull against the mouse.
	 */
	private void turnCamera(Player caster, Lock lock) {
		Location eye = caster.getEyeLocation();
		float[] step = cameraStep(eye.getYaw(), eye.getPitch(), eye.toVector(), lock.target.getEyeLocation().toVector(),
			lock.settings.cameraSpeed(), lock.settings.cameraDeadZone());
		if (step == null) return;

		VolatileCodeHandle handle = volatileCode.get();
		if (handle != null) handle.rotateCamera(caster, step[0], step[1]);
	}

	/**
	 * How much to turn a camera at this rotation and position to look at the target.
	 *
	 * @param speed    the part of the angle to turn, from 0 to 1
	 * @param deadZone in degrees, no turn while the target is this close to the middle of the view
	 * @return the yaw and pitch to add, or null for none
	 */
	public static float @Nullable [] cameraStep(float yaw, float pitch, Vector eye, Vector target, double speed, double deadZone) {
		Vector direction = target.clone().subtract(eye);
		if (direction.lengthSquared() < 1.0E-6) return null;

		double horizontal = Math.sqrt(direction.getX() * direction.getX() + direction.getZ() * direction.getZ());
		float targetYaw = (float) Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
		float targetPitch = (float) Math.toDegrees(-Math.atan2(direction.getY(), horizontal));

		float yawGap = wrapDegrees(targetYaw - yaw);
		float pitchGap = targetPitch - pitch;
		if (Math.abs(yawGap) <= deadZone && Math.abs(pitchGap) <= deadZone) return null;

		double part = Math.clamp(speed, 0, 1);
		if (part == 0) return null;
		return new float[] {(float) (yawGap * part), (float) (pitchGap * part)};
	}

	private static float wrapDegrees(float degrees) {
		degrees %= 360;
		if (degrees >= 180) degrees -= 360;
		if (degrees < -180) degrees += 360;
		return degrees;
	}

	/**
	 * @return in degrees, the angle between where the caster looks and the target
	 */
	private static double angleToTarget(LivingEntity caster, LivingEntity target) {
		Location eye = caster.getEyeLocation();
		Vector toTarget = target.getEyeLocation().toVector().subtract(eye.toVector());
		if (toTarget.lengthSquared() < 1.0E-6) return 0;
		return Math.toDegrees(eye.getDirection().angle(toTarget));
	}

	private void stopTask() {
		if (taskId == -1) return;

		MagicScheduler.cancel(taskId);
		taskId = -1;
	}

	/**
	 * Ends every lock, as {@link Reason#TURNED_OFF}, when the load closes.
	 */
	public void turnOff() {
		for (Lock lock : List.copyOf(locks.values())) {
			locks.remove(lock.caster.getUniqueId());
			end(lock, Reason.TURNED_OFF);
		}
		stopTask();
	}

}
