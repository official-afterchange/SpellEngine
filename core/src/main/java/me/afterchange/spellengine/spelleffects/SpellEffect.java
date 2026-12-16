package me.afterchange.spellengine.spelleffects;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.ConfigurationSection;

import de.slikey.effectlib.Effect;

import org.jetbrains.annotations.Nullable;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.castmodifiers.ModifierSet;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.spelleffects.trackers.BuffTracker;
import me.afterchange.spellengine.spelleffects.trackers.OrbitTracker;
import me.afterchange.spellengine.spelleffects.trackers.MountAnimation;
import me.afterchange.spellengine.spelleffects.trackers.BuffEffectlibTracker;
import me.afterchange.spellengine.spelleffects.trackers.OrbitEffectlibTracker;
import me.afterchange.spellengine.ModifierResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.util.entity.DelayableEntity;
import me.afterchange.spellengine.util.world.Angle;
import me.afterchange.spellengine.util.world.LocationUtil;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineServices;

/**
 * Annotations:
 * <ul>
 *     <li>{@link Name} (required): Holds the configuration name of the spell effect.</li>
 *     <li>{@link DependsOn} (optional): Requires listed plugins to be enabled before this spell effect is created.</li>
 * </ul>
 */
public abstract class SpellEffect {

	// The services of the load this spell effect was made in: options, spells, spellbooks and managers.
	protected final SpellEngineServices services = SpellEngine.services();

	protected final Random random = ThreadLocalRandom.current();

	private ConfigData<Integer> delay;

	private ConfigData<Double> chance;
	private ConfigData<Double> zOffset;
	private ConfigData<Double> heightOffset;
	private ConfigData<Double> forwardOffset;

	private ConfigData<Vector> offset;
	private ConfigData<Vector> relativeOffset;

	private ConfigData<Angle> yaw;
	private ConfigData<Angle> pitch;

	// for line
	private ConfigData<Double> maxDistance;
	private ConfigData<Double> distanceBetween;
	private ConfigData<Double> endLocationHeightOffset;
	private ConfigData<Double> startLocationHeightOffset;

	// for buff/orbit
	private ConfigData<Float> orbitXAxis;
	private ConfigData<Float> orbitYAxis;
	private ConfigData<Float> orbitZAxis;
	private ConfigData<Float> orbitRadius;
	private ConfigData<Float> orbitYOffset;
	private ConfigData<Float> horizOffset;
	private ConfigData<Float> horizExpandRadius;
	private ConfigData<Float> vertExpandRadius;
	private ConfigData<Float> secondsPerRevolution;

	private ConfigData<Boolean> dragEntity;
	private ConfigData<Boolean> mountEntity;
	private MountAnimation mountAnimation;

	private ConfigData<Integer> horizExpandDelay;
	private ConfigData<Integer> vertExpandDelay;
	private ConfigData<Integer> effectInterval;

	private ConfigData<Boolean> counterClockwise;

	private List<String> modifiersList;
	private List<String> casterModifiersList;
	private List<String> targetModifiersList;
	private List<String> locationModifiersList;

	private ModifierSet modifiers;
	private ModifierSet casterModifiers;
	private ModifierSet targetModifiers;
	private ModifierSet locationModifiers;

