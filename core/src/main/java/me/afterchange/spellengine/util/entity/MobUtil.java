package me.afterchange.spellengine.util.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;

import me.afterchange.spellengine.SpellEngine;

public class MobUtil {

	private static final Map<String, EntityType> entityTypeMap = new HashMap<>();

	static {
		for (EntityType type : EntityType.values()) {
			if (type == EntityType.UNKNOWN) continue;

			entityTypeMap.put(type.name().toLowerCase(), type);
			entityTypeMap.put(type.name().toLowerCase().replace("_", ""), type);

			entityTypeMap.put(type.getKey().getKey(), type);
			entityTypeMap.put(type.getKey().getKey().replace("_", ""), type);
		}

		Map<String, EntityType> types = new HashMap<>();
		for (Map.Entry<String, EntityType> entry : entityTypeMap.entrySet()) {
			types.put(entry.getKey() + 's', entry.getValue());
		}
		entityTypeMap.putAll(types);
	}

	public static EntityType getEntityType(String type) {
		if (type.equalsIgnoreCase("player")) return EntityType.PLAYER;
		return entityTypeMap.get(type.toLowerCase());
	}

	public static void setTarget(LivingEntity mob, LivingEntity target) {
		if (mob instanceof Mob m) m.setTarget(target);
	}

	public static void playHurtEffect(@NotNull LivingEntity receiver, @Nullable LivingEntity source) {
		float angle = 0;

		// Get horizontal directed angle between the receiver's direction and the source.
		if (source != null && !receiver.equals(source)) {
			Vector first = receiver.getLocation().getDirection();
			Vector second = source.getLocation().toVector().subtract(receiver.getLocation().toVector());
			double angrad = Math.atan2(second.getZ(), second.getX()) - Math.atan2(first.getZ(), first.getX());
			angle = (float) Math.toDegrees(angrad);
			if (angle < 0) angle += 360;
		}

		receiver.playHurtAnimation(angle);
		SpellEngine.services().getVolatileCodeHandler().playHurtSound(receiver);
	}

	public static void forEachPassenger(Entity entity, Consumer<Entity> consumer) {
		for (Entity passenger : entity.getPassengers()) {
			forEachPassenger(passenger, consumer);
			consumer.accept(passenger);
		}
	}

	public static double getMaxHealth(LivingEntity entity) {
		return entity.getAttribute(Attribute.MAX_HEALTH).getValue();
	}

	public static void setMaxHealth(LivingEntity entity, double maxHealth) {
		entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHealth);
	}

	@Nullable
	public static Entity getNearestEntity(Entity entity, double range, @Nullable Predicate<Entity> predicate) {
		Entity nearestEntity = null;
		double nearestDistance = range * range;
		double distance;

		for (Entity nextEntity : entity.getNearbyEntities(range, range, range)) {
			if (predicate != null && !predicate.test(nextEntity)) {
				continue;
			}

			distance = entity.getLocation().distanceSquared(nextEntity.getLocation());

			if (distance < nearestDistance) {
				nearestDistance = distance;
				nearestEntity = nextEntity;
			}
		}
		return nearestEntity;
	}

}
