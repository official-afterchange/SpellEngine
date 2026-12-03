package dev.spellengine.spells;

import java.util.List;

import dev.spellengine.PostCastAction;
import dev.spellengine.SpellEngine;
import dev.spellengine.util.SpellData;
import dev.spellengine.util.CastResult;
import dev.spellengine.util.MagicConfig;
import dev.spellengine.util.config.ConfigData;

public class PermissionSpell extends InstantSpell {

	private final ConfigData<Integer> duration;

	private final List<String> permissionNodes;

	public PermissionSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		duration = getConfigDataInt("duration", 0);
		permissionNodes = getConfigStringList("permission-nodes", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		if (permissionNodes == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		int duration = this.duration.get(data);
		if (duration <= 0) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		for (String node : permissionNodes)
			data.caster().addAttachment(SpellEngine.plugin, node, true, duration);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
