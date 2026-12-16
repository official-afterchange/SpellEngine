package me.afterchange.spellengine.spelleffects.effecttypes;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import org.jetbrains.annotations.Nullable;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Display;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.entity.EntityData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * A beam between two points, made of display entities stretched between them: sharper than a line of particles, and
 * it can follow the caster and the target while it lasts.
 */
@Name("beam")
public class BeamEffect extends SpellEffect {

	private static final Set<Beam> beams = new HashSet<>();

	/** Below this distance, a point of the line is considered to be the entity standing there. */
	private static final double SAME_POINT = 0.01;

	private EntityData entityData;

	private ConfigData<Integer> duration;
	private ConfigData<Float> thickness;
	private ConfigData<Boolean> follow;

	private ConfigData<Integer> extendDuration;
	private ConfigData<Integer> fadeDuration;

	private ConfigData<Float> twistSpeed;
	private ConfigData<Integer> strands;
	private ConfigData<Float> strandRadius;

	private ConfigData<Float> pulseAmplitude;
	private ConfigData<Float> pulsePeriod;

	@Override
	protected void loadFromConfig(ConfigurationSection config) {
		ConfigurationSection section = config.getConfigurationSection("entity");
		if (section == null) {
			section = new MemoryConfiguration();
			section.set("entity", "block_display");
			section.set("block", "light_blue_stained_glass");
			section.set("brightness.block", 15);
			section.set("brightness.sky", 15);
		}
		entityData = new EntityData(section);

		duration = ConfigDataUtil.getInteger(config, "duration", 20);
		thickness = ConfigDataUtil.getFloat(config, "thickness", 0.1f);
		follow = ConfigDataUtil.getBoolean(config, "follow", true);

		extendDuration = ConfigDataUtil.getInteger(config, "extend-duration", 0);
		fadeDuration = ConfigDataUtil.getInteger(config, "fade-duration", 0);

		twistSpeed = ConfigDataUtil.getFloat(config, "twist-speed", 0);
		strands = ConfigDataUtil.getInteger(config, "strands", 1);
		strandRadius = ConfigDataUtil.getFloat(config, "strand-radius", 0);

		pulseAmplitude = ConfigDataUtil.getFloat(config, "pulse.amplitude", 0);
		pulsePeriod = ConfigDataUtil.getFloat(config, "pulse.period", 20);
	}

	@Override
	public Runnable playEffect(Location startLoc, Location endLoc, SpellData data) {
		if (startLoc == null || endLoc == null || startLoc.getWorld() != endLoc.getWorld()) return null;

		Location start = startLoc.clone().add(0, getStartLocationHeightOffset().get(data), 0);
		Location end = endLoc.clone().add(0, getEndLocationHeightOffset().get(data), 0);

		double maxDistance = getMaxDistance().get(data);
		if (start.distanceSquared(end) > maxDistance * maxDistance) return null;

		Anchor startAnchor = Anchor.of(start, startLoc, data);
		Anchor endAnchor = Anchor.of(end, endLoc, data);
		if (!follow.get(data)) {
			startAnchor = Anchor.fixed(start);
			endAnchor = Anchor.fixed(end);
		}

		Beam beam = new Beam(this, startAnchor, endAnchor, data);
		if (beam.start(start)) beams.add(beam);

		return null;
	}

	@Override
	public void turnOff() {
		for (Beam beam : new ArrayList<>(beams)) beam.stop();
		beams.clear();
	}

	/**
	 * An end of the beam: a fixed point, or a point that follows an entity.
	 */
	private record Anchor(@Nullable Entity entity, Vector offset) {

		/**
		 * Follows the caster or the target if the line was played from where it stands.
		 * @param point the end of the beam, height offset included
		 * @param linePoint the point the line was played at
		 */
		private static Anchor of(Location point, Location linePoint, SpellData data) {
			for (Entity entity : new Entity[] {data.caster(), data.target()}) {
				if (entity == null || !entity.getWorld().equals(linePoint.getWorld())) continue;

				Location location = entity.getLocation();
				if (location.distanceSquared(linePoint) > SAME_POINT * SAME_POINT) continue;

				return new Anchor(entity, point.toVector().subtract(location.toVector()));
			}

			return fixed(point);
		}

		private static Anchor fixed(Location point) {
			return new Anchor(null, point.toVector());
		}

		/**
		 * @return the point, or {@code null} if the entity it follows is gone
		 */
		@Nullable
		private Vector point() {
			if (entity == null) return offset.clone();
			if (!entity.isValid()) return null;
			return entity.getLocation().toVector().add(offset);
		}

	}

	private static class Beam implements Runnable {

		private final BeamEffect effect;
		private final Anchor startAnchor;
		private final Anchor endAnchor;
		private final SpellData data;

