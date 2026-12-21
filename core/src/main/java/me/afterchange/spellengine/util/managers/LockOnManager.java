package me.afterchange.spellengine.util.managers;

import java.util.*;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;

import io.papermc.paper.entity.LookAnchor;

import me.afterchange.spellengine.runtime.MagicScheduler;

/**
 * The lock-ons of a load: which target each caster has locked, with {@code .targeted.LockOnSpell}. While a caster has
 * a lock, the targeted spells they cast aim at it (see {@code use-lock-on}). Each tick, a lock follows its target with
 * the caster's camera, and breaks when the target is lost.
 */
public class LockOnManager {

	/**
	 * Why a lock ended.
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
	 * @param maxDistance   the lock breaks beyond it
	 * @param loseSightTime in ticks, how long the target can be out of sight; 0 breaks the lock at once
	 * @param duration      in ticks, how long the lock lasts; 0 for no limit
	 * @param cameraFollow  whether the camera of a player caster is turned towards the target each tick
	 * @param onEnd         called when the lock ends, after it was removed
	 */
	public record Settings(double maxDistance, int loseSightTime, int duration, boolean cameraFollow,
						   @NotNull EndHandler onEnd) {
	}

	@FunctionalInterface
	public interface EndHandler {

		void onEnd(@NotNull Lock lock, @NotNull Reason reason);

	}

	public static final class Lock {

		private final LivingEntity caster;
		private final LivingEntity target;
		private final Settings settings;
		private final Object owner;

		private final long start;
		private long outOfSightSince = -1;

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

	}

	private final Map<UUID, Lock> locks = new HashMap<>();

	private long tick;
	private int taskId = -1;

	/**
	 * @return the target the caster has locked, or null
	 */
	public @Nullable LivingEntity getTarget(@Nullable LivingEntity caster) {
		if (caster == null) return null;

		Lock lock = locks.get(caster.getUniqueId());
		return lock == null ? null : lock.target;
	}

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
		lock.settings.onEnd().onEnd(lock, reason);
	}

	private void tick() {
		tick++;

		for (Lock lock : List.copyOf(locks.values())) {
			if (locks.get(lock.caster.getUniqueId()) != lock) continue;

			Reason reason = check(lock);
			if (reason != null) {
				locks.remove(lock.caster.getUniqueId());
				end(lock, reason);
				continue;
			}

			if (lock.settings.cameraFollow() && lock.caster instanceof Player player)
				player.lookAt(lock.target, LookAnchor.EYES, LookAnchor.EYES);
		}
	}

	private @Nullable Reason check(Lock lock) {
		LivingEntity caster = lock.caster, target = lock.target;

		if (!caster.isValid() || caster.isDead()) return Reason.CASTER_LOST;
		if (!target.isValid() || target.isDead()) return Reason.TARGET_LOST;
		if (target instanceof Player player && !player.isOnline()) return Reason.TARGET_LOST;

		if (!caster.getWorld().equals(target.getWorld())) return Reason.TOO_FAR;
		double maxDistance = lock.settings.maxDistance();
		if (maxDistance > 0 && caster.getLocation().distanceSquared(target.getLocation()) > maxDistance * maxDistance)
			return Reason.TOO_FAR;

		int duration = lock.settings.duration();
		if (duration > 0 && tick - lock.start >= duration) return Reason.EXPIRED;

		if (caster.hasLineOfSight(target)) {
			lock.outOfSightSince = -1;
		} else {
			if (lock.outOfSightSince == -1) lock.outOfSightSince = tick;
			if (tick - lock.outOfSightSince >= lock.settings.loseSightTime()) return Reason.OUT_OF_SIGHT;
		}

		return null;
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
