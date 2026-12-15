package me.afterchange.spellengine.util.world;

import java.util.Objects;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class LocationUtil {

	/**
	 * @param string Formatted: "world,x,y,z,yaw,pitch", where x, y, z are
	 *               double values, and yaw & pitch are optional float values.
	 * @return Parsed {@link Location}
	 */
	public static Location fromString(String string) {
		try {
			String[] split = string.split(",");

			World world = Bukkit.getWorld(split[0]);
			double x = Double.parseDouble(split[1]);
			double y = Double.parseDouble(split[2]);
			double z = Double.parseDouble(split[3]);
			float yaw = split.length > 4 ? Float.parseFloat(split[4]) : 0;
			float pitch = split.length > 5 ? Float.parseFloat(split[5]) : 0;

			return new Location(world, x, y, z, yaw, pitch);
		} catch (Exception e) {
			return null;
		}
	}
	
	// -------------------------------------------- //
	// IS SAME X LOGIC
	// -------------------------------------------- //
	
	public static boolean isSameWorld(Object loc1, Object loc2) {
		World world1 = getWorld(loc1);
		if (world1 == null) return false;
		World world2 = getWorld(loc2);
		if (world2 == null) return false;
		return world1.equals(world2);
	}
	
	public static boolean isSameBlock(Object loc1, Object loc2) {
		Location location1 = getLocation(loc1);
		if (location1 == null) return false;
		Location location2 = getLocation(loc2);
		if (location2 == null) return false;
		if (!Objects.equals(location1.getWorld(), location2.getWorld())) return false;
		if (location1.getBlockX() != location2.getBlockX()) return false;
		if (location1.getBlockY() != location2.getBlockY()) return false;
		if (location1.getBlockZ() != location2.getBlockZ()) return false;
		return true;
	}
	
	public static boolean isSameChunk(Object one, Object two) {
		Location location1 = getLocation(one);
		if (location1 == null) return false;
		Location location2 = getLocation(two);
		if (location2 == null) return false;
		if (location1.getBlockX() >> 4 != location2.getBlockX() >> 4) return false;
		if (location1.getBlockY() >> 4 != location2.getBlockY() >> 4) return false;
		if (location1.getBlockZ() >> 4 != location2.getBlockZ() >> 4) return false;
		return Objects.equals(location1.getWorld(), location2.getWorld());
	}
	
	// -------------------------------------------- //
	// DISTANCE
	// -------------------------------------------- //
	
	// Returns -1.0 if a location is missing, and positive infinity if the locations are in different worlds
	public static double distanceSquared(Object one, Object two) {
		Location location1 = getLocation(one);
		if (location1 == null) return -1D;
		Location location2 = getLocation(two);
		if (location2 == null) return -1D;

		if (!isSameWorld(location1, location2)) return Double.POSITIVE_INFINITY;
		return location1.distanceSquared(location2);
	}
	
	public static boolean distanceLessThan(Object one, Object two, double distance) {
		double actualDistanceSquared = distanceSquared(one, two);
		if (actualDistanceSquared == -1D) return false;
		return actualDistanceSquared < distance * distance;
	}
	
	public static boolean distanceGreaterThan(Object one, Object two, double distance) {
		double actualDistanceSquared = distanceSquared(one, two);
		if (actualDistanceSquared == -1D) return false;
		return actualDistanceSquared > distance * distance;
	}
	
	// -------------------------------------------- //
	// COMMON COMBINED LOGIC
	// -------------------------------------------- //
	
	// Are the locations in a different world or further away than distance
	// Returns false if either of the locations are null
	public static boolean differentWorldDistanceGreaterThan(Object location1, Object location2, double distance) {
		Location loc1 = getLocation(location1);
		if (loc1 == null) return false;
		Location loc2 = getLocation(location2);
		if (loc2 == null) return false;
		if (!isSameWorld(loc1, loc2)) return true;
		return distanceGreaterThan(loc1, loc2, distance);
	}
	
	// -------------------------------------------- //
	// EXTRACTOR LOGIC
	// -------------------------------------------- //
	
	// This should redirect to other internal methods depending on what the type of object is
	public static Location getLocation(Object object) {
		return switch (object) {
			case Location location -> location;
			case Entity entity -> entity.getLocation();
			case Block block -> block.getLocation();
			case BlockCommandSender blockCommandSender -> getLocation(blockCommandSender.getBlock());
			case null, default -> null;
		};
	}
	
	// This should redirect to other internal methods depending on what the type of object is
	public static World getWorld(Object object) {
		return switch (object) {
			case World world -> world;
			case Location location -> location.getWorld();
			case String s -> Bukkit.getWorld(s);
			case Entity entity -> entity.getWorld();
			case Block block -> block.getWorld();
			case BlockCommandSender blockCommandSender -> getWorld(blockCommandSender.getBlock());
			case null, default -> null;
		};
	}

	// setDirection function with fast math
	public static Location setDirection(Location loc, Vector v) {
		final double _2PI = 2 * Math.PI;
		final double x = v.getX();
		final double z = v.getZ();

		if (x == 0 && z == 0) {
			loc.setPitch(v.getY() > 0 ? -90 : 90);
			return loc;
		}

		double theta = Math.atan2(-x, z);
		loc.setYaw((float) Math.toDegrees((theta + _2PI) % _2PI));

		double x2 = NumberConversions.square(x);
		double z2 = NumberConversions.square(z);
		double xz = Math.sqrt(x2 + z2);
		loc.setPitch((float) Math.toDegrees(Math.atan(-v.getY() / xz)));

		return loc;
	}

	// Returns a vector pointing from startLoc to endLoc
	public static Vector getDirection(Location startLoc, Location endLoc) {
		return endLoc.toVector().subtract(startLoc.toVector()).normalize();
	}

	public static double getYawOfVector(Vector vector) {
		return Math.toDegrees(Math.atan2(-vector.getX(), vector.getZ()));
	}

	public static void rotateVector(Vector v, double degrees) {
		double rad = Math.toRadians(degrees);
		double sin = Math.sin(rad);
		double cos = Math.cos(rad);

		double x = (v.getX() * cos) - (v.getZ() * sin);
		double z = (v.getX() * sin) + (v.getZ() * cos);

		v.setX(x);
		v.setZ(z);
	}

	public static Location applyRelativeOffset(Location loc, Vector relativeOffset) {
		return loc.add(rotateVector(relativeOffset, loc));
	}

	public static Vector rotateVector(Vector v, Location location) {
		return rotateVector(v, location.getYaw(), location.getPitch());
	}

	public static Vector rotateVector(Vector v, float yawDegrees, float pitchDegrees) {
		double yaw = Math.toRadians(-1.0F * (yawDegrees + 90.0F));
		double pitch = Math.toRadians(-pitchDegrees);
		double cosYaw = Math.cos(yaw);
		double cosPitch = Math.cos(pitch);
		double sinYaw = Math.sin(yaw);
		double sinPitch = Math.sin(pitch);
		double initialX = v.getX();
		double initialY = v.getY();
		double x = initialX * cosPitch - initialY * sinPitch;
		double y = initialX * sinPitch + initialY * cosPitch;
		double initialZ = v.getZ();
		double z = initialZ * cosYaw - x * sinYaw;
		x = initialZ * sinYaw + x * cosYaw;
		return new Vector(x, y, z);
	}

	public static Vector getDirection(double yaw, double pitch) {
		return getDirection(new Vector(), yaw, pitch);
	}

	public static Vector getDirection(Vector vector, double yaw, double pitch) {
		yaw = Math.toRadians(yaw);
		pitch = Math.toRadians(pitch);

		vector.setY(-Math.sin(pitch));

		double xz = Math.cos(pitch);
		vector.setX(-xz * Math.sin(yaw));
		vector.setZ(xz * Math.cos(yaw));

		return vector;
	}

	public static Location applyAbsoluteOffset(Location loc, Vector offset) {
		return loc.add(offset);
	}

	public static Location applyOffsets(Location loc, Vector relativeOffset, Vector absoluteOffset) {
		return applyAbsoluteOffset(applyRelativeOffset(loc, relativeOffset), absoluteOffset);
	}

	public static Location faceTarget(Location origin, Location target) {
		return origin.setDirection(getVectorToTarget(origin, target));
	}

	public static Vector getVectorToTarget(Location origin, Location target) {
		return target.toVector().subtract(origin.toVector());
	}

	private static double finiteDouble(double x) {
		return Double.isNaN(x) ? 0 : Double.isInfinite(x) ? Math.copySign(1, x) : x;
	}

	private static float finiteFloat(float x) {
		return Float.isNaN(x) ? 0 : Float.isInfinite(x) ? Math.copySign(1, x) : x;
	}

	public static Vector makeFinite(Vector vector) {
		return new Vector(
			finiteDouble(vector.getX()),
			finiteDouble(vector.getY()),
			finiteDouble(vector.getZ())
		);
	}

	public static Location makeFinite(Location location) {
		return new Location(
			location.getWorld(),
			finiteDouble(location.x()),
			finiteDouble(location.y()),
			finiteDouble(location.z()),
			finiteFloat(location.getYaw()),
			finiteFloat(location.getPitch())
		);
	}

}
