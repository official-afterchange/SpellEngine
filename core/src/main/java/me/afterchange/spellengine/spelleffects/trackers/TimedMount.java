package me.afterchange.spellengine.spelleffects.trackers;

import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

import org.bukkit.entity.Entity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spelleffects.SpellEffect;

/**
 * An effect played with {@code mount-entity: true} on another position than {@code buff}, such as {@code caster} or
 * {@code target}: its entities ride that entity for {@code mount.duration} ticks, then disappear.
 */
public class TimedMount implements Runnable {

	private static final Set<TimedMount> active = new HashSet<>();

	private final Entity target;
	private final SpellData data;
	private final MountedEffectEntities mounted;

	private final int taskId;

	private long elapsed;

	private TimedMount(SpellEffect effect, Entity target, SpellData data) {
		this.target = target;
		this.data = data;

		mounted = new MountedEffectEntities(effect, data);
		taskId = MagicScheduler.runRepeating(this, 0, mounted.interval());
	}

	public static void start(SpellEffect effect, Entity target, SpellData data) {
		active.add(new TimedMount(effect, target, data));
	}

	@Override
	public void run() {
		if (!target.isValid()) {
			// Dead, logged out or removed: nothing to disappear on.
			mounted.remove();
			stop();
			return;
		}

		if (elapsed >= mounted.duration()) {
			mounted.end(target);
			stop();
			return;
		}

		mounted.update(target, data);
		elapsed += mounted.interval();
	}

	private void stop() {
		MagicScheduler.cancel(taskId);
		active.remove(this);
	}

	/**
	 * Removes every timed mount at once. Called when SpellEngine unloads.
	 */
	public static void removeAll() {
		for (TimedMount mount : new ArrayList<>(active)) {
			mount.mounted.remove();
			mount.stop();
		}
	}

}
