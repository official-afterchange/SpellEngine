package me.afterchange.spellengine.spelleffects.trackers;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitTask;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.spelleffects.SpellEffect.SpellEffectActiveChecker;

/**
 * Tracks an EffectLib effect while a spell is active on an entity.
 * <p>
 * Despite the name, kept for API compatibility, it runs on the main thread: it reads the entity and the buff state,
 * which is only safe there. EffectLib still renders the particles on its own tasks.
 */
public class AsyncEffectTracker implements Runnable {

	protected Entity entity;
	protected BuffSpell buffSpell;
	protected SpellEffect effect;
	protected SpellEffectActiveChecker checker;

	protected SpellData data;

	protected BukkitTask effectTask;

	public AsyncEffectTracker(Entity entity, SpellEffectActiveChecker checker, SpellEffect effect, SpellData data) {
		this.entity = entity;
		this.checker = checker;
		this.effect = effect;
		this.data = data;

		int interval = effect.getEffectInterval().get(data);
		effectTask = Bukkit.getScheduler().runTaskTimer(SpellEngine.getInstance(), this, 0, interval);
	}

	public Entity getEntity() {
		return entity;
	}

	public BuffSpell getBuffSpell() {
		return buffSpell;
	}

	public SpellEffect getEffect() {
		return effect;
	}

	public SpellEffectActiveChecker getChecker() {
		return checker;
	}

	public BukkitTask getEffectTrackerTask() {
		return effectTask;
	}

	public SpellData getData() {
		return data;
	}

	public void setBuffSpell(BuffSpell spell) {
		buffSpell = spell;
	}

	@Override
	public void run() {

	}

	public void stop() {
		effectTask.cancel();
		entity = null;
	}

	public void unregister() {
		if (buffSpell != null) buffSpell.getAsyncEffectTrackers().remove(this);
	}

}
