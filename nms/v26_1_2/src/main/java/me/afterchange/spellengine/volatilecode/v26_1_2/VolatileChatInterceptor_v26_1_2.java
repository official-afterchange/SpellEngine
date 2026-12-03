package me.afterchange.spellengine.volatilecode.v26_1_2;

import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.channel.Channel;
import io.netty.channel.ChannelPromise;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;

import net.kyori.adventure.text.Component;

import io.papermc.paper.adventure.PaperAdventure;

import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.entity.CraftPlayer;

import me.afterchange.spellengine.volatilecode.ChatInterceptor;

public class VolatileChatInterceptor_v26_1_2 implements ChatInterceptor {

	private static final String HANDLER_NAME = "spellengine:chat_interceptor";

	private final Map<UUID, Predicate<Component>> handlers = new ConcurrentHashMap<>();

	@Override
	public void start(Player player, Predicate<Component> handler) {
		UUID uuid = player.getUniqueId();
		Channel channel = channel(player);

		// Runs on the network thread, after the packets already sent to the player.
		channel.eventLoop().execute(() -> {
			ChannelPipeline pipeline = channel.pipeline();
			if (pipeline.get(HANDLER_NAME) == null && pipeline.get("unbundler") != null)
				pipeline.addBefore("unbundler", HANDLER_NAME, new InterceptorHandler(uuid));

			handlers.put(uuid, handler);
		});
	}

	@Override
	public void stop(Player player, Runnable onStopped) {
		UUID uuid = player.getUniqueId();

		// Runs on the network thread, after the packets sent while intercepting.
		channel(player).eventLoop().execute(() -> {
			handlers.remove(uuid);
			onStopped.run();
		});
	}

	@Override
	public void shutdown() {
		handlers.clear();

		for (Player player : Bukkit.getOnlinePlayers()) {
			Channel channel = channel(player);
			channel.eventLoop().execute(() -> {
				if (channel.pipeline().get(HANDLER_NAME) != null) channel.pipeline().remove(HANDLER_NAME);
			});
		}
	}

	private static Channel channel(Player player) {
		return ((CraftPlayer) player).getHandle().connection.connection.channel;
	}

	private class InterceptorHandler extends ChannelOutboundHandlerAdapter {

		private final UUID uuid;

		private InterceptorHandler(UUID uuid) {
			this.uuid = uuid;
		}

		@Override
		public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
			Predicate<Component> handler = handlers.get(uuid);
			if (handler != null) {
				net.minecraft.network.chat.Component message = switch (msg) {
					case ClientboundSystemChatPacket packet when !packet.overlay() -> packet.content();
					case ClientboundDisguisedChatPacket packet -> packet.message();
					default -> null;
				};

				if (message != null && handler.test(PaperAdventure.asAdventure(message))) {
					// Blocked: the packet is dropped.
					promise.setSuccess();
					return;
				}
			}

			super.write(ctx, msg, promise);
		}

	}

}
