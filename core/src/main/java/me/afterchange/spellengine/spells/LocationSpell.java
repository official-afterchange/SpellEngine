package me.afterchange.spellengine.spells;

import org.bukkit.Location;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.world.LocationUtil;

public class LocationSpell extends InstantSpell {

	private Subspell spellToCast;

	private final String spellToCastName;

	private final ConfigData<String> location;

	public LocationSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		spellToCastName = getConfigString("spell", "");
		location = getConfigDataString("location", "world,0,0,0");
	}

	@Override
	public void initialize() {
		super.initialize();

		spellToCast = initSubspell(spellToCastName, "LocationSpell '" + internalName + "' has an invalid spell defined!");
	}

	@Override
	public CastResult cast(SpellData data) {
		Location location = LocationUtil.fromString(LocationSpell.this.location.get(data));
		if (location == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		data = data.location(location);
		if (spellToCast != null) spellToCast.subcast(data);
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
