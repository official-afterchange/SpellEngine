package me.afterchange.spellengine.events;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import me.afterchange.spellengine.spells.command.SpellBarSpell;

/**
 * Called when a player opens or closes a spell bar, before it happens. Cancelling it keeps the bar as it is.
 * <p>
 * Not called when the bar is closed by force: the player left, no longer knows the spell, or the spells were reloaded.
 */
public class SpellBarToggleEvent extends SpellEvent implements Cancellable {

	private static final HandlerList handlers = new HandlerList();

	private final Player player;
	private final boolean opening;
	private final Cause cause;

	private boolean cancelled = false;

	public SpellBarToggleEvent(SpellBarSpell spell, Player player, boolean opening, Cause cause) {
		super(spell, player);
		this.player = player;
		this.opening = opening;
		this.cause = cause;
	}

	@Override
	public SpellBarSpell getSpell() {
		return (SpellBarSpell) spell;
	}

	public Player getPlayer() {
		return player;
	}

	/**
	 * @return true if the bar is being opened, false if it is being closed
	 */
	public boolean isOpening() {
		return opening;
	}

	public Cause getCause() {
		return cause;
	}

	@Override
	public boolean isCancelled() {
		return cancelled;
	}

	@Override
	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	@NotNull
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

	public enum Cause {

		/** A click with the toggle item, or on the first slot of the open bar. */
		ITEM,

		/** The swap hands key, with {@code toggle-with-swap-hands}. */
		SWAP_HANDS,

		/** A cast of the spell with the {@code toggle} argument, e.g. {@code /c <spell> toggle}. */
		CAST,

		/** Another plugin, through {@link SpellBarSpell#toggle(Player)}, {@link SpellBarSpell#open(Player)} or {@link SpellBarSpell#close(Player)}. */
		API

	}

}
