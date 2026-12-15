package me.afterchange.spellengine.spells.targeted;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.block.BlockState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.block.data.BlockData;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellEngineBlockPlaceEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.item.ItemUtil;

public class BuildSpell extends TargetedSpell implements TargetedLocationSpell {

	private final Set<Material> allowedTypes;

	private final String strCantBuild;
	private final String strInvalidBlock;

	private final ConfigData<Integer> slot;

	private final ConfigData<Boolean> consumeBlock;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> playBreakEffect;

	public BuildSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		strCantBuild = getConfigString("str-cant-build", "You can't build there.");
		strInvalidBlock = getConfigString("str-invalid-block", "You can't build that block.");

		slot = getConfigDataInt("slot", 0);

		consumeBlock = getConfigDataBoolean("consume-block", true);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		playBreakEffect = getConfigDataBoolean("show-effect", true);

		List<String> materials = getConfigStringList("allowed-types", null);
		if (materials == null) {
			materials = new ArrayList<>();
			materials.add("GRASS_BLOCK");
			materials.add("STONE");
			materials.add("DIRT");
		}

		allowedTypes = new HashSet<>();
		for (String str : materials) {
			Material material = ItemUtil.getMaterial(str);
			if (material == null) {
				SpellEngine.error("BuildSpell '" + internalName + "' has an invalid material '" + str + "' defined!");
				continue;
			}
			if (!material.isBlock()) {
				SpellEngine.error("BuildSpell '" + internalName + "' has a non block material '" + str + "' defined!");
				continue;
			}

			allowedTypes.add(material);
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player player)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int slot = this.slot.get(data);

		ItemStack item = player.getInventory().getItem(slot);
		if (item == null || isDenied(item.getType())) return noTarget(strInvalidBlock, data);

		RayTraceResult result = rayTraceBlocks(data);
		if (result == null) return noTarget(strCantBuild, data);

		Block against = result.getHitBlock();
		Block block = against.getRelative(result.getHitBlockFace());
		data = data.location(block.getLocation());

		boolean built = build(player, block, against, item, slot, data);
		return built ? new CastResult(PostCastAction.HANDLE_NORMALLY, data) : noTarget(strCantBuild, data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (!(data.caster() instanceof Player player)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int slot = this.slot.get(data);

		ItemStack item = player.getInventory().getItem(slot);
		if (item == null || isDenied(item.getType())) return noTarget(strInvalidBlock, data);

		Block block = data.location().getBlock();

		boolean built = build(player, block, block, item, slot, data);
		return built ? new CastResult(PostCastAction.HANDLE_NORMALLY, data) : noTarget(strCantBuild, data);
	}

	private boolean isDenied(Material mat) {
		return !mat.isBlock() || allowedTypes == null || !allowedTypes.contains(mat);
	}

	private boolean build(Player player, Block block, Block against, ItemStack item, int slot, SpellData data) {
		if (!block.isReplaceable()) return false;

		BlockData blockData = item.getType().createBlockData();
		if (!block.canPlace(blockData)) return false;

		BlockState previousState = block.getState();
		block.setBlockData(blockData);

		if (checkPlugins.get(data)) {
			SpellEngineBlockPlaceEvent event = new SpellEngineBlockPlaceEvent(block, previousState, against, player.getEquipment().getItemInMainHand(), player, true);
			EventUtil.call(event);
			if (event.isCancelled() && block.getType() == item.getType()) {
				previousState.update(true);
				return false;
			}
		}

		if (playBreakEffect.get(data)) BlockUtils.playBreakEffect(block);

		if (consumeBlock.get(data)) {
			int amt = item.getAmount() - 1;
			if (amt > 0) {
				item.setAmount(amt);
				player.getInventory().setItem(slot, item);
			} else player.getInventory().setItem(slot, null);
		}

		playSpellEffects(data);

		return true;
	}

}
