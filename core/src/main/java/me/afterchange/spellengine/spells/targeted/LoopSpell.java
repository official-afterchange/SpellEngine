package me.afterchange.spellengine.spells.targeted;

import org.bukkit.event.HandlerList;
import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.SharedResource;
import java.util.*;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.LinkedListMultimap;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.castmodifiers.ModifierSet;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.ModifierResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.variables.VariableMod;
import me.afterchange.spellengine.runtime.MagicLog;

public class LoopSpell extends TargetedSpell implements TargetedEntitySpell, TargetedLocationSpell {

	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<DeathListener> DEATH_LISTENER = new SharedResource<>(listener -> HandlerList.unregisterAll(listener));

	// For a loop without an interval and with only-count-on-success: how many tries each iteration gets.
	private static final long MAX_PASSES_PER_ITERATION = 100;

	private final Multimap<UUID, Loop> activeLoops = HashMultimap.create();

	private final ConfigData<Integer> iterations;

	private final ConfigData<Long> delay;
	private final ConfigData<Long> duration;
	private final ConfigData<Long> interval;

	private final ConfigData<Double> yOffset;

	private final ConfigData<Boolean> targeted;
	private final ConfigData<Boolean> pointBlank;
	private final ConfigData<Boolean> stopOnFail;
	private final ConfigData<Boolean> cancelOnDeath;
	private final ConfigData<Boolean> passTargeting;
	private final ConfigData<Boolean> stopOnSuccess;
	private final ConfigData<Boolean> onlyCountOnSuccess;
	private final ConfigData<Boolean> requireEntityTarget;
	private final ConfigData<Boolean> castRandomSpellInstead;
	private final ConfigData<Boolean> skipFirstLoopModifiers;
	private final ConfigData<Boolean> skipFirstVariableModsLoop;
	private final ConfigData<Boolean> skipFirstLoopTargetModifiers;
	private final ConfigData<Boolean> skipFirstLoopLocationModifiers;
	private final ConfigData<Boolean> skipFirstVariableModsTargetLoop;

	private final String strFadeSelf;
	private final String strFadeTarget;

	private Subspell spellOnEnd;
	private final String spellOnEndName;

	private List<Subspell> spells;
	private List<String> spellNames;

	private List<String> varModsLoop;
	private List<String> varModsTargetLoop;

	private Multimap<String, VariableMod> variableModsLoop;
	private Multimap<String, VariableMod> variableModsTargetLoop;

	private List<String> loopModifierStrings;
	private List<String> loopTargetModifierStrings;
	private List<String> loopLocationModifierStrings;

	private ModifierSet loopModifiers;
	private ModifierSet loopTargetModifiers;
	private ModifierSet loopLocationModifiers;

	public LoopSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		iterations = getConfigDataInt("iterations", 0);

		delay = getConfigDataLong("delay", 0);
		duration = getConfigDataLong("duration", 0);
		interval = getConfigDataLong("interval", 20);

		yOffset = getConfigDataDouble("y-offset", 0);

		targeted = getConfigDataBoolean("targeted", true);
		pointBlank = getConfigDataBoolean("point-blank", false);
		stopOnFail = getConfigDataBoolean("stop-on-fail", false);
		passTargeting = getConfigDataBoolean("pass-targeting", true);
		cancelOnDeath = getConfigDataBoolean("cancel-on-death", false);
		stopOnSuccess = getConfigDataBoolean("stop-on-success", false);
		onlyCountOnSuccess = getConfigDataBoolean("only-count-on-success", false);
		requireEntityTarget = getConfigDataBoolean("require-entity-target", false);
		castRandomSpellInstead = getConfigDataBoolean("cast-random-spell-instead", false);

		ConfigData<Boolean> skipFirst = getConfigDataBoolean("skip-first", false);
		skipFirstLoopModifiers = getConfigDataBoolean("skip-first-loop-modifiers", skipFirst);
		skipFirstVariableModsLoop = getConfigDataBoolean("skip-first-variable-mods-loop", skipFirst);
		skipFirstLoopTargetModifiers = getConfigDataBoolean("skip-first-loop-target-modifiers", skipFirst);
		skipFirstLoopLocationModifiers = getConfigDataBoolean("skip-first-loop-location-modifiers", skipFirst);
		skipFirstVariableModsTargetLoop = getConfigDataBoolean("skip-first-variable-mods-target-loop", skipFirst);

