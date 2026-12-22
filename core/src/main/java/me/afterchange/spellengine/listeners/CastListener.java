package me.afterchange.spellengine.listeners;

import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.EnumSet;
import java.util.HashMap;

import org.bukkit.Tag;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BowSpell;
import me.afterchange.spellengine.spells.command.SpellBarSpell;
import me.afterchange.spellengine.SpellEngineServices;

public class CastListener implements Listener {

	// The services of the load that registered this listener.
	private final SpellEngineServices services;

	// By player, emptied when they leave: no cast for a moment after a drop or a click on a block that does
	// something, and the global cooldown. Apart, as a spell ignoring the global cooldown still waits after a drop.
	private final Map<UUID, Long> noCastUntil;
	private final Map<UUID, Long> globalCooldownUntil;

	private final Set<Material> interactable;

	public CastListener(SpellEngineServices services) {
		this.services = services;
		noCastUntil = new HashMap<>();
		globalCooldownUntil = new HashMap<>();

		interactable = EnumSet.of(Material.BARREL, Material.BEACON, Material.BLAST_FURNACE, Material.BREWING_STAND,
			Material.CARTOGRAPHY_TABLE, Material.CHEST, Material.COMPARATOR, Material.CRAFTING_TABLE,
			Material.DAYLIGHT_DETECTOR, Material.DISPENSER, Material.DROPPER, Material.ENCHANTING_TABLE,
			Material.ENDER_CHEST, Material.FURNACE, Material.GRINDSTONE, Material.HOPPER, Material.LEVER, Material.LOOM,
			Material.NOTE_BLOCK, Material.POLISHED_BLACKSTONE_BUTTON, Material.REPEATER, Material.SMITHING_TABLE,
			Material.SMOKER, Material.STONECUTTER, Material.TRAPPED_CHEST
		);

		interactable.addAll(Tag.ANVIL.getValues());
		interactable.addAll(Tag.BEDS.getValues());
		interactable.addAll(Tag.BUTTONS.getValues());
		interactable.addAll(Tag.DOORS.getValues());
		interactable.addAll(Tag.TRAPDOORS.getValues());
		interactable.addAll(Tag.FENCE_GATES.getValues());
		interactable.addAll(Tag.SHULKER_BOXES.getValues());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerInteract(PlayerInteractEvent event) {
		Action action = event.getAction();
		if (action == Action.PHYSICAL) return;

		Player player = event.getPlayer();

		// On a spell bar, a left click casts the held spell; the bar handles the rest.
		if (SpellBarSpell.isActive(player)) {
			if (action.isLeftClick() && !services.getSettings().isCastingOnAnimate()) castSpell(player, SpellBarSpell.getHeldSpell(player));
			return;
		}

		if (action == Action.RIGHT_CLICK_BLOCK) {
			Material type = event.getClickedBlock().getType();

			// Force exp bar back to show exp when trying to enchant
			if (type == Material.ENCHANTING_TABLE)
				services.getExpBarManager().update(player, player.getLevel(), player.getExp());

			if (event.isBlockInHand() || interactable.contains(type)) {
				// Special block -- don't do normal interactions
				noCastUntil.put(event.getPlayer().getUniqueId(), System.currentTimeMillis() + 150);
				return;
			}
		}

		if (services.getSettings().isCastingOnAnimate() && action.isLeftClick()) return;

		ItemStack item = player.getInventory().getItemInMainHand();
		if (services.getSettings().isRespectingItemCooldowns() && player.hasCooldown(item)) return;

		Material type = item.getType();
		if (!services.getSettings().canCastWithFist() && type.isAir()) return;

		boolean isBow = type == Material.BOW || type == Material.CROSSBOW;
		if (action.isLeftClick() == (services.getSettings().areBowCycleButtonsReversed() && isBow)) {
			if (!services.getSettings().isCyclingSpellsOnOffhandAction() && event.getHand() != EquipmentSlot.HAND) return;
			if (isBow && !services.getSettings().canBowCycleSpellsSneaking() && player.isSneaking()) return;

			cycleSpell(player, item);
		} else castSpell(player, item);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerAnimation(PlayerArmSwingEvent event) {
		if (!services.getSettings().isCastingOnAnimate()) return;

		Player player = event.getPlayer();

		InventoryType inventoryType = player.getOpenInventory().getType();
		if (inventoryType != InventoryType.CRAFTING && inventoryType != InventoryType.CREATIVE) return;

		if (SpellBarSpell.isActive(player)) {
			castSpell(player, SpellBarSpell.getHeldSpell(player));
			return;
		}

		ItemStack item = player.getInventory().getItemInMainHand();
		if (services.getSettings().isRespectingItemCooldowns() && player.hasCooldown(item)) return;

		Material type = item.getType();
		if (!services.getSettings().canCastWithFist() && type.isAir()) return;

		if (services.getSettings().areBowCycleButtonsReversed() && (type == Material.BOW || type == Material.CROSSBOW)) {
			if (!services.getSettings().isCyclingSpellsOnOffhandAction() && event.getHand() != EquipmentSlot.HAND) return;
			if (!services.getSettings().canBowCycleSpellsSneaking() && player.isSneaking()) return;

			cycleSpell(player, item);
		} else castSpell(player, item);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPrePlayerAttack(PrePlayerAttackEntityEvent event) {
		if (services.getSettings().isCastingOnAnimate()) return;

		Player player = event.getPlayer();
		if (SpellBarSpell.isActive(player)) {
			castSpell(player, SpellBarSpell.getHeldSpell(player));
			return;
		}

		ItemStack item = player.getInventory().getItemInMainHand();

		Material type = item.getType();
		if (!services.getSettings().canCastWithFist() && type.isAir()) return;

		if (services.getSettings().areBowCycleButtonsReversed() && (type == Material.BOW || type == Material.CROSSBOW)) {
			if (!services.getSettings().canBowCycleSpellsSneaking() && player.isSneaking()) return;

			cycleSpell(player, item);
		} else castSpell(player, item);
	}

	@EventHandler
	public void onPlayerShootBow(EntityShootBowEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		if (event.getHand() == EquipmentSlot.OFF_HAND && !services.getSettings().castBoundBowSpellsFromOffhand()) return;

		ItemStack bow = event.getBow();
		if (bow == null) return;

		Spellbook spellbook = services.getSpellbook(player);
		Spell spell = spellbook.getActiveSpell(bow);

		if (spell instanceof BowSpell bowSpell && bowSpell.canCastWithItem() && bowSpell.isBindRequired() && checkGlobalCooldown(player, spell))
			bowSpell.handleBowCast(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onItemHeldChange(PlayerItemHeldEvent event) {
		int slot = services.getSettings().getSpellIconSlot();
		if (slot < 0 || slot > 8) return;

		Player player = event.getPlayer();
		// The spell bar shows its own items.
		if (SpellBarSpell.isActive(player)) return;

		if (event.getNewSlot() == services.getSettings().getSpellIconSlot()) {
			showIcon(player, services.getSettings().getSpellIconSlot(), null);
			return;
		}

		Spellbook spellbook = services.getSpellbook(player);
		Spell spell = spellbook.getActiveSpell(player.getInventory().getItem(event.getNewSlot()));
		if (spell != null) showIcon(player, services.getSettings().getSpellIconSlot(), spell.getSpellIcon());
		else showIcon(player, services.getSettings().getSpellIconSlot(), null);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerDrop(PlayerDropItemEvent event) {
		noCastUntil.put(event.getPlayer().getUniqueId(), System.currentTimeMillis() + 150);
	}

	private void castSpell(Player player, ItemStack item) {
		Spellbook spellbook = services.getSpellbook(player);
		Spell spell = spellbook.getActiveSpell(item);

		castSpell(player, spell);
	}

	private void castSpell(Player player, Spell spell) {
		if (spell == null || !spell.canCastWithItem()) return;
		if (!checkGlobalCooldown(player, spell)) return;

		// Cast spell
		spell.hardCast(new SpellData(player));
	}

	private void cycleSpell(Player player, ItemStack item) {
		Spell spell;
		if (!player.isSneaking()) spell = services.getSpellbook(player).nextSpell(item);
		else spell = services.getSpellbook(player).prevSpell(item);
		if (spell == null) return;

		MessageUtil.sendMessageAndFormat(player, services.getSettings().getSpellChangeMessage(), "%s", spell.getName());
		if (services.getSettings().getSpellIconSlot() >= 0) showIcon(player, services.getSettings().getSpellIconSlot(), spell.getSpellIcon());
	}

	private boolean checkGlobalCooldown(Player player, Spell spell) {
		UUID uuid = player.getUniqueId();
		long now = System.currentTimeMillis();

		// Even without a global cooldown: it used to be checked only with one.
		Long pause = noCastUntil.get(uuid);
		if (pause != null && pause > now) return false;

		int globalCooldown = services.getSettings().getGlobalCooldown();
		if (globalCooldown > 0 && !spell.isIgnoringGlobalCooldown()) {
			Long until = globalCooldownUntil.get(uuid);
			if (until != null && until > now) return false;
			globalCooldownUntil.put(uuid, now + globalCooldown);
		}

		return true;
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		noCastUntil.remove(event.getPlayer().getUniqueId());
		globalCooldownUntil.remove(event.getPlayer().getUniqueId());
	}

	private void showIcon(Player player, int slot, ItemStack icon) {
		if (icon == null) icon = player.getInventory().getItem(services.getSettings().getSpellIconSlot());
		services.getVolatileCodeHandler().sendFakeSlotUpdate(player, slot, icon);
	}

}
