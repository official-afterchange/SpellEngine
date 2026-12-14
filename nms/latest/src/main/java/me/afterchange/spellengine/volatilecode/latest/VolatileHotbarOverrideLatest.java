package me.afterchange.spellengine.volatilecode.latest;

import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.channel.Channel;
import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;

import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;

import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

import me.afterchange.spellengine.volatilecode.HotbarOverride;

public class VolatileHotbarOverrideLatest implements HotbarOverride {

	private static final String HANDLER_NAME = "spellengine:hotbar_override";

	/** Slots of the player's own inventory menu (container 0) that hold the hotbar. */
	private static final int MENU_HOTBAR_START = 36;
	private static final int HOTBAR_SIZE = 9;

	private final Map<UUID, ItemStack[]> overrides = new ConcurrentHashMap<>();

	@Override
	public void set(Player player, org.bukkit.inventory.ItemStack[] items) {
		ItemStack[] copy = new ItemStack[HOTBAR_SIZE];
		for (int i = 0; i < HOTBAR_SIZE; i++)
			copy[i] = i < items.length && items[i] != null ? CraftItemStack.asNMSCopy(items[i]) : ItemStack.EMPTY;

		UUID uuid = player.getUniqueId();
		Channel channel = channel(player);
		// Runs on the network thread: ordered with the packets sent to the player.
		channel.eventLoop().execute(() -> {
			ChannelPipeline pipeline = channel.pipeline();
			if (pipeline.get(HANDLER_NAME) == null && pipeline.get("unbundler") != null)
				pipeline.addBefore("unbundler", HANDLER_NAME, new OverrideHandler(uuid));

			overrides.put(uuid, copy);
		});
	}

	@Override
	public void clear(Player player) {
		UUID uuid = player.getUniqueId();
		Channel channel = channel(player);
		channel.eventLoop().execute(() -> {
			overrides.remove(uuid);
			if (channel.pipeline().get(HANDLER_NAME) != null) channel.pipeline().remove(HANDLER_NAME);
		});
	}

	private static Channel channel(Player player) {
		return ((CraftPlayer) player).getHandle().connection.connection.channel;
	}

	private class OverrideHandler extends ChannelOutboundHandlerAdapter {

		private final UUID uuid;

		private OverrideHandler(UUID uuid) {
			this.uuid = uuid;
		}

		@Override
		public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
			ItemStack[] items = overrides.get(uuid);
			if (items != null) msg = rewrite(msg, items);

			super.write(ctx, msg, promise);
		}

		private Object rewrite(Object msg, ItemStack[] items) {
			return switch (msg) {
				case ClientboundContainerSetSlotPacket packet when packet.getContainerId() == 0
					&& packet.getSlot() >= MENU_HOTBAR_START && packet.getSlot() < MENU_HOTBAR_START + HOTBAR_SIZE ->
					new ClientboundContainerSetSlotPacket(0, packet.getStateId(), packet.getSlot(), items[packet.getSlot() - MENU_HOTBAR_START].copy());

				case ClientboundSetPlayerInventoryPacket packet when packet.slot() >= 0 && packet.slot() < HOTBAR_SIZE ->
					new ClientboundSetPlayerInventoryPacket(packet.slot(), items[packet.slot()].copy());

				case ClientboundContainerSetContentPacket packet when packet.containerId() == 0
					&& packet.items().size() >= MENU_HOTBAR_START + HOTBAR_SIZE -> {
					List<ItemStack> content = new ArrayList<>(packet.items());
					for (int i = 0; i < HOTBAR_SIZE; i++) content.set(MENU_HOTBAR_START + i, items[i].copy());
					yield new ClientboundContainerSetContentPacket(0, packet.stateId(), content, packet.carriedItem());
				}

				default -> msg;
			};
		}

	}

}