		private final int duration;
		private final float thickness;
		private final int extendDuration;
		private final int fadeDuration;
		private final float twistSpeed;
		private final int strandCount;
		private final float strandRadius;
		private final float pulseAmplitude;
		private final float pulsePeriod;

		private final List<Display> strands = new ArrayList<>();

		private Vector lastStart;
		private Vector lastEnd;

		private int taskId = -1;
		private int ticks;

		private Beam(BeamEffect effect, Anchor startAnchor, Anchor endAnchor, SpellData data) {
			this.effect = effect;
			this.startAnchor = startAnchor;
			this.endAnchor = endAnchor;
			this.data = data;

			duration = Math.max(1, effect.duration.get(data));
			thickness = Math.max(0, effect.thickness.get(data));
			extendDuration = Math.max(0, effect.extendDuration.get(data));
			fadeDuration = Math.max(0, effect.fadeDuration.get(data));
			twistSpeed = effect.twistSpeed.get(data);
			strandCount = Math.max(1, effect.strands.get(data));
			strandRadius = effect.strandRadius.get(data);
			pulseAmplitude = effect.pulseAmplitude.get(data);

			float period = effect.pulsePeriod.get(data);
			pulsePeriod = period <= 0 ? 20 : period;
		}

		/**
		 * Spawns the strands and starts the beam.
		 * @return whether a strand could be spawned
		 */
		private boolean start(Location start) {
			Location spawn = start.clone();
			spawn.setYaw(0);
			spawn.setPitch(0);

			for (int i = 0; i < strandCount; i++) {
				Entity entity = effect.entityData.spawn(spawn, data, null);
				if (entity == null) continue;

				if (!(entity instanceof Display display)) {
					MagicLog.error("The beam effect needs a display entity, such as block_display or item_display.");
					entity.remove();
					continue;
				}

				display.setPersistent(false);
				display.addScoreboardTag(EntityEffect.ENTITY_TAG);
				display.setRotation(0, 0);
				// Smooths the moves of the start point when it follows an entity.
				display.setTeleportDuration(1);
				strands.add(display);
			}

			if (strands.isEmpty()) return false;

			update(true);
			taskId = MagicScheduler.runRepeating(this, 1, 1);
			return true;
		}

		@Override
		public void run() {
			ticks++;
			if (ticks >= duration) {
				stop();
				beams.remove(this);
				return;
			}

			update(false);
		}

		private void update(boolean first) {
			Vector start = startAnchor.point();
			Vector end = endAnchor.point();
			// An entity it followed is gone: the beam stays where it last was.
			if (start == null) start = lastStart;
			if (end == null) end = lastEnd;
			if (start == null || end == null) return;

			boolean startMoved = lastStart != null && !lastStart.equals(start);
			lastStart = start;
			lastEnd = end;

			Vector3f direction = end.clone().subtract(start).toVector3f();
			float length = direction.length();
			if (length < 1e-4f) return;

			float seconds = ticks / 20f;

			float extend = extendDuration > 0 ? Math.min(1, (float) ticks / extendDuration) : 1;

			float size = thickness;
			if (pulseAmplitude != 0) size *= 1 + pulseAmplitude * (float) Math.sin(2 * Math.PI * ticks / pulsePeriod);
			int fadeStart = duration - fadeDuration;
			if (fadeDuration > 0 && ticks > fadeStart) size *= 1 - (float) (ticks - fadeStart) / fadeDuration;
			size = Math.max(0, size);

			for (int i = 0; i < strands.size(); i++) {
				Display display = strands.get(i);
				if (!display.isValid()) continue;

				if (startMoved) {
					Location location = display.getLocation();
					location.set(start.getX(), start.getY(), start.getZ());
					display.teleport(location);
				}

				float angle = twistSpeed * seconds + 360f / strands.size() * i;
				Quaternionf rotation = new Quaternionf()
					.rotationTo(0, 0, 1, direction.x, direction.y, direction.z)
					.rotateZ((float) Math.toRadians(angle));

				// Along the local Z axis, from the start to the end, strandRadius away from the axis.
				Vector3f local = display instanceof BlockDisplay
					? new Vector3f(strandRadius - size / 2, -size / 2, 0)
					: new Vector3f(strandRadius, 0, length * extend / 2);

				Transformation transformation = new Transformation(
					rotation.transform(local),
					rotation,
					new Vector3f(size, size, length * extend),
					new Quaternionf()
				);

				display.setInterpolationDelay(0);
				display.setInterpolationDuration(first ? 0 : 1);
				display.setTransformation(transformation);
			}
		}

		private void stop() {
			if (taskId != -1) MagicScheduler.cancel(taskId);
			strands.forEach(Entity::remove);
			strands.clear();
		}

	}

}
