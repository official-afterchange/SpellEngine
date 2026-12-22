package me.afterchange.spellengine.spells.targeted;

import java.util.*;

import com.google.common.collect.Multimap;
import com.google.common.collect.LinkedHashMultimap;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class RewindSpell extends TargetedSpell implements TargetedEntitySpell {

	private final Multimap<UUID, Rewinder> entities;

	private final ConfigData<Integer> tickInterval;
	private final ConfigData<Integer> startDuration;
	private final ConfigData<Integer> rewindInterval;
	private final ConfigData<Integer> specialEffectInterval;
	private final ConfigData<Integer> delayedEffectInterval;

	private final ConfigData<Boolean> rewindMana;
	private final ConfigData<Boolean> rewindHealth;
	private final ConfigData<Boolean> allowForceRewind;

	private Subspell rewindSpell;
	private final String rewindSpellName;

	public RewindSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		tickInterval = getConfigDataInt("tick-interval", 4);
		startDuration = getConfigDataInt("start-duration", 200);
		rewindInterval = getConfigDataInt("rewind-interval", 2);
		specialEffectInterval = getConfigDataInt("special-effect-interval", 5);
		delayedEffectInterval = getConfigDataInt("delayed-effect-interval", 5);

		rewindMana = getConfigDataBoolean("rewind-mana", false);
		rewindHealth = getConfigDataBoolean("rewind-health", true);
		allowForceRewind = getConfigDataBoolean("allow-force-rewind", true);

		rewindSpellName = getConfigString("spell-on-rewind", "");

		entities = LinkedHashMultimap.create();
	}

	@Override
	public void initialize() {
		super.initialize();

		rewindSpell = initSubspell(rewindSpellName,
				"RewindSpell '" + internalName + "' has an invalid spell-on-rewind defined!",
				true);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);
		data = info.spellData();

		new Rewinder(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		new Rewinder(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@EventHandler
	public void onSpellCast(SpellCastEvent e) {
		if (e.getSpell() != this) return;

		Collection<Rewinder> rewinders = entities.get(e.getCaster().getUniqueId());
		if (rewinders.isEmpty()) return;

		Iterator<Rewinder> it = rewinders.iterator();
		while (it.hasNext()) {
			Rewinder rewinder = it.next();

			if (rewinder.allowForceRewind) {
				rewinder.rewind(false);
				it.remove();

				e.setCancelled(true);
			}
		}
	}

	public boolean isRewinding(LivingEntity target) {
		for (Rewinder rewinder : new HashSet<>(entities.values()))
			if (rewinder.data.target().equals(target))
				return true;

		return false;
	}

	public void rewindAll(LivingEntity target) {
		for (Rewinder rewinder : new HashSet<>(entities.values()))
			if (rewinder.data.target().equals(target))
				rewinder.rewind(true);
	}

	private class Rewinder implements Runnable {

		private final SpellData data;

		private final int taskId;
		private int counter = 0;

		private final int startMana;
		private final double startHealth;

		private final List<Location> locations;

		private final boolean rewindMana;
		private final boolean rewindHealth;
		private final boolean allowForceRewind;

		private final int startDuration;
		private final int specialEffectInterval;

		private Rewinder(SpellData data) {
			this.locations = new ArrayList<>();
			this.data = data;

			this.startHealth = data.target().getHealth();
			if (services.getSettings().isManaSystemEnabled() && data.target() instanceof Player player) {
				ManaHandler handler = services.getManaHandler();
				if (handler != null) this.startMana = handler.getMana(player);
				else startMana = -1;
			} else startMana = -1;

			rewindMana = RewindSpell.this.rewindMana.get(data);
			rewindHealth = RewindSpell.this.rewindHealth.get(data);
			allowForceRewind = RewindSpell.this.allowForceRewind.get(data);

			int tickInterval = RewindSpell.this.tickInterval.get(data);
			startDuration = RewindSpell.this.startDuration.get(data) / tickInterval;
			specialEffectInterval = RewindSpell.this.specialEffectInterval.get(data);

			this.taskId = MagicScheduler.runRepeating(this, 0, tickInterval);
			// Kept without a caster too (under no unique id): isRewinding and the cleanser must still find it.
			entities.put(key(), this);

			playSpellEffects(data);
		}

		@Override
		public void run() {
			if (!data.target().isValid()) {
				stop();
				return;
			}

			// Save locations
			locations.add(data.target().getLocation());
			// Loop through already saved locations and play effects with special position
			if (specialEffectInterval > 0 && counter % specialEffectInterval == 0)
				locations.forEach(loc -> playSpellEffects(EffectPosition.SPECIAL, loc, data));

			counter++;
			if (counter >= startDuration) rewind(true);
		}

		private void rewind(boolean remove) {
			MagicScheduler.cancel(taskId);
			if (remove) entities.remove(key(), this);
			if (rewindSpell != null) rewindSpell.subcast(data.noTarget());
			new ForceRewinder(data, locations, startHealth, startMana, rewindHealth, rewindMana);
		}

		private void stop() {
			MagicScheduler.cancel(taskId);
			// A rewind that stops (target gone) is no longer in progress.
			entities.remove(key(), this);
		}

		private UUID key() {
			return data.hasCaster() ? data.caster().getUniqueId() : null;
		}

	}

	private class ForceRewinder implements Runnable {

		private final SpellData data;

		private final int taskId;
		private int counter;

		private final int startMana;
		private final double startHealth;

		private final boolean rewindMana;
		private final boolean rewindHealth;

		private Location tempLocation;
		private List<Location> locations;

		private final int delayedEffectInterval;

		private ForceRewinder(SpellData data, List<Location> locations, double startHealth, int startMana, boolean rewindHealth, boolean rewindMana) {
			this.data = data;
			this.locations = locations;
			this.startMana = startMana;
			this.startHealth = startHealth;
			this.rewindMana = rewindMana;
			this.rewindHealth = rewindHealth;

			this.counter = locations.size();

			delayedEffectInterval = RewindSpell.this.delayedEffectInterval.get(data);

			int rewindInterval = RewindSpell.this.rewindInterval.get(data);
			this.taskId = MagicScheduler.runRepeating(this, 0, rewindInterval);
		}

		@Override
		public void run() {
			// Check if the entity is valid and alive
			if (!data.target().isValid()) {
				cancel();
				return;
			}

			if (locations != null && !locations.isEmpty()) tempLocation = locations.get(counter - 1);
			if (tempLocation != null) {
				data.target().teleportAsync(tempLocation);
				// By index: the same location can be in the list more than once.
				locations.remove(counter - 1);
				if (delayedEffectInterval > 0 && counter % delayedEffectInterval == 0)
					locations.forEach(loc -> playSpellEffects(EffectPosition.DELAYED, loc, data));
			}

			counter--;
			if (counter <= 0) stop();
		}

		private void stop() {
			MagicScheduler.cancel(taskId);
			if (rewindHealth) data.target().setHealth(startHealth);
			if (rewindMana && services.getSettings().isManaSystemEnabled() && startMana > -1 && data.target() instanceof Player player) {
				ManaHandler handler = services.getManaHandler();
				if (handler != null) handler.setMana(player, startMana, ManaChangeReason.OTHER);
			}
		}

		private void cancel() {
			MagicScheduler.cancel(taskId);
			locations.clear();
			locations = null;
		}

	}

}
