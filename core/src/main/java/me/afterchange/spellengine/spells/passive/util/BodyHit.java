package me.afterchange.spellengine.spells.passive.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import org.bukkit.util.Vector;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;

/**
 * Where a hit lands on an entity: the impact point on its hitbox, the body part under it and the side the hit
 * comes from. Minecraft has one box per entity, so the parts are zones of that box, measured in the entity's own
 * frame (its yaw): the head is the top quarter, the legs the bottom 3/8, the arms the outer halves of the middle.
 */
public final class BodyHit {

	/** Part of the box height (from its bottom) above which a hit is on the head. */
	public static final double HEAD_FROM = 0.75;
	/** Part of the box height (from its bottom) below which a hit is on the legs. */
	public static final double LEGS_BELOW = 0.375;
	/** Part of the half width (from the middle, sideways) from which a hit between legs and head is on an arm. */
	public static final double ARM_FROM = 0.5;

	private static final double EPSILON = 1.0E-9;

	private BodyHit() {
	}

	public enum Part {

		HEAD, TORSO, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG;

		/** Name used in configurations and arguments, such as {@code left-arm}. */
		public String key() {
			return name().toLowerCase(Locale.ROOT).replace('_', '-');
		}

	}

	public enum Direction {

		FRONT, BACK, LEFT, RIGHT;

		public String key() {
			return name().toLowerCase(Locale.ROOT);
		}

	}

	/**
	 * The point where a hit going from {@code origin} along {@code direction} enters the box. If that line misses
	 * the box (or there is no direction), the point of the box closest to {@code origin}.
	 */
	@NotNull
	public static Vector impactPoint(@NotNull BoundingBox box, @NotNull Vector origin, @Nullable Vector direction) {
		if (box.contains(origin)) return origin.clone();

		if (direction != null && direction.lengthSquared() > EPSILON) {
			double reach = origin.distance(box.getCenter()) + box.getWidthX() + box.getHeight() + box.getWidthZ();
			RayTraceResult result = box.rayTrace(origin, direction.clone().normalize(), reach);
			if (result != null) return result.getHitPosition();
		}

		return closestPoint(box, origin);
	}

	@NotNull
	public static Vector closestPoint(@NotNull BoundingBox box, @NotNull Vector point) {
		return new Vector(
			clamp(point.getX(), box.getMinX(), box.getMaxX()),
			clamp(point.getY(), box.getMinY(), box.getMaxY()),
			clamp(point.getZ(), box.getMinZ(), box.getMaxZ())
		);
	}

	/**
	 * The body part under {@code point}, for an entity with this box facing {@code yaw} (degrees, Minecraft yaw).
	 */
	@NotNull
	public static Part part(@NotNull BoundingBox box, @NotNull Vector point, float yaw) {
		double height = box.getHeight();
		double fromBottom = height > EPSILON ? (point.getY() - box.getMinY()) / height : 0.5;

		Vector center = box.getCenter();
		double lateral = (point.getX() - center.getX()) * rightX(yaw) + (point.getZ() - center.getZ()) * rightZ(yaw);
		double halfWidth = Math.min(box.getWidthX(), box.getWidthZ()) / 2;
		double side = halfWidth > EPSILON ? lateral / halfWidth : 0;

		if (fromBottom >= HEAD_FROM) return Part.HEAD;
		if (fromBottom < LEGS_BELOW) return side < 0 ? Part.LEFT_LEG : Part.RIGHT_LEG;
		if (side <= -ARM_FROM) return Part.LEFT_ARM;
		if (side >= ARM_FROM) return Part.RIGHT_ARM;
		return Part.TORSO;
	}

	/**
	 * The side a hit comes from, for an entity facing {@code yaw}. {@code from} points from the entity towards where
	 * the hit comes from (only its horizontal part counts). A hit from straight above or below counts as front.
	 */
	@NotNull
	public static Direction direction(@NotNull Vector from, float yaw) {
		double forward = from.getX() * forwardX(yaw) + from.getZ() * forwardZ(yaw);
		double right = from.getX() * rightX(yaw) + from.getZ() * rightZ(yaw);
		if (forward * forward + right * right < EPSILON) return Direction.FRONT;

		double angle = Math.toDegrees(Math.atan2(right, forward));
		if (Math.abs(angle) <= 45) return Direction.FRONT;
		if (Math.abs(angle) >= 135) return Direction.BACK;
		return angle > 0 ? Direction.RIGHT : Direction.LEFT;
	}

	// Minecraft yaw: 0 faces +z (south), 90 faces -x (west). The right hand of an entity facing south is to the west.

	private static double forwardX(float yaw) {
		return -Math.sin(Math.toRadians(yaw));
	}

	private static double forwardZ(float yaw) {
		return Math.cos(Math.toRadians(yaw));
	}

	private static double rightX(float yaw) {
		return -Math.cos(Math.toRadians(yaw));
	}

	private static double rightZ(float yaw) {
		return -Math.sin(Math.toRadians(yaw));
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

}
