package me.afterchange.spellengine.volatilecode;

import java.util.function.Supplier;

import org.bukkit.World;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.inventory.ItemStack;

import org.jetbrains.annotations.Nullable;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import me.afterchange.spellengine.util.glow.GlowManager;

import io.papermc.paper.advancement.AdvancementDisplay.Frame;


public abstract class VolatileCodeHandle {

	protected final VolatileCodeHelper helper;

	public VolatileCodeHandle(VolatileCodeHelper helper) {
		this.helper = helper;
	}

	public abstract void addPotionGraphicalEffect(LivingEntity entity, int color, long duration);

	public abstract void sendFakeSlotUpdate(Player player, int slot, ItemStack item);

	public abstract boolean simulateTnt(Location target, LivingEntity source, float explosionSize, boolean fire);

	public abstract void playDragonDeathEffect(Location location);

	public abstract void setClientVelocity(Player player, Vector velocity);

	/**
	 * Turns the camera of the player by these angles, added to the rotation the client has when it gets them, so the
	 * mouse movements of the player in the meantime are kept. Without volatile code, the rotation the server knows is
	 * set instead, which can pull against the mouse.
	 *
	 * @param yaw   degrees to add to the yaw
	 * @param pitch degrees to add to the pitch
	 */
	public void rotateCamera(Player player, float yaw, float pitch) {
		Location location = player.getLocation();
		player.setRotation(location.getYaw() + yaw, location.getPitch() + pitch);
	}

	public abstract void playHurtSound(LivingEntity entity);

	public abstract void sendToastEffect(Player receiver, ItemStack icon, Frame frameType, Component text);

	public abstract byte getEntityMetadata(Entity entity);

	public abstract Entity getEntityFromId(World world, int id);

	public abstract GlowManager getGlowManager();

	/**
	 * @return a chat interceptor, or null if this server version does not support it
	 */
	@Nullable
	public ChatInterceptor getChatInterceptor() {
		return null;
	}

	/**
	 * @return the hotbar override, or null if this server version does not support it
	 */
	@Nullable
	public HotbarOverride getHotbarOverride() {
		return null;
	}

	public abstract long countGlobalRegionSchedulerTasks();

	public abstract long countEntitySchedulerTasks();

	@Nullable
	public Object getVolatileParticleData(
		Particle particle,
		Supplier<Integer> geyserWaterBlocks,
		Supplier<Float> geyserBurstImpulse
	) {
		return null;
	}

	@Nullable
	public abstract String getCommandStorageString(Key containerId, String tagKey);

	@Nullable
	public abstract Double getCommandStorageDouble(Key containerId, String tagKey);

}
