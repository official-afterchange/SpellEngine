package me.afterchange.spellengine.spells.targeted;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.NamespacedKey;
import org.bukkit.structure.Structure;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.world.LocationUtil;

public class StructureSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<String> structureKey;
	private final ConfigData<StructureRotation> rotation;
	private final ConfigData<Mirror> mirror;
	private final ConfigData<Integer> palette;
	private final ConfigData<Float> integrity;
	private final ConfigData<Boolean> includeEntities;

	private final ConfigData<Vector> relativeOffset;

	private final ConfigData<Vector> absoluteOffset;

	private final ConfigData<Boolean> pointBlank;

	public StructureSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		structureKey = getConfigDataString("structure-key", "");

		rotation = getConfigDataEnum("rotation", StructureRotation.class, StructureRotation.NONE);
		mirror = getConfigDataEnum("mirror", Mirror.class, Mirror.NONE);
		palette = getConfigDataInt("palette", 0);
		integrity = getConfigDataFloat("integrity", 1);
		includeEntities = getConfigDataBoolean("include-entities", true);

		relativeOffset = getConfigDataVector("relative-offset", new Vector());
		absoluteOffset = getConfigDataVector("absolute-offset", new Vector());

		pointBlank = getConfigDataBoolean("point-blank", false);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (pointBlank.get(data)) {
			SpellTargetLocationEvent targetEvent = new SpellTargetLocationEvent(this, data, data.caster().getLocation());
			if (!targetEvent.callEvent()) return noTarget(targetEvent);
			data = targetEvent.getSpellData();
		} else {
			TargetInfo<Location> info = getTargetedBlockLocation(data);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();
		}

		return castAtLocation(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		String keyString = structureKey.get(data);
		NamespacedKey key = null;
		try {
			key = NamespacedKey.fromString(keyString);
		} catch (IllegalArgumentException ignored) {
			// Reported below.
		}
		if (key == null) {
			SpellEngine.error("StructureSpell '" + internalName + "' has an invalid 'structure' key: '" + keyString + "'.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Structure structure = Bukkit.getStructureManager().loadStructure(key);
		if (structure == null) {
			SpellEngine.error("StructureSpell '" + internalName + "' could not find structure '" + key + "'.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Location target = data.location();

		Vector relativeOffset = this.relativeOffset.get(data);
		LocationUtil.applyRelativeOffset(target, relativeOffset);
		data = data.location(target);

		Vector absoluteOffset = this.absoluteOffset.get(data);
		target.add(absoluteOffset);
		data = data.location(target);

		structure.place(data.location(), includeEntities.get(data), rotation.get(data), mirror.get(data), palette.get(data), integrity.get(data), random);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
