package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.BlockState;
import org.bukkit.event.block.Action;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.RayTraceResult;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.player.PlayerInteractEvent;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellEngineBlockBreakEvent;
import me.afterchange.spellengine.events.SpellEngineBlockPlaceEvent;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.item.ItemUtil;

public class ReachSpell extends BuffSpell {

	private final Map<UUID, ReachData> players;

	private final Set<Material> disallowedBreakBlocks;
	private final Set<Material> disallowedPlaceBlocks;

	private final ConfigData<Boolean> dropBlocks;
	private final ConfigData<Boolean> consumeBlocks;

	public ReachSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		dropBlocks = getConfigDataBoolean("drop-blocks", true);
		consumeBlocks = getConfigDataBoolean("consume-blocks", true);

		players = new HashMap<>();
		disallowedPlaceBlocks = new HashSet<>();
		disallowedBreakBlocks = new HashSet<>();

		List<String> list = getConfigStringList("disallowed-break-blocks", null);
		if (list != null) {
			for (String s : list) {
				Material material = ItemUtil.getMaterial(s);
				if (material == null) continue;
				disallowedBreakBlocks.add(material);
			}
		}

		list = getConfigStringList("disallowed-place-blocks", null);
		if (list != null) {
			for (String s : list) {
				Material material = ItemUtil.getMaterial(s);
				if (material == null) continue;
				disallowedPlaceBlocks.add(material);
			}
		}

	}

	@Override
	public boolean castBuff(SpellData data) {
		if (!(data.target() instanceof Player target)) return false;
		players.put(target.getUniqueId(), new ReachData(data, dropBlocks.get(data), consumeBlocks.get(data)));
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return players.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		players.remove(entity.getUniqueId());
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return players.keySet();
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onPlayerInteract(PlayerInteractEvent event) {
		// The off hand fires the event too: one block per click.
		if (event.getHand() != EquipmentSlot.HAND) return;
		if (!isActive(event.getPlayer())) return;
		Player player = event.getPlayer();

		if (isExpired(player)) {
			turnOff(player);
			return;
		}

		ReachData data = players.get(player.getUniqueId());

		// Get targeted block
		Action action = event.getAction();
		// From the eyes of this player, who may not be the caster of the buff.
		RayTraceResult result = rayTraceBlocks(data.spellData.caster(player));
		if (result == null) return;

		Block targetBlock = result.getHitBlock();
		Block airBlock = result.getHitBlock().getRelative(result.getHitBlockFace());

		if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
			// Break

			// Check for disallowed
			if (disallowedBreakBlocks.contains(targetBlock.getType())) return;

			SpellEngineBlockBreakEvent evt = new SpellEngineBlockBreakEvent(targetBlock, player);
			if (!evt.callEvent()) return;

			// Remove block
			BlockUtils.playBreakEffect(targetBlock);

			// No drops in creative or spectator, as when breaking a block there.
			GameMode mode = player.getGameMode();
			if (data.dropBlocks && (mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE)) targetBlock.breakNaturally();
			else targetBlock.setType(Material.AIR);

			addUseAndChargeCost(player);
		} else if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK && airBlock.isReplaceable()) {
			// Place
			ItemStack item = player.getInventory().getItemInMainHand();
			if (item.isEmpty()) return;

			// Check for block in hand and for disallowed
			Material type = item.getType();
			if (!type.isBlock() || disallowedPlaceBlocks.contains(type)) return;

			// Place block
			BlockData blockData = type.createBlockData();
			if (!airBlock.canPlace(blockData)) return;

			BlockState oldState = airBlock.getState();
			airBlock.setBlockData(blockData);

			// Call event
			SpellEngineBlockPlaceEvent evt = new SpellEngineBlockPlaceEvent(airBlock, oldState, targetBlock, item, player, true);
			if (!evt.callEvent()) {
				// Cancelled, revert
				oldState.update(true);
				return;
			}

			// The block is placed: no vanilla placement on top of it.
			event.setCancelled(true);

			// Remove item from hand
			if (data.consumeBlocks && player.getGameMode() != GameMode.CREATIVE) {
				if (item.getAmount() > 1) {
					item.setAmount(item.getAmount() - 1);
					player.getEquipment().setItemInMainHand(item);
				} else {
					player.getEquipment().setItemInMainHand(null);
				}
			}

			addUseAndChargeCost(player);
		}
	}

	public Map<UUID, ReachData> getPlayers() {
		return players;
	}

	public Set<Material> getDisallowedBreakBlocks() {
		return disallowedBreakBlocks;
	}

	public Set<Material> getDisallowedPlaceBlocks() {
		return disallowedPlaceBlocks;
	}

	public record ReachData(SpellData spellData, boolean dropBlocks, boolean consumeBlocks) {
	}

}
