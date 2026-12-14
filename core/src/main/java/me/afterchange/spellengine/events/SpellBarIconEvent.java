package me.afterchange.spellengine.events;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.spells.command.SpellBarSpell;

/**
 * Called when an open spell bar shows the icon of a spell on one of its slots, to let another plugin change the item
 * shown (e.g. give it the model of the item the bar was opened with, so the spell looks like it when held).
 * <p>
 * Called every time the bar is sent: when it opens, after anything that may send the real items back, and every
 * {@code refresh-interval} ticks. Not called for empty slots.
 */
public class SpellBarIconEvent extends SpellEvent {

	private static final HandlerList handlers = new HandlerList();

	private final Player player;
	private final int slot;
	private final Spell slotSpell;
	private final ItemStack heldItem;

	private ItemStack icon;

	public SpellBarIconEvent(SpellBarSpell spell, Player player, int slot, Spell slotSpell, ItemStack icon, ItemStack heldItem) {
		super(spell, player);
		this.player = player;
		this.slot = slot;
		this.slotSpell = slotSpell;
		this.icon = icon;
		this.heldItem = heldItem;
	}

	@Override
	public SpellBarSpell getSpell() {
		return (SpellBarSpell) spell;
	}

	public Player getPlayer() {
		return player;
	}

	/**
	 * @return the hotbar slot, from 1 to 8
	 */
	public int getSlot() {
		return slot;
	}

	/**
	 * @return the spell assigned to the slot
	 */
	public Spell getSlotSpell() {
		return slotSpell;
	}

	/**
	 * @return the item the player held when the bar was opened, still in its slot, hidden by the bar: null if none
	 */
	@Nullable
	public ItemStack getHeldItem() {
		return heldItem == null ? null : heldItem.clone();
	}

	/**
	 * @return the item shown on the slot: the spell's {@code spell-icon} (or the bar's {@code default-spell-icon}),
	 * named after the spell
	 */
	@NotNull
	public ItemStack getIcon() {
		return icon.clone();
	}

	public void setIcon(@NotNull ItemStack icon) {
		this.icon = icon.clone();
	}

	@NotNull
	@Override
	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}

}
