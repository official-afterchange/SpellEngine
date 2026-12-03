package dev.spellengine.spells.instant;

import org.bukkit.World;
import org.bukkit.entity.Player;

import dev.spellengine.PostCastAction;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.spells.InstantSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;
import dev.spellengine.spells.TargetedLocationSpell;

public class TimeSpell extends InstantSpell implements TargetedEntitySpell, TargetedLocationSpell {

	private final ConfigData<Integer> time;

	private final ConfigData<Boolean> addTime;
	private final ConfigData<Boolean> setPlayerTime;

	private String strAnnounce;

	public TimeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		time = getConfigDataInt("time", getConfigDataInt("time-to-set", 0));

		addTime = getConfigDataBoolean("add-time", false);
		setPlayerTime = getConfigDataBoolean("set-player-time", false);

		strAnnounce = getConfigString("str-announce", "");
	}

	@Override
	public CastResult cast(SpellData data) {
		return setTime(data.caster().getWorld(), data.target(data.caster()));
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		return setTime(data.target().getWorld(), data);
	}

	@Override
	public CastResult castAtLocation(SpellData data) {
		return setTime(data.location().getWorld(), data);
	}

	private CastResult setTime(World world, SpellData data) {
		long time = this.time.get(data);
		if (addTime.get(data)) time += world.getTime();

		if (setPlayerTime.get(data)) {
			if (!(data.target() instanceof Player player)) return noTarget(data);
			player.setPlayerTime(time, true); // Reset with "time: 0".
		} else world.setTime(time);

		sendMessageNear(strAnnounce, data);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	public String getStrAnnounce() {
		return strAnnounce;
	}

	public void setStrAnnounce(String strAnnounce) {
		this.strAnnounce = strAnnounce;
	}

}
