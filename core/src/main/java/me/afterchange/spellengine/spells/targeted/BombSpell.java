package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.util.RayTraceResult;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.SpellAnimation;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.world.TemporaryBlockListener;

public class BombSpell extends TargetedSpell implements TargetedLocationSpell {

	// The bombs still standing, with the block placed there.
	private final Map<Block, Bomb> blocks;

	private final ConfigData<Material> material;

	private final ConfigData<Integer> fuse;
	private final ConfigData<Integer> interval;

	private final ConfigData<Boolean> checkPlugins;

	private Subspell targetSpell;
	private final String targetSpellName;
	
	public BombSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		material = getConfigDataMaterial("block", Material.STONE);

		fuse = getConfigDataInt("fuse", 100);
		interval = getConfigDataInt("interval", 20);

		checkPlugins = getConfigDataBoolean("check-plugins", true);

		targetSpellName = getConfigString("spell", "");

		blocks = new HashMap<>();
	}
	
	@Override
	public void initialize() {
		super.initialize();

		targetSpell = initSubspell(targetSpellName,
				"BombSpell '" + internalName + "' has an invalid spell defined!",
				true);

		registerEvents(new BombListener());
	}

	@Override
	public void turnOff() {
		blocks.forEach((block, bomb) -> {
			// Only the bombs still there: a block placed there since then stays.
			if (block.getType() == bomb.material) block.setType(Material.AIR);
		});

		blocks.clear();
	}

	@Override
	public CastResult cast(SpellData data) {
		RayTraceResult result = rayTraceBlocks(data);
		if (result == null) return noTarget(data);

		Location target = result.getHitBlock().getRelative(result.getHitBlockFace()).getLocation().add(0.5, 0, 0.5);

		SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, data, target);
		if (!event.callEvent()) return noTarget(event);

		return castAtLocation(event.getSpellData());
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		Material material = this.material.get(data);
		if (!material.isBlock()) return noTarget(data);

		Location loc = data.location();
		Block block = loc.getBlock();
		if (!block.getType().isAir()) return noTarget(data);
		if (checkPlugins.get(data) && !BlockUtils.canPlace(data.caster(), block, material.createBlockData())) return noTarget(data);

		Bomb bomb = new Bomb(material);
		blocks.put(block, bomb);
		block.setType(material);

		playSpellEffects(data);

		int interval = this.interval.get(data);
		int fuse = this.fuse.get(data);

		new SpellAnimation(interval, interval, true, false) {

			private int time = 0;

			@Override
			protected void onTick(int tick) {
				time += interval;
				// Broken since then, even if the same block was placed there again.
				if (blocks.get(block) != bomb || !material.equals(block.getType())) {
					stop(true);
					blocks.remove(block, bomb);
					return;
				}
				if (time >= fuse) {
					stop(true);
					blocks.remove(block);
					block.setType(Material.AIR);
					playSpellEffects(EffectPosition.DELAYED, loc, data);
					if (targetSpell != null) targetSpell.subcast(data);
				} else playSpellEffects(EffectPosition.SPECIAL, loc, data);
			}

		};

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	// Compared by identity: two bombs of the same material are not the same bomb.
	private static final class Bomb {

		private final Material material;

		private Bomb(Material material) {
			this.material = material;
		}

	}

	private class BombListener extends TemporaryBlockListener {

		@Override
		protected boolean isTemporary(Block block) {
			Bomb bomb = blocks.get(block);
			return bomb != null && bomb.material == block.getType();
		}

		@Override
		protected void forget(Block block) {
			blocks.remove(block);
		}

	}

}
