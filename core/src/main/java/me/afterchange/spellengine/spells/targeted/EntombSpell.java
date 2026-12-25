package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockBreakEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.world.TemporaryBlockListener;

public class EntombSpell extends TargetedSpell implements TargetedEntitySpell {
	
	// The tomb blocks still standing, with the block placed there.
	private final Map<Block, BlockData> blocks;

	private final ConfigData<BlockData> blockType;
	
	private final ConfigData<Integer> duration;

	private final boolean allowBreaking;
	private final ConfigData<Boolean> closeTopAndBottom;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> powerAffectsDuration;

	private final String blockDestroyMessage;
	
	public EntombSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		blockType = getConfigDataBlockData("block-type", Material.GLASS.createBlockData());

		duration = getConfigDataInt("duration", 20);

		allowBreaking = getConfigBoolean("allow-breaking", true);
		closeTopAndBottom = getConfigDataBoolean("close-top-and-bottom", true);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		powerAffectsDuration = getConfigDataBoolean("power-affects-duration", true);

		blockDestroyMessage = getConfigString("block-destroy-message", "");
		
		blocks = new HashMap<>();
	}
	
	@Override
	public void initialize() {
		super.initialize();

		registerEvents(new TombListener());
	}

	@Override
	public void turnOff() {
		for (Block block : new ArrayList<>(blocks.keySet())) removeBlock(block, SpellData.NULL);
		blocks.clear();
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		List<Block> tempBlocks = new ArrayList<>();
		List<Block> tombBlocks = new ArrayList<>();

		LivingEntity target = data.target();
		Block feet = target.getLocation().getBlock();
		float pitch = target.getLocation().getPitch();
		float yaw = target.getLocation().getYaw();

		tempBlocks.add(feet.getRelative(1, 0, 0));
		tempBlocks.add(feet.getRelative(1, 1, 0));
		tempBlocks.add(feet.getRelative(-1, 0, 0));
		tempBlocks.add(feet.getRelative(-1, 1, 0));
		tempBlocks.add(feet.getRelative(0, 0, 1));
		tempBlocks.add(feet.getRelative(0, 1, 1));
		tempBlocks.add(feet.getRelative(0, 0, -1));
		tempBlocks.add(feet.getRelative(0, 1, -1));

		if (closeTopAndBottom.get(data)) {
			tempBlocks.add(feet.getRelative(0, -1, 0));
			tempBlocks.add(feet.getRelative(0, 2, 0));
		}

		BlockData blockType = this.blockType.get(data);
		boolean checkPlugins = this.checkPlugins.get(data);
		boolean refused = false;
		for (Block b : tempBlocks) {
			if (!b.getType().isAir()) continue;
			if (checkPlugins && !BlockUtils.canPlace(data.caster(), b, blockType)) refused = true;
			else tombBlocks.add(b);
		}
		if (refused && tombBlocks.isEmpty()) return noTarget(data);

		Location tpLoc = feet.getLocation().add(0.5, 0, 0.5);
		tpLoc.setYaw(yaw);
		tpLoc.setPitch(pitch);
		target.teleportAsync(tpLoc);

		for (Block b : tombBlocks) {
			b.setBlockData(blockType);
			playSpellEffects(EffectPosition.SPECIAL, b.getLocation().add(0.5, 0.5, 0.5), data);
		}

		for (Block b : tombBlocks) blocks.put(b, blockType);

		int duration = this.duration.get(data);
		if (powerAffectsDuration.get(data)) duration = Math.round(duration * data.power());

		if (duration > 0 && !tombBlocks.isEmpty())
			MagicScheduler.runLater(() -> removeTomb(tombBlocks, data), duration);

		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private void removeTomb(List<Block> entomb, SpellData data) {
		for (Block block : entomb) removeBlock(block, data);
	}

	/**
	 * Removes a tomb block, only if it is still the block the tomb placed: a block broken and placed again by a
	 * player since then stays.
	 */
	private void removeBlock(Block block, SpellData data) {
		BlockData placed = blocks.remove(block);
		if (placed == null || !block.getBlockData().matches(placed)) return;

		block.setType(Material.AIR);
		playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, block.getLocation().add(0.5, 0.5, 0.5), data);
	}

	private class TombListener extends TemporaryBlockListener {

		@Override
		protected boolean isTemporary(Block block) {
			BlockData placed = blocks.get(block);
			return placed != null && placed.getMaterial() == block.getType();
		}

		@Override
		protected void forget(Block block) {
			blocks.remove(block);
		}

		@Override
		protected boolean isUnbreakable(Block block) {
			return !allowBreaking;
		}

	}

	@EventHandler
	public void onBlockBreak(BlockBreakEvent event) {
		if (!blocks.containsKey(event.getBlock())) return;
		event.setCancelled(true);
		if (allowBreaking) {
			event.getBlock().setType(Material.AIR);
			blocks.remove(event.getBlock());
		}
		if (!blockDestroyMessage.isEmpty()) MessageUtil.sendMessage(event.getPlayer(), blockDestroyMessage);
	}

}
