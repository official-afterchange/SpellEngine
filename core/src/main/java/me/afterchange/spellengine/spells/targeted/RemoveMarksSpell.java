package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.UUID;
import java.util.Iterator;

import org.bukkit.World;
import org.bukkit.Location;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.instant.MarkSpell;
import me.afterchange.spellengine.spells.TargetedLocationSpell;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.runtime.MagicLog;

public class RemoveMarksSpell extends TargetedSpell implements TargetedLocationSpell {

	private final ConfigData<Float> radius;

	private final ConfigData<Boolean> pointBlank;
	private final ConfigData<Boolean> powerAffectsRadius;

	private MarkSpell markSpell;
	private String markSpellName;

	public RemoveMarksSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		radius = getConfigDataFloat("radius", 10F);

		pointBlank = getConfigDataBoolean("point-blank", false);
		powerAffectsRadius = getConfigDataBoolean("power-affects-radius", true);

		markSpellName = getConfigString("mark-spell", "");
	}

	@Override
	public void initialize() {
		super.initialize();

		Spell spell = services.getSpellRegistry().getByInternalName(markSpellName);
		if (spell instanceof MarkSpell mark) {
			markSpell = mark;
			markSpellName = null;
			return;
		}

		MagicLog.error("RemoveMarksSpell '" + internalName + "' has an invalid mark-spell '" + markSpellName + "' defined!");
		markSpellName = null;
	}

	@Override
	public CastResult cast(SpellData data) {
		if (pointBlank.get(data)) {
			SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, data, data.caster().getLocation());
			if (!event.callEvent()) return noTarget(event);
			data = event.getSpellData();
		} else {
			TargetInfo<Location> info = getTargetedBlockLocation(data, false);
			if (info.noTarget()) return noTarget(info);
			data = info.spellData();
		}

		return castAtLocation(data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		// An invalid mark-spell was reported on load.
		if (markSpell == null) return noTarget(data);

		float radSq = radius.get(data);
		if (powerAffectsRadius.get(data)) radSq *= data.power();
		radSq *= radSq;

		Location loc = data.location();

		Map<UUID, Location> marks = markSpell.getMarks();
		Iterator<UUID> iter = marks.keySet().iterator();
		World locWorld = loc.getWorld();

		while (iter.hasNext()) {
			Location l = marks.get(iter.next());
			if (!l.getWorld().equals(locWorld)) continue;
			if (l.distanceSquared(loc) < radSq) iter.remove();
		}

		markSpell.setMarks(marks);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
