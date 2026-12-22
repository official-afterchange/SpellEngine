package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Material;
import org.bukkit.event.Event;
import org.bukkit.entity.Entity;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.ConfigData;

public class GillsSpell extends BuffSpell {

	private static final NamespacedKey MARKER = new NamespacedKey(SpellEngine.getInstance(), "gill_spell_item");

	private final Map<UUID, GillData> entities;

	private final ConfigData<Material> headMaterial;

	private final ConfigData<Boolean> headEffect;
	private final ConfigData<Boolean> refillAirBar;

	public GillsSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		headMaterial = getConfigDataMaterial("head-block", Material.GLASS);

		headEffect = getConfigDataBoolean("head-effect", true);
		refillAirBar = getConfigDataBoolean("refill-air-bar", true);

		entities = new HashMap<>();
	}

	@Override
	public boolean castBuff(SpellData data) {
		GillData gillData;
		if (headEffect.get(data)) {
			EntityEquipment eq = data.target().getEquipment();
			if (eq == null) return false;

			ItemStack item = getHelmet(data);
			if (item == null) return false;

			gillData = new GillData(refillAirBar.get(data), true, eq.getHelmet(), item);
			eq.setHelmet(item);
		} else gillData = new GillData(refillAirBar.get(data), false, null, null);

		entities.put(data.target().getUniqueId(), gillData);
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());

		GillData oldData = entities.get(data.target().getUniqueId());
		if (!oldData.headEffect) {
			entities.remove(data.target().getUniqueId());
			return castBuff(data);
		}

		// The old data keeps the helmet worn before the buff: it stays in place until the new data is ready, so
		// that a failed recast cannot lose that helmet.
		EntityEquipment eq = data.target().getEquipment();
		if (eq == null) return false;

		GillData gillData;
		if (headEffect.get(data)) {
			ItemStack item = getHelmet(data);
			if (item == null) return false;

			gillData = new GillData(refillAirBar.get(data), true, oldData.helmet, item);
			eq.setHelmet(item);
		} else {
			eq.setHelmet(oldData.helmet);
			gillData = new GillData(refillAirBar.get(data), false, null, null);
		}

		entities.put(data.target().getUniqueId(), gillData);
		return true;
	}

	private ItemStack getHelmet(SpellData data) {
		Material headMaterial = this.headMaterial.get(data);
		if (!headMaterial.isBlock() && headMaterial.getEquipmentSlot() != EquipmentSlot.HEAD) return null;

		ItemStack helmet = new ItemStack(headMaterial);
		helmet.editMeta(meta -> meta.getPersistentDataContainer().set(MARKER, PersistentDataType.BOOLEAN, true));

		return helmet;
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return entities.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		GillData data = entities.remove(entity.getUniqueId());
		if (data == null || !data.headEffect) return;

		EntityEquipment eq = entity.getEquipment();
		if (eq != null) eq.setHelmet(data.helmet);

	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return entities.keySet();
	}

	// The player is saved without the buff's head: a reload while offline, or the buff running out while offline,
	// would otherwise keep the head item for good and lose the helmet worn before.
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		Player player = event.getPlayer();
		GillData data = entities.get(player.getUniqueId());
		if (data == null || !data.headEffect) return;

		player.getEquipment().setHelmet(data.helmet);
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		GillData data = entities.get(player.getUniqueId());
		if (data == null) return;

		if (isExpired(player)) {
			turnOff(player);
			return;
		}

		if (data.headEffect) player.getEquipment().setHelmet(data.headItem);
	}

	@EventHandler(ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		if (event.getCause() != DamageCause.DROWNING) return;

		Entity entity = event.getEntity();
		if (!(entity instanceof LivingEntity livingEntity) || !isActive(livingEntity)) return;

		if (isExpired(livingEntity)) {
			turnOff(livingEntity);
			return;
		}

		event.setCancelled(true);
		GillData data = entities.get(livingEntity.getUniqueId());
		if (data.refillAirBar) livingEntity.setRemainingAir(livingEntity.getMaximumAir());
		addUseAndChargeCost(livingEntity);
	}

	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		if (!event.getAction().isRightClick() || event.useItemInHand() == Event.Result.DENY) return;

		GillData data = entities.get(event.getPlayer().getUniqueId());
		if (data == null || !data.headEffect) return;

		EquipmentSlot slot = event.getMaterial().getEquipmentSlot();
		if (slot == EquipmentSlot.HEAD) event.setCancelled(true);
	}

	@EventHandler(ignoreCancelled = true)
	public void onInventoryClick(InventoryClickEvent event) {
		if (event.getSlotType() != InventoryType.SlotType.ARMOR || event.getRawSlot() != 5) return;

		GillData data = entities.get(event.getWhoClicked().getUniqueId());
		if (data != null && data.headEffect) event.setCancelled(true);
	}

	@EventHandler(ignoreCancelled = true)
	public void onInventoryDrag(InventoryDragEvent event) {
		if (event.getInventory().getType() != InventoryType.PLAYER) return;

		HumanEntity entity = event.getWhoClicked();
		if (!isActive(entity)) return;

		Set<Integer> slots = event.getRawSlots();
		if (slots.contains(5)) event.setCancelled(true);
	}

	public Map<UUID, GillData> getEntities() {
		return entities;
	}

	public record GillData(boolean refillAirBar, boolean headEffect, ItemStack helmet, ItemStack headItem) {
	}

}
