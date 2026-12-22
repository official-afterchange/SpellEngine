package me.afterchange.spellengine.spells.targeted;

import me.afterchange.spellengine.util.SharedResource;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.NumberConversions;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;

import com.destroystokyo.paper.entity.Pathfinder;
import com.destroystokyo.paper.event.entity.EntityPathfindEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.runtime.MagicEvents;

public class PathfindToSpell extends TargetedSpell implements TargetedEntitySpell, TargetedLocationSpell {

	// Shared by every spell of this class: created by the first, disposed of when the last turns off.
	private static final SharedResource<Monitor> MONITOR = new SharedResource<>(Monitor::stop);

	private final ConfigData<Vector> position;

	private final ConfigData<Double> speed;
	private final ConfigData<Double> distanceAllowed;

	private final ConfigData<Boolean> allowInterrupt;
	private final ConfigData<Boolean> forceCasterNavigator;

	private Subspell arriveSpell;

	public PathfindToSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		position = getConfigDataVector("position", null);

		speed = getConfigDataDouble("speed", 1);
		distanceAllowed = getConfigDataDouble("distance-allowed", 1);

		allowInterrupt = getConfigDataBoolean("allow-interrupt", true);
		forceCasterNavigator = getConfigDataBoolean("force-caster-navigator", false);
	}

	@Override
	protected void initialize() {
		super.initialize();

		MONITOR.acquire(Monitor::new);

		arriveSpell = initSubspell(
			getConfigString("spell-on-arrive", null),
			"PathfindToSpell '" + internalName + "' has an invalid 'spell-on-arrive' defined.",
			true
		);
	}

	@Override
	protected void turnOff() {
		super.turnOff();

		MONITOR.release();
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		data = info.spellData();
		if (!(data.target() instanceof Mob mob)) return noTarget(data);

		// No position to go to: nothing to do.
		Vector position = this.position.get(data);
		if (position == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		return setPath(mob, position.toLocation(mob.getWorld()), data);
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		Mob navigator = null;
		Location destination = null;

		if (forceCasterNavigator.get(data)) {
			if (data.caster() instanceof Mob mob) {
				navigator = mob;
				destination = data.target().getLocation();
			}
		} else {
			if (data.target() instanceof Mob mob) {
				// No position to go to: nothing to do.
				Vector position = this.position.get(data);
				if (position == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

				navigator = mob;
				destination = position.toLocation(mob.getWorld());
			}
		}
		if (navigator == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		return setPath(navigator, destination, data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!(data.caster() instanceof Mob navigator))
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		return setPath(navigator, data.location(), data);
	}

	private CastResult setPath(Mob mob, Location destination, SpellData data) {
		Pathfinder.PathResult path = mob.getPathfinder().findPath(destination);
		if (path == null || !path.canReachFinalPoint()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		mob.getPathfinder().moveTo(path, speed.get(data));

		MONITOR.get().track(new MonitorData(
			data,
			mob.getUniqueId(),
			destination,
			NumberConversions.square(distanceAllowed.get(data)),
			allowInterrupt.get(data),
			arriveSpell
		));

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private record MonitorData(
		SpellData spellData,
		UUID target,
		Location destination,
		double distanceAllowedSquared,
		boolean allowInterrupt,
		Subspell arriveSpell
	) {}

	private static class Monitor implements Runnable, Listener {

		private final Map<UUID, MonitorData> mobs = new HashMap<>();

		private int taskId = -1;

		public void track(MonitorData data) {
			mobs.put(data.target(), data);
			start();
		}

		public void start() {
			if (taskId != -1) return;

			MagicEvents.register(this);
			taskId = MagicScheduler.runRepeating(this, 0, 1);
		}

		public void stop() {
			if (taskId == -1) return;

			EntityPathfindEvent.getHandlerList().unregister(this);
			MagicScheduler.cancel(taskId);
			taskId = -1;
		}

		@Override
		public void run() {
			mobs.values().removeIf(Monitor::removeIf);
			if (mobs.isEmpty()) stop();
		}

		private static boolean removeIf(MonitorData data) {
			if (!(Bukkit.getEntity(data.target()) instanceof Mob mob) || !mob.isValid()) return true;

			if (mob.getLocation().distanceSquared(data.destination()) > data.distanceAllowedSquared()) {
				Pathfinder.PathResult path = mob.getPathfinder().getCurrentPath();
				return path == null || !path.canReachFinalPoint();
			}

			mob.getPathfinder().stopPathfinding();
			if (data.arriveSpell() != null) data.arriveSpell().subcast(data.spellData());

			return true;
		}

		@EventHandler(priority = EventPriority.LOWEST)
		private void onPath(EntityPathfindEvent event) {
			if (!(event.getEntity() instanceof Mob mob)) return;

			MonitorData data = mobs.get(mob.getUniqueId());
			if (data == null) return;

			if (data.allowInterrupt()) {
				mobs.remove(data.target());
				return;
			}

			event.setCancelled(true);
		}

	}

}
