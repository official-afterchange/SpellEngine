package me.afterchange.spellengine.spells;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Iterator;

import org.jetbrains.annotations.VisibleForTesting;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.TimeUtil;
import me.afterchange.spellengine.util.config.MagicConfig;

public class OffhandCooldownSpell extends InstantSpell {

	private static final NamespacedKey MARKER = new NamespacedKey(SpellEngine.getInstance(), "offhand_cooldown_item");

	// A player is added once, however often they cast the spell.
	private final Set<Player> players = new LinkedHashSet<>();

	// Marked as a display, which the player cannot take, use or drop.
	private ItemStack item;

	private Spell spellToCheck;
	private String spellToCheckName;

	public OffhandCooldownSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		if (isConfigString("item")) {
			MagicItem magicItem = MagicItems.getMagicItemFromString(getConfigString("item", "stone"));
			if (magicItem != null) item = magicItem.getItemStack();
		} else if (isConfigSection("item")) {
			MagicItem magicItem = MagicItems.getMagicItemFromSection(getConfigSection("item"));
			if (magicItem != null) item = magicItem.getItemStack();
		}

		spellToCheckName = getConfigString("spell", "");
	}
	
	@Override
	public void initialize() {
		super.initialize();

		spellToCheck = services.getSpellRegistry().getByInternalName(spellToCheckName);
		spellToCheckName = null;

		if (spellToCheck == null || item == null) return;

		item = item.clone();
		item.editMeta(meta -> meta.getPersistentDataContainer().set(MARKER, PersistentDataType.STRING, internalName));

		MagicScheduler.runRepeating(() -> {
			Iterator<Player> iter = players.iterator();
			while (iter.hasNext()) {
				Player pl = iter.next();
				if (!pl.isValid()) {
					iter.remove();
					continue;
				}
				float cd = spellToCheck.getCooldown(pl);
				int amt = 1;
				if (cd > 0) amt = (int) Math.ceil(cd);

				PlayerInventory inventory = pl.getInventory();
				ItemStack off = inventory.getItemInOffHand();
				// Never over an item of the player.
				if (!off.isEmpty() && !isDisplay(off)) continue;
				if (off.isEmpty()) off = item.clone();

				// The inventory keeps a copy: set the amount first, then the item.
				off.setAmount(amt);
				inventory.setItemInOffHand(off);
			}
		}, TimeUtil.TICKS_PER_SECOND, TimeUtil.TICKS_PER_SECOND);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		players.add(caster);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	protected void turnOff() {
		for (Player player : Bukkit.getOnlinePlayers()) removeDisplay(player);
		players.clear();
	}

	private boolean isDisplay(ItemStack item) {
		if (item == null || !item.hasItemMeta()) return false;
		return internalName.equals(item.getItemMeta().getPersistentDataContainer().get(MARKER, PersistentDataType.STRING));
	}

	private void removeDisplay(Player player) {
		PlayerInventory inventory = player.getInventory();
		if (isDisplay(inventory.getItemInOffHand())) inventory.setItemInOffHand(null);
	}

	// Cleans the display of a player saved with it, such as by a server crash.
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		removeDisplay(event.getPlayer());
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		players.remove(event.getPlayer());
		removeDisplay(event.getPlayer());
	}

	@EventHandler
	public void onDeath(PlayerDeathEvent event) {
		players.remove(event.getEntity());
		event.getDrops().removeIf(this::isDisplay);
		removeDisplay(event.getEntity());
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onInventoryClick(InventoryClickEvent event) {
		boolean swap = event.getClick() == ClickType.SWAP_OFFHAND && isDisplay(event.getWhoClicked().getInventory().getItemInOffHand());
		if (swap || isDisplay(event.getCurrentItem()) || isDisplay(event.getCursor())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onSwapHands(PlayerSwapHandItemsEvent event) {
		if (isDisplay(event.getMainHandItem()) || isDisplay(event.getOffHandItem())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onDrop(PlayerDropItemEvent event) {
		if (isDisplay(event.getItemDrop().getItemStack())) event.setCancelled(true);
	}

	// Not ignoring cancelled events: a click in the air is already cancelled.
	@EventHandler(priority = EventPriority.LOW)
	public void onInteract(PlayerInteractEvent event) {
		if (event.getHand() == EquipmentSlot.OFF_HAND && isDisplay(event.getItem())) event.setUseItemInHand(Event.Result.DENY);
	}

	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onInteractEntity(PlayerInteractEntityEvent event) {
		cancelOffhandUse(event);
	}

	// Its own event for Bukkit: armor stands take items this way.
	@EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
	public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
		cancelOffhandUse(event);
	}

	private void cancelOffhandUse(PlayerInteractEntityEvent event) {
		if (event.getHand() != EquipmentSlot.OFF_HAND) return;
		if (isDisplay(event.getPlayer().getInventory().getItemInOffHand())) event.setCancelled(true);
	}

	@VisibleForTesting
	Set<Player> getPlayers() {
		return players;
	}

}
