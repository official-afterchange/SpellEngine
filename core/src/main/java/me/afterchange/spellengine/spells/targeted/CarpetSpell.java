package me.afterchange.spellengine.spells.targeted;

import java.util.*;
import java.util.Map.Entry;

import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.BlockUtils;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.TemporaryBlockListener;

public class CarpetSpell extends TargetedSpell implements TargetedLocationSpell {

	private final Map<Block, CarpetData> blocks;

	private final ConfigData<Material> material;

	private final int touchCheckInterval;
	private final ConfigData<Integer> radius;
	private final ConfigData<Integer> duration;

	private final ConfigData<Boolean> circle;
	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> removeOnTouch;
	private final ConfigData<Boolean> powerAffectsRadius;

	private final String spellOnTouchName;
	private Subspell spellOnTouch;

	private TouchChecker checker;

	public CarpetSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		material = getConfigDataMaterial("block", Material.WHITE_CARPET);

		radius = getConfigDataInt("radius", 1);
		duration = getConfigDataInt("duration", 0);
		touchCheckInterval = getConfigInt("touch-check-interval", 3);

		circle = getConfigDataBoolean("circle", false);
		checkPlugins = getConfigDataBoolean("check-plugins", true);
		removeOnTouch = getConfigDataBoolean("remove-on-touch", true);
		powerAffectsRadius = getConfigDataBoolean("power-affects-radius", true);

		spellOnTouchName = getConfigString("spell-on-touch", "");

		blocks = new HashMap<>();
	}

	@Override
	public void initialize() {
		super.initialize();

		spellOnTouch = initSubspell(spellOnTouchName,
				"CarpetSpell '" + internalName + "' has an invalid spell-on-touch defined!",
				true);

		registerEvents(new CarpetListener());

		// Touching also matters for remove-on-touch alone, without a spell to cast.
		if (spellOnTouch != null || !removeOnTouch.isConstant() || removeOnTouch.get()) checker = new TouchChecker();
	}

	@Override
	public void turnOff() {
		for (Entry<Block, CarpetData> entry : blocks.entrySet()) {
			// Only the blocks still of the carpet: one gone and replaced since then stays.
			if (entry.getKey().getType() == entry.getValue().material()) entry.getKey().setType(entry.getValue().air());
		}
		blocks.clear();
		if (checker != null) checker.stop();
	}

	@Override
	public CastResult cast(SpellData data) {
		if (targetSelf.get(data)) {
			SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, data, data.caster().getLocation());
			if (!event.callEvent()) return noTarget(event);

			data = event.getSpellData();
		} else {
			TargetInfo<Location> info = getTargetedBlockLocation(data, false);
			if (info.noTarget()) return noTarget(info);

			data = info.spellData();
		}

		return layCarpet(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		if (targetSelf.get(data)) {
			if (!data.hasCaster()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);
			data = data.location(data.caster().getLocation());
		}

		return layCarpet(data);
	}

	private CastResult layCarpet(SpellData data) {
		Location loc = data.location();

		if (!loc.getBlock().isSolid()) {
			int c = 0;
			while (!loc.getBlock().getRelative(0, -1, 0).isSolid() && c <= 2) {
				loc.subtract(0, 1, 0);
				c++;
			}
		} else {
			int c = 0;
			while (loc.getBlock().isSolid() && c <= 2) {
				loc.add(0, 1, 0);
				c++;
			}
		}

		Block b;
		int y = loc.getBlockY();

		int rad = this.radius.get(data);
		if (powerAffectsRadius.get(data)) rad = Math.round(rad * data.power());

		Material material = this.material.get(data);
		if (!material.isBlock()) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		boolean removeOnTouch = this.removeOnTouch.get(data);
		boolean circle = this.circle.get(data);
		boolean checkPlugins = this.checkPlugins.get(data);
		boolean refused = false;

		final Map<Block, CarpetData> laid = new HashMap<>();
		for (int x = loc.getBlockX() - rad; x <= loc.getBlockX() + rad; x++) {
			for (int z = loc.getBlockZ() - rad; z <= loc.getBlockZ() + rad; z++) {
				b = loc.getWorld().getBlockAt(x, y, z);
				if (circle && loc.getBlock().getLocation().distanceSquared(b.getLocation()) > rad * rad) continue;

				if (b.isSolid()) b = b.getRelative(0, 1, 0);
				else if (!b.getRelative(0, -1, 0).isSolid()) b = b.getRelative(0, -1, 0);

				if (!b.isEmpty() || !b.getRelative(0, -1, 0).isSolid()) continue;

				if (checkPlugins && !BlockUtils.canPlace(data.caster(), b, material.createBlockData())) {
					refused = true;
					continue;
				}

				CarpetData carpetData = new CarpetData(data, material, b.getType(), removeOnTouch);
				blocks.put(b, carpetData);
				b.setType(material, false);
				laid.put(b, carpetData);

				Location subLoc = b.getLocation().add(0.5, 0, 0.5);
				playSpellEffects(EffectPosition.TARGET, subLoc, data.location(subLoc));
			}
		}

		if (refused && laid.isEmpty()) return noTarget(data);

		int duration = this.duration.get(data);
		if (duration > 0 && !laid.isEmpty()) {
			MagicScheduler.runLater(() -> {
				laid.forEach((block, carpetData) -> {
					// Gone since then, or laid again by another cast, which has its own duration.
					if (blocks.get(block) != carpetData) return;

					blocks.remove(block);
					if (material.equals(block.getType())) block.setType(carpetData.air);
				});
			}, duration);
		}

		if (data.hasCaster()) playSpellEffects(EffectPosition.CASTER, data.caster(), data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private record CarpetData(SpellData data, Material material, Material air, boolean removeOnTouch) {
	}

	private class CarpetListener extends TemporaryBlockListener {

		@Override
		protected boolean isTemporary(Block block) {
			CarpetData carpetData = blocks.get(block);
			return carpetData != null && carpetData.material == block.getType();
		}

		@Override
		protected void forget(Block block) {
			blocks.remove(block);
		}

	}

	private class TouchChecker implements Runnable {

		private final int taskId;

		private TouchChecker() {
			taskId = MagicScheduler.runRepeating(this, touchCheckInterval, touchCheckInterval);
		}

		@Override
		public void run() {
			for (Entry<Block, CarpetData> entry : new HashSet<>(blocks.entrySet())) {
				Block block = entry.getKey();
				CarpetData carpetData = entry.getValue();
				for (LivingEntity target : block.getLocation().add(0.5, 1.5, 0.5).getNearbyLivingEntities(0.5)) {
					if (!carpetData.material.equals(block.getType())) continue;
					if (!validTargetList.canTarget(carpetData.data.caster(), target)) continue;

					if (carpetData.removeOnTouch) {
						block.setType(carpetData.air);
						blocks.remove(block);
					}

					if (spellOnTouch != null) {
						SpellTargetEvent event = new SpellTargetEvent(CarpetSpell.this, carpetData.data, target);
						if (!event.callEvent()) continue;

						spellOnTouch.subcast(event.getSpellData());
					}
				}
			}
		}

		private void stop() {
			MagicScheduler.cancel(taskId);
		}

	}

}