	public final void loadFromConfiguration(ConfigurationSection config) {
		delay = ConfigDataUtil.getInteger(config, "delay", 0);
		chance = ConfigDataUtil.getDouble(config, "chance", -1);
		zOffset = ConfigDataUtil.getDouble(config, "z-offset", 0);
		heightOffset = ConfigDataUtil.getDouble(config, "height-offset", 0);
		forwardOffset = ConfigDataUtil.getDouble(config, "forward-offset", 0);

		offset = ConfigDataUtil.getVector(config, "offset", new Vector());
		relativeOffset = ConfigDataUtil.getVector(config, "relative-offset", new Vector());

		yaw = ConfigDataUtil.getAngle(config, "yaw", Angle.DEFAULT);
		pitch = ConfigDataUtil.getAngle(config, "pitch", Angle.DEFAULT);

		maxDistance = ConfigDataUtil.getDouble(config, "max-distance", 100);
		distanceBetween = ConfigDataUtil.getDouble(config, "distance-between", 1);
		endLocationHeightOffset = ConfigDataUtil.getDouble(config, "end-location-height-offset", 0);
		startLocationHeightOffset = ConfigDataUtil.getDouble(config, "start-location-height-offset", 0);

		String path = "orbit-";
		orbitXAxis = ConfigDataUtil.getFloat(config, path + "x-axis", 0F);
		orbitYAxis = ConfigDataUtil.getFloat(config, path + "y-axis", 0F);
		orbitZAxis = ConfigDataUtil.getFloat(config, path + "z-axis", 0F);
		orbitRadius = ConfigDataUtil.getFloat(config, path + "radius", 1F);
		orbitYOffset = ConfigDataUtil.getFloat(config, path + "y-offset", 0F);
		horizOffset = ConfigDataUtil.getFloat(config, path + "horiz-offset", 0F);
		horizExpandRadius = ConfigDataUtil.getFloat(config, path + "horiz-expand-radius", 0);
		vertExpandRadius = ConfigDataUtil.getFloat(config, path + "vert-expand-radius", 0);
		secondsPerRevolution = ConfigDataUtil.getFloat(config, path + "seconds-per-revolution", 3);

		horizExpandDelay = ConfigDataUtil.getInteger(config, path + "horiz-expand-delay", 0);
		vertExpandDelay = ConfigDataUtil.getInteger(config, path + "vert-expand-delay", 0);
		effectInterval = ConfigDataUtil.getInteger(config, "effect-interval", TimeUtil.TICKS_PER_SECOND);

		dragEntity = ConfigDataUtil.getBoolean(config, "drag-entity", false);
		mountEntity = ConfigDataUtil.getBoolean(config, "mount-entity", false);

		ConfigurationSection mountSection = config.getConfigurationSection("mount");
		mountAnimation = new MountAnimation(mountSection == null ? new MemoryConfiguration() : mountSection);

		counterClockwise = ConfigDataUtil.getBoolean(config, path + "counter-clockwise", false);

		modifiersList = config.getStringList("modifiers");
		casterModifiersList = config.getStringList("caster-modifiers");
		targetModifiersList = config.getStringList("target-modifiers");
		locationModifiersList = config.getStringList("location-modifiers");

		loadFromConfig(config);
	}

	public void initializeModifiers(Spell spell) {
		if (modifiersList != null) {
			modifiers = new ModifierSet(modifiersList, spell);
			modifiersList = null;
		}

		if (casterModifiersList != null) {
			casterModifiers = new ModifierSet(casterModifiersList, spell);
			casterModifiersList = null;
		}

		if (targetModifiersList != null) {
			targetModifiers = new ModifierSet(targetModifiersList, spell);
			targetModifiersList = null;
		}

		if (locationModifiersList != null) {
			locationModifiers = new ModifierSet(locationModifiersList, spell);
			locationModifiersList = null;
		}
	}

	protected ModifierResult checkModifiers(SpellData data) {
		ModifierResult result = null;
		if (casterModifiers != null && data.caster() != null) {
			result = casterModifiers.apply(data.caster(), data);
			if (!result.check()) return result;
		}

		if (targetModifiers != null && data.caster() != null && data.target() != null) {
			if (result != null) data = result.data();
			return targetModifiers.apply(data.caster(), data.target(), data);
		}

		return result == null ? new ModifierResult(data, true) : result;
	}

	protected ModifierResult checkModifiers(SpellData data, Location location) {
		if (data == null) return new ModifierResult(null, true);

		ModifierResult result = null;
		if (casterModifiers != null) {
			result = casterModifiers.apply(data.caster(), data);
			if (!result.check()) return result;
		}

		if (targetModifiers != null && data.caster() != null && data.target() != null) {
			if (result != null) data = result.data();

			result = targetModifiers.apply(data.caster(), data.target(), data);
			if (!result.check()) return result;
		}

		if (locationModifiers != null && data.caster() != null) {
			if (result != null) data = result.data();
			return locationModifiers.apply(data.caster(), location, data);
		}

		return result == null ? new ModifierResult(data, true) : result;
	}

	protected abstract void loadFromConfig(ConfigurationSection config);

	public Location applyOffsets(Location loc) {
		return applyOffsets(loc, SpellData.NULL);
	}

	public Location applyOffsets(Location loc, SpellData data) {
		return applyOffsets(loc, offset.get(data), relativeOffset.get(data), zOffset.get(data), heightOffset.get(data), forwardOffset.get(data), yaw.get(data), pitch.get(data));
	}

	public Location applyOffsets(Location loc, Vector offset, Vector relativeOffset) {
		return applyOffsets(loc, offset, relativeOffset, 0, 0, 0, Angle.DEFAULT, Angle.DEFAULT);
	}

