package me.afterchange.spellengine.util;

import java.util.Set;

import org.bukkit.scheduler.BukkitTask;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.runtime.MagicScheduler;

/**
 * This class represents a spell animation. It facilitates creating a spell effect that happens over a period of time,
 * without having to worry about stopping and starting scheduled tasks.
 *
 * @author nisovin
 *
 */
public abstract class SpellAnimation implements Runnable {

	// The animations of the load this one was made in, stopped when it is unloaded.
	private final Set<SpellAnimation> animations = SpellEngine.services().getAnimations();

	private final boolean async;

	private BukkitTask task;
	private int delay;
	private int interval;
	private int tick;

	/**
	 * Create a new spell animation with the specified interval and no delay. It will not auto start.
	 * @param interval the animation interval, in server ticks (animation speed)
	 */
	public SpellAnimation(int interval) {
		this(0, interval, false, false);
	}

	/**
	 * Create a new spell animation with the specified interval and no delay.
	 * @param interval the animation interval, in server ticks (animation speed)
	 * @param autoStart whether the animation should start immediately upon being created
	 */
	public SpellAnimation(int interval, boolean autoStart) {
		this(0, interval, autoStart, false);
	}

	/**
	 * Create a new spell animation with the specified interval and delay. It will not auto start.
	 * @param delay the delay before the animation begins, in server ticks
	 * @param interval the animation interval, in server ticks (animation speed)
	 */
	public SpellAnimation(int delay, int interval) {
		this(delay, interval, false, false);
	}

	/**
	 * Create a new spell animation with the specified interval and delay.
	 * @param delay the delay before the animation begins, in server ticks
	 * @param interval the animation interval, in server ticks (animation speed)
	 * @param autoStart whether the animation should start immediately upon being created
	 * @param async whether the animation should be off the main thread
	 */
	public SpellAnimation(int delay, int interval, boolean autoStart, boolean async) {
		this.async = async;
		this.delay = delay;
		this.interval = interval;
		this.tick = -1;
		animations.add(this);
		if (autoStart) play();
	}

	/**
	 * Start the spell animation.
	 */
	public void play() {
		if (async) task = MagicScheduler.runTimerAsync(this, delay, interval);
		else task = MagicScheduler.runTimer(this, delay, interval);
	}

	/**
	 * Stop the spell animation.
	 */
	public void stop() {
		stop(true);
	}

	public void stop(boolean removeEntry) {
		// Not started (autoStart false, play() never called): no task to cancel.
		if (task != null) task.cancel();
		if (removeEntry) animations.remove(this);
	}

	/**
	 * This method is called every time the animation ticks (with the interval defined in the constructor).
	 * @param tick the current tick number, starting with 0
	 */
	protected abstract void onTick(int tick);

	@Override
	public final void run() {
		onTick(++tick);
	}

}
