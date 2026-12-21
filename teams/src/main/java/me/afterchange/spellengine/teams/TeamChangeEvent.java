package me.afterchange.spellengine.teams;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

/**
 * Called before a player joins, leaves or changes team. Cancelling it keeps the player in their team, except when the
 * team is deleted: then the event only tells that the player is in no team anymore.
 */
public class TeamChangeEvent extends Event implements Cancellable {

	private static final HandlerList handlers = new HandlerList();

	private final OfflinePlayer player;
	private final Team oldTeam;
	private final Team newTeam;
	private final Cause cause;

	private boolean cancelled;

	public TeamChangeEvent(@NotNull OfflinePlayer player, @Nullable Team oldTeam, @Nullable Team newTeam, @NotNull Cause cause) {
		this.player = player;
		this.oldTeam = oldTeam;
		this.newTeam = newTeam;
		this.cause = cause;
	}

	/**
	 * @return the player, who may be offline (for /seteams add and remove)
	 */
	public @NotNull OfflinePlayer getPlayer() {
		return player;
	}

	/**
	 * @return the team the player is leaving, or null if they were in no team
	 */
	public @Nullable Team getOldTeam() {
		return oldTeam;
	}

	/**
	 * @return the team the player is joining, or null if they leave their team
	 */
	public @Nullable Team getNewTeam() {
		return newTeam;
	}

	public @NotNull Cause getCause() {
		return cause;
	}

	/**
	 * @return whether the change can be cancelled: every cause but {@link Cause#DELETE}
	 */
	public boolean isCancellable() {
		return cause != Cause.DELETE;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	/**
	 * Ignored when the team is deleted ({@link Cause#DELETE}).
	 */
	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	@Override
	public @NotNull HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

	public enum Cause {

		/** The player used /seteams join. */
		JOIN,

		/** The player used /seteams leave. */
		LEAVE,

		/** An admin used /seteams add. */
		ADD,

		/** An admin used /seteams remove. */
		REMOVE,

		/** The team of the player was deleted. */
		DELETE,

		/** Another plugin called {@link TeamManager#setTeam}. */
		PLUGIN

	}

}