	public Location applyOffsets(Location loc, Vector offset, Vector relativeOffset, double zOffset, double heightOffset, double forwardOffset, Angle yaw, Angle pitch) {
		loc.add(offset);
		loc.add(0, heightOffset, 0);

		relativeOffset.setZ(relativeOffset.getZ() + zOffset);
		if (!relativeOffset.isZero()) LocationUtil.applyRelativeOffset(loc, relativeOffset);

		if (forwardOffset != 0) {
			Vector forward = LocationUtil.getDirection(loc.getYaw(), 0);
			loc.add(forward.multiply(forwardOffset));
		}

		loc.setYaw(yaw.apply(loc.getYaw()));
		loc.setPitch(pitch.apply(loc.getPitch()));

		return loc;
	}

	/**
	 * Plays an effect on the specified entity.
	 *
	 * @param entity the entity to play the effect on
	 * @param data   the spell data of the casting spell
	 */
	public Runnable playEffect(final Entity entity, SpellData data) {
		double chance = this.chance.get(data);
		if (chance > 0 && chance < 1 && random.nextDouble() > chance) return null;

		ModifierResult result = checkModifiers(data);
		if (!result.check()) return null;
		data = result.data();

		if (modifiers != null && entity instanceof LivingEntity le) {
			result = modifiers.apply(le, data);
			if (!result.check()) return null;
			data = result.data();
		}

		int delay = this.delay.get(data);
		if (delay <= 0) return playEffectEntity(entity, data);

		SpellData finalData = data;
		MagicScheduler.runLater(() -> playEffectEntity(entity, finalData), delay);

		return null;
	}

	protected Runnable playEffectEntity(Entity entity, SpellData data) {
		return playEffectLocationReal(entity == null ? null : entity.getLocation(), data);
	}

	/**
	 * Plays an effect at the specified location.
	 *
	 * @param location location to play the effect at
	 * @param data     the spell data of the casting spell
	 */
	public final Runnable playEffect(final Location location, SpellData data) {
		double chance = this.chance.get(data);
		if (chance > 0 && chance < 1 && random.nextDouble() > chance) return null;

		ModifierResult result = checkModifiers(data, location);
		if (!result.check()) return null;
		data = result.data();

		int delay = this.delay.get(data);
		if (delay <= 0) return playEffectLocationReal(location, data);

		SpellData finalData = data;
		MagicScheduler.runLater(() -> playEffectLocationReal(location, finalData), delay);

		return null;
	}

	public final Effect playEffectLib(final Location location, SpellData data) {
		double chance = this.chance.get(data);
		if (chance > 0 && chance < 1 && random.nextDouble() > chance) return null;

		ModifierResult result = checkModifiers(data, location);
		if (!result.check()) return null;
		data = result.data();

		int delay = this.delay.get(data);
		if (delay <= 0) return playEffectLibLocationReal(location, data);

		SpellData finalData = data;
		MagicScheduler.runLater(() -> playEffectLibLocationReal(location, finalData), delay);

		return null;
	}

	@Nullable
	public final DelayableEntity<Entity> playEntityEffect(final Location location, SpellData data) {
		double chance = this.chance.get(data);
		if (chance > 0 && chance < 1 && random.nextDouble() > chance) return null;

		ModifierResult result = checkModifiers(data, location);
		if (!result.check()) return null;

		SpellData finalData = result.data();
		return new DelayableEntity<>(loc -> playEntityEffectLocationReal(loc, finalData), location, delay.get(finalData));
	}

	private Runnable playEffectLocationReal(Location location, SpellData data) {
		if (location == null) return playEffectLocation(null, data);
		Location loc = location.clone();
		applyOffsets(loc, data);
		return playEffectLocation(loc, data);
	}

	private Effect playEffectLibLocationReal(Location location, SpellData data) {
		if (location == null) return playEffectLibLocation(null, data);
		Location loc = location.clone();
		applyOffsets(loc, data);
		return playEffectLibLocation(loc, data);
	}

	private Entity playEntityEffectLocationReal(Location location, SpellData data) {
		if (location == null) return playEntityEffectLocation(null, data);
		Location loc = location.clone();
		applyOffsets(loc, data);
		return playEntityEffectLocation(loc, data);
	}

	protected Runnable playEffectLocation(Location location, SpellData data) {
		//expect to be overridden
		return null;
	}

	protected Effect playEffectLibLocation(Location location, SpellData data) {
		//expect to be overridden
		return null;
	}

	protected Entity playEntityEffectLocation(Location location, SpellData data) {
		//expect to be overridden
		return null;
	}

	public void playTrackingLinePatterns(Location origin, Location target, Entity originEntity, Entity targetEntity, SpellData data) {
		// no op, effects should override this with their own behavior
	}

