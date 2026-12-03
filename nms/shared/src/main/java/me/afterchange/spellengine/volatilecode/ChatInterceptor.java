package me.afterchange.spellengine.volatilecode;

import java.util.function.Predicate;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

/**
 * Intercepts chat messages sent to players, at the network level.
 * <p>
 * Starting and stopping are ordered with the packets sent to the player: messages sent after {@link #start} and
 * before {@link #stop} are intercepted, even when the packets are written later on the network thread.
 */
public interface ChatInterceptor {

	/**
	 * Starts intercepting chat messages sent to the player. Action bar messages are ignored.
	 *
	 * @param player  the player
	 * @param handler called on the network thread for each message; returns whether the message should be blocked
	 */
	void start(Player player, Predicate<Component> handler);

	/**
	 * Stops intercepting chat messages sent to the player, once the packets sent before this call are processed.
	 *
	 * @param player    the player
	 * @param onStopped called on the network thread once interception has stopped
	 */
	void stop(Player player, Runnable onStopped);

	/**
	 * Stops all interceptions and removes the network handlers.
	 */
	void shutdown();

}