		strFadeSelf = getConfigString("str-fade-self", "");
		strFadeTarget = getConfigString("str-fade-target", "");
		spellOnEndName = getConfigString("spell-on-end", "");

		spellNames = getConfigStringList("spells", null);
		varModsLoop = getConfigStringList("variable-mods-loop", null);
		varModsTargetLoop = getConfigStringList("variable-mods-target-loop", null);
		loopModifierStrings = getConfigStringList("loop-modifiers", null);
		loopTargetModifierStrings = getConfigStringList("loop-target-modifiers", null);
		loopLocationModifierStrings = getConfigStringList("loop-location-modifiers", null);
	}

	@Override
	public void initialize() {
		super.initialize();

		DEATH_LISTENER.acquire(() -> {
			DeathListener listener = new DeathListener();
			registerEvents(listener);
			return listener;
		});

		spellOnEnd = initSubspell(spellOnEndName,
				"LoopSpell '" + internalName + "' has an invalid spell-on-end '" + spellOnEndName + "' defined!",
				true);

		if (spellNames != null && !spellNames.isEmpty()) {
			spells = new ArrayList<>();

			Subspell spell;
			for (String spellName : spellNames) {
				spell = initSubspell(spellName,
						"LoopSpell '" + internalName + "' has an invalid spell '" + spellName + "' defined!");
				if (spell == null) continue;

				spells.add(spell);
			}

			if (spells.isEmpty()) spells = null;
		}
		spellNames = null;
	}

	@Override
	protected void initializeVariables() {
		super.initializeVariables();

		if (varModsLoop != null && !varModsLoop.isEmpty()) {
			variableModsLoop = LinkedListMultimap.create();

			for (String s : varModsLoop) {
				try {
					String[] data = s.split(" ", 2);
					variableModsLoop.put(data[0], new VariableMod(data[1]));
				} catch (Exception e) {
					MagicLog.error("Invalid variable-mods-loop option for spell '" + internalName + "': " + s);
				}
			}

			if (variableModsLoop.isEmpty()) variableModsLoop = null;
		}

		if (varModsTargetLoop != null && !varModsTargetLoop.isEmpty()) {
			variableModsTargetLoop = LinkedListMultimap.create();

			for (String s : varModsTargetLoop) {
				try {
					String[] data = s.split(" ", 2);
					variableModsTargetLoop.put(data[0], new VariableMod(data[1]));
				} catch (Exception e) {
					MagicLog.error("Invalid variable-mods-target-loop option for spell '" + internalName + "': " + s);
				}
			}

			if (variableModsTargetLoop.isEmpty()) variableModsTargetLoop = null;
		}

		varModsLoop = null;
		varModsTargetLoop = null;
	}

	@Override
	protected void initializeModifiers() {
		super.initializeModifiers();

		if (loopModifierStrings != null && !loopModifierStrings.isEmpty())
			loopModifiers = new ModifierSet(loopModifierStrings, this);

		if (loopTargetModifierStrings != null && !loopTargetModifierStrings.isEmpty())
			loopTargetModifiers = new ModifierSet(loopTargetModifierStrings, this);

		if (loopLocationModifierStrings != null && !loopLocationModifierStrings.isEmpty())
			loopLocationModifiers = new ModifierSet(loopLocationModifierStrings, this);

		loopModifierStrings = null;
		loopTargetModifierStrings = null;
		loopLocationModifierStrings = null;
	}

	@Override
	public CastResult cast(SpellData data) {
		if (targeted.get(data)) {
			if (requireEntityTarget.get(data)) {
				TargetInfo<LivingEntity> info = getTargetedEntity(data);
				if (info.noTarget()) return noTarget(info);
				data = info.spellData();
			} else {
				if (pointBlank.get(data)) {
					SpellTargetLocationEvent targetEvent = new SpellTargetLocationEvent(this, data, data.caster().getLocation());
					if (!targetEvent.callEvent()) return noTarget(targetEvent);
					data = targetEvent.getSpellData();
				} else {
					TargetInfo<Location> info = getTargetedBlockLocation(data, 0.5, 0.5, 0.5);
					if (info.noTarget()) return noTarget(info);
					data = info.spellData();
				}

				data = data.location(data.location().add(0, yOffset.get(data), 0));
			}
		}

		return initLoop(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		data = data.location(data.location().add(0, yOffset.get(data), 0));
		return initLoop(data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		return initLoop(data);
	}

	private CastResult initLoop(SpellData data) {
		Loop loop = new Loop(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public Multimap<UUID, Loop> getActiveLoops() {
		return activeLoops;
	}

	public boolean isActive(LivingEntity entity) {
		return activeLoops.containsKey(entity.getUniqueId());
	}

	public void cancelLoops(LivingEntity entity) {
		Collection<Loop> loops = activeLoops.removeAll(entity.getUniqueId());
		loops.forEach(l -> l.cancel(false));
	}

	public void cancelLoops(UUID uuid) {
		Collection<Loop> loops = activeLoops.removeAll(uuid);
		loops.forEach(l -> l.cancel(false));
	}

	@Override
	protected void turnOff() {
		DEATH_LISTENER.release();

		activeLoops.forEach((target, loop) -> loop.cancel(false));
		activeLoops.clear();
	}

	public class Loop implements Runnable {

		private SpellData data;

		private final boolean stopOnFail;
		private final boolean cancelOnDeath;
		private final boolean passTargeting;
		private final boolean stopOnSuccess;
		private final boolean onlyCountOnSuccess;
		private final boolean castRandomSpellInstead;
		private final boolean skipFirstLoopModifiers;
		private final boolean skipFirstVariableModsLoop;
		private final boolean skipFirstLoopTargetModifiers;
		private final boolean skipFirstLoopLocationModifiers;
		private final boolean skipFirstVariableModsTargetLoop;

		private final int taskId;
		private final long iterations;
		// The key of this loop in activeLoops, kept: the modifiers can change the target of data.
		private final UUID loopKey;

		private long count;
		private boolean cancelled;
		private boolean firstIteration;

		private Loop(SpellData data) {
			this.data = data;

			iterations = LoopSpell.this.iterations.get(data);

			stopOnFail = LoopSpell.this.stopOnFail.get(data);
			cancelOnDeath = LoopSpell.this.cancelOnDeath.get(data);
			passTargeting = LoopSpell.this.passTargeting.get(data);
			stopOnSuccess = LoopSpell.this.stopOnSuccess.get(data);
			onlyCountOnSuccess = LoopSpell.this.onlyCountOnSuccess.get(data);
			castRandomSpellInstead = LoopSpell.this.castRandomSpellInstead.get(data);
			skipFirstLoopModifiers = LoopSpell.this.skipFirstLoopModifiers.get(data);
			skipFirstVariableModsLoop = LoopSpell.this.skipFirstVariableModsLoop.get(data);
			skipFirstLoopTargetModifiers = LoopSpell.this.skipFirstLoopTargetModifiers.get(data);
			skipFirstLoopLocationModifiers = LoopSpell.this.skipFirstLoopLocationModifiers.get(data);
			skipFirstVariableModsTargetLoop = LoopSpell.this.skipFirstVariableModsTargetLoop.get(data);

			long interval = LoopSpell.this.interval.get(data);
			long delay = LoopSpell.this.delay.get(data);

			firstIteration = true;

			if (data.hasTarget()) loopKey = data.target().getUniqueId();
			else if (data.hasCaster()) loopKey = data.caster().getUniqueId();
			else loopKey = null;
			activeLoops.put(loopKey, this);

			if (interval <= 0) {
				taskId = -1;

				if (iterations <= 0) {
					cancel();
					return;
				}

				if (delay <= 0) {
					runAll();
					return;
				}

				MagicScheduler.runLater(this::runAll, delay);

				return;
			}

			taskId = MagicScheduler.runRepeating(this, delay, interval);

			long duration = LoopSpell.this.duration.get(data);
			if (duration > 0) MagicScheduler.runLater(this::cancel, duration);
		}

		/**
		 * Runs every iteration at once, for a loop without an interval. The passes are bounded: with
		 * only-count-on-success, sub-spells that always fail would otherwise freeze the server.
		 */
		private void runAll() {
			long maxPasses = onlyCountOnSuccess ? (iterations > Long.MAX_VALUE / MAX_PASSES_PER_ITERATION ? Long.MAX_VALUE : iterations * MAX_PASSES_PER_ITERATION) : iterations;

			long passes = 0;
			while (!cancelled) {
				run();
				if (++passes >= maxPasses) cancel();
			}
		}

		@Override
		public void run() {
			LivingEntity loopingEntity = data.hasTarget() ? data.target() : data.hasCaster() ? data.caster() : null;
			if (loopingEntity != null && !loopingEntity.isValid()) {
				// A dead entity never comes back. One in an unloaded chunk can, but a loop without an interval
				// cannot wait for it: it would run again and again in the same tick.
				if (loopingEntity instanceof Player || loopingEntity.isDead() || taskId == -1) cancel();
				return;
			}

			if (variableModsLoop != null && (!skipFirstVariableModsLoop || !firstIteration) && data.caster() instanceof Player playerCaster) {
				VariableManager variableManager = services.getVariableManager();

				for (Map.Entry<String, VariableMod> entry : variableModsLoop.entries()) {
					VariableMod mod = entry.getValue();
					if (mod == null) continue;

					variableManager.processVariableMods(entry.getKey(), mod, playerCaster, data);
				}
			}

			if (variableModsTargetLoop != null && (!skipFirstVariableModsTargetLoop || !firstIteration) && data.target() instanceof Player playerTarget) {
				VariableManager variableManager = services.getVariableManager();

				for (Map.Entry<String, VariableMod> entry : variableModsTargetLoop.entries()) {
					VariableMod mod = entry.getValue();
					if (mod == null) continue;

					variableManager.processVariableMods(entry.getKey(), mod, playerTarget, data);
				}
			}

			if (data.hasCaster() && loopModifiers != null && (!skipFirstLoopModifiers || !firstIteration)) {
				ModifierResult result = loopModifiers.apply(data.caster(), data);
				data = result.data();

				if (!result.check()) {
					cancel();
					return;
				}
			}

			if (data.hasCaster() && data.hasTarget() && loopTargetModifiers != null && (!skipFirstLoopTargetModifiers || !firstIteration)) {
				ModifierResult result = loopTargetModifiers.apply(data.caster(), data.target(), data);
				data = result.data();

				if (!result.check()) {
					cancel();
					return;
				}
			}

			if (data.hasCaster() && data.hasLocation() && loopLocationModifiers != null && (!skipFirstLoopLocationModifiers || !firstIteration)) {
				ModifierResult result = loopLocationModifiers.apply(data.caster(), data.location(), data);
				data = result.data();

				if (!result.check()) {
					cancel();
					return;
				}
			}

			firstIteration = false;

			boolean activated = false;
			if (spells != null) {
				if (castRandomSpellInstead) {
					Subspell spell = spells.get(random.nextInt(spells.size()));
					activated = cast(spell);

					if (cancelled) return;
				} else {
					for (Subspell spell : spells) {
						activated |= cast(spell);
						if (cancelled) return;
					}
				}
			} else activated = true;

			playSpellEffects(data);

			if (iterations > 0 && (activated || !onlyCountOnSuccess) && ++count >= iterations) cancel();
		}

		private boolean cast(Subspell spell) {
			boolean success = spell.subcast(data, passTargeting).success();
			if (stopOnSuccess && success || stopOnFail && !success) cancel();

			return success;
		}

		public LoopSpell getSpell() {
			return LoopSpell.this;
		}

		public LivingEntity getCaster() {
			return data.caster();
		}

		private void cancel() {
			cancel(true);
		}

		private void cancel(boolean remove) {
			if (cancelled) return;

			cancelled = true;

			MagicScheduler.cancel(taskId);

			if (remove) activeLoops.remove(loopKey, this);

			if (data.hasTarget()) playSpellEffects(EffectPosition.DELAYED, data.target(), data);
			else if (data.hasLocation()) playSpellEffects(EffectPosition.DELAYED, data.location(), data);
			else if (data.hasCaster()) playSpellEffects(EffectPosition.DELAYED, data.caster(), data);

			sendMessage(strFadeSelf, data.caster(), data);
			sendMessage(strFadeTarget, data.target(), data);

			if (spellOnEnd != null) spellOnEnd.subcast(data);
		}

	}

	private static class DeathListener implements Listener {

		@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
		public void onDeath(PlayerDeathEvent event) {
			UUID uuid = event.getEntity().getUniqueId();

			for (Spell spell : SpellEngine.services().getSpellRegistry().getSpellsOrdered()) {
				if (!(spell instanceof LoopSpell loopSpell)) continue;

				Collection<Loop> loops = loopSpell.getActiveLoops().get(uuid);
				loops.removeIf(loop -> {
					if (!loop.cancelOnDeath) return false;
					loop.cancel(false);
					return true;
				});
			}
		}

	}

}