	/**
	 * Plays an effect between two locations (such as a smoke trail type effect).
	 *
	 * @param startLoc the starting location
	 * @param endLoc the ending location
	 */
	public Runnable playEffect(Location startLoc, Location endLoc, SpellData data) {
		double maxDistanceSquared = maxDistance.get(data);
		maxDistanceSquared *= maxDistanceSquared;

		Location start = startLoc.clone().add(0, startLocationHeightOffset.get(data), 0);
		Location end = endLoc.clone().add(0, endLocationHeightOffset.get(data), 0);

		double distanceBetween = this.distanceBetween.get(data);
		int c = (int) Math.ceil(start.distance(end) / distanceBetween) - 1;
		if (c <= 0) return null;

		Vector v = end.toVector().subtract(start.toVector()).normalize().multiply(distanceBetween);
		Location l = start.clone();

		double heightOffset = this.heightOffset.get(data);
		if (heightOffset != 0) l.setY(l.getY() + heightOffset);

		for (int i = 0; i < c; i++) {
			l.add(v);
			if (startLoc.distanceSquared(l) > maxDistanceSquared) return null;

			l.setDirection(v);
			playEffect(l, data);
		}

		return null;
	}

	public BuffEffectlibTracker playEffectlibEffectWhileActiveOnEntity(final Entity entity, final SpellEffectActiveChecker checker, SpellData data) {
		return new BuffEffectlibTracker(entity, checker, this, data);
	}

	public OrbitEffectlibTracker playEffectlibEffectWhileActiveOrbit(final Entity entity, final SpellEffectActiveChecker checker, SpellData data) {
		return new OrbitEffectlibTracker(entity, checker, this, data);
	}

	public BuffTracker playEffectWhileActiveOnEntity(final Entity entity, final SpellEffectActiveChecker checker, SpellData data) {
		return new BuffTracker(entity, checker, this, data);
	}

	public OrbitTracker playEffectWhileActiveOrbit(final Entity entity, final SpellEffectActiveChecker checker, final SpellData data) {
		return new OrbitTracker(entity, checker, this, data);
	}

	// override if you need to do additional stuff when disabling spell effects
	public void turnOff() {

	}

	@FunctionalInterface
	public interface SpellEffectActiveChecker {
		boolean isActive(Entity entity);
	}

	public ConfigData<Integer> getDelay() {
		return delay;
	}

	public ConfigData<Double> getChance() {
		return chance;
	}

	public ConfigData<Double> getZOffset() {
		return zOffset;
	}

	public ConfigData<Double> getHeightOffset() {
		return heightOffset;
	}

	public ConfigData<Double> getForwardOffset() {
		return forwardOffset;
	}

	public ConfigData<Vector> getOffset() {
		return offset;
	}

	public ConfigData<Vector> getRelativeOffset() {
		return relativeOffset;
	}

	public ConfigData<Double> getMaxDistance() {
		return maxDistance;
	}

	public ConfigData<Double> getDistanceBetween() {
		return distanceBetween;
	}

	public ConfigData<Double> getStartLocationHeightOffset() {
		return startLocationHeightOffset;
	}

	public ConfigData<Double> getEndLocationHeightOffset() {
		return endLocationHeightOffset;
	}

	public ConfigData<Float> getOrbitXAxis() {
		return orbitXAxis;
	}

	public ConfigData<Float> getOrbitYAxis() {
		return orbitYAxis;
	}

	public ConfigData<Float> getOrbitZAxis() {
		return orbitZAxis;
	}

	public ConfigData<Float> getOrbitRadius() {
		return orbitRadius;
	}

	public ConfigData<Float> getOrbitYOffset() {
		return orbitYOffset;
	}

	public ConfigData<Float> getHorizOffset() {
		return horizOffset;
	}

	public ConfigData<Float> getHorizExpandRadius() {
		return horizExpandRadius;
	}

	public ConfigData<Float> getVertExpandRadius() {
		return vertExpandRadius;
	}

	public ConfigData<Float> getSecondsPerRevolution() {
		return secondsPerRevolution;
	}

	public ConfigData<Integer> getHorizExpandDelay() {
		return horizExpandDelay;
	}

	public ConfigData<Integer> getVertExpandDelay() {
		return vertExpandDelay;
	}

	public ConfigData<Integer> getEffectInterval() {
		return effectInterval;
	}

	public ConfigData<Boolean> isDraggingEntity() {
		return dragEntity;
	}

	public ConfigData<Boolean> isMountingEntity() {
		return mountEntity;
	}

	public MountAnimation getMountAnimation() {
		return mountAnimation;
	}

	public ConfigData<Boolean> isCounterClockwise() {
		return counterClockwise;
	}

	public ModifierSet getModifiers() {
		return modifiers;
	}

}
