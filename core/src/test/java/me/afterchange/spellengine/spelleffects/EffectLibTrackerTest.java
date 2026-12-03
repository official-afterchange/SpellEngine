package me.afterchange.spellengine.spelleffects;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.Bukkit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spelleffects.trackers.AsyncEffectTracker;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Trackers for the {@code orbiteffectlib} and {@code buffeffectlib} positions read the entity and the buff state on
 * every run, so they must run on the main thread.
 * <p>
 * The real EffectLib trackers cannot be used here: EffectLib cancels its effects through Paper's scheduler, which
 * MockBukkit does not implement. This uses the shared base class, which owns the scheduling.
 */
class EffectLibTrackerTest extends SpellEngineTestBase {

	private PlayerMock target;
	private SpellEffect effect;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-effect-holder:
			    spell-class: ".buff.DummySpell"
			    effects:
			        sound:
			            position: special
			            effect: sound
			            effect-interval: 1
			""");

		Spell spell = spell("test-effect-holder", Spell.class);
		effect = spell.getEffects().get(EffectPosition.SPECIAL).getFirst();
		target = server.addPlayer();
	}

	@Test
	void trackerRunsOnTheMainThread() {
		List<Boolean> primaryThread = new ArrayList<>();
		AsyncEffectTracker tracker = new AsyncEffectTracker(target, _ -> true, effect, new SpellData(target)) {
			@Override
			public void run() {
				primaryThread.add(Bukkit.isPrimaryThread());
			}
		};

		assertTrue(tracker.getEffectTrackerTask().isSync());

		server.getScheduler().performTicks(5);
		tracker.stop();

		assertFalse(primaryThread.isEmpty(), "the tracker never ran");
		assertFalse(primaryThread.contains(false), "the tracker ran off the main thread");
	}

	@Test
	void stoppingCancelsTheTaskAndReleasesTheEntity() {
		List<Integer> runs = new ArrayList<>();
		AsyncEffectTracker tracker = new AsyncEffectTracker(target, _ -> true, effect, new SpellData(target)) {
			@Override
			public void run() {
				assertNotNull(entity, "ran after being stopped");
				runs.add(1);
			}
		};

		server.getScheduler().performTicks(3);
		tracker.stop();
		int runsWhenStopped = runs.size();
		server.getScheduler().performTicks(3);

		assertNull(tracker.getEntity());
		assertTrue(tracker.getEffectTrackerTask().isCancelled());
		assertEquals(runsWhenStopped, runs.size(), "the tracker kept running after being stopped");
	}

}
