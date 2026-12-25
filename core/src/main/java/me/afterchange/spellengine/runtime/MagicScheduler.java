package me.afterchange.spellengine.runtime;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import me.afterchange.spellengine.SpellEngine;

/**
 * Runs SpellEngine's tasks. With enable-error-logging, an exception thrown by a task is handled by
 * {@link ErrorReporter} (logged once, saved in the errors folder) instead of Bukkit's default output.
 */
public final class MagicScheduler {

	private MagicScheduler() {
	}

	/**
	 * Returned during a {@link DryRun}, which runs no task.
	 */
	private static final BukkitTask NO_TASK = new BukkitTask() {

		@Override
		public int getTaskId() {
			return -1;
		}

		@Override
		public @NotNull Plugin getOwner() {
			return SpellEngine.getInstance();
		}

		@Override
		public boolean isSync() {
			return true;
		}

		@Override
		public boolean isCancelled() {
			return true;
		}

		@Override
		public void cancel() {
		}

	};

	/**
	 * Wraps a task so its exceptions go to the {@link ErrorReporter}, when error logging is on.
	 * @param task the task
	 * @return the task to schedule
	 */
	@NotNull
	public static Runnable guard(@NotNull Runnable task) {
		if (!SpellEngine.services().getSettings().errorLoggingEnabled()) return task;
		return () -> {
			try {
				task.run();
			} catch (Exception e) {
				ErrorReporter.report(e);
			}
		};
	}

	/**
	 * Runs a task on the main thread after a delay.
	 * @return the task id, for {@link #cancel(int)}
	 */
	public static int runLater(@NotNull Runnable task, long delay) {
		if (DryRun.isRunning()) return -1;
		return Bukkit.getScheduler().scheduleSyncDelayedTask(SpellEngine.getInstance(), guard(task), delay);
	}

	/**
	 * Runs a task on the main thread every {@code interval} ticks, after a delay.
	 * @return the task id, for {@link #cancel(int)}
	 */
	public static int runRepeating(@NotNull Runnable task, long delay, long interval) {
		if (DryRun.isRunning()) return -1;
		return Bukkit.getScheduler().scheduleSyncRepeatingTask(SpellEngine.getInstance(), guard(task), delay, interval);
	}

	public static void cancel(int taskId) {
		Bukkit.getScheduler().cancelTask(taskId);
	}

	/**
	 * Runs a task on the main thread on the next tick.
	 */
	@NotNull
	public static BukkitTask run(@NotNull Runnable task) {
		if (DryRun.isRunning()) return NO_TASK;
		return Bukkit.getScheduler().runTask(SpellEngine.getInstance(), guard(task));
	}

	@NotNull
	public static BukkitTask runTaskLater(@NotNull Runnable task, long delay) {
		if (DryRun.isRunning()) return NO_TASK;
		return Bukkit.getScheduler().runTaskLater(SpellEngine.getInstance(), guard(task), delay);
	}

	@NotNull
	public static BukkitTask runTimer(@NotNull Runnable task, long delay, long interval) {
		if (DryRun.isRunning()) return NO_TASK;
		return Bukkit.getScheduler().runTaskTimer(SpellEngine.getInstance(), guard(task), delay, interval);
	}

	@NotNull
	public static BukkitTask runAsync(@NotNull Runnable task) {
		if (DryRun.isRunning()) return NO_TASK;
		return Bukkit.getScheduler().runTaskAsynchronously(SpellEngine.getInstance(), guard(task));
	}

	@NotNull
	public static BukkitTask runTimerAsync(@NotNull Runnable task, long delay, long interval) {
		if (DryRun.isRunning()) return NO_TASK;
		return Bukkit.getScheduler().runTaskTimerAsynchronously(SpellEngine.getInstance(), guard(task), delay, interval);
	}

}
