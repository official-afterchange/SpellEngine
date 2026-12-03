package dev.spellengine.spells.instant;

import org.bukkit.entity.Player;

import io.papermc.paper.dialog.Dialog;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.SpellEngine;
import dev.spellengine.spells.InstantSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;
import dev.spellengine.util.config.dialog.DialogBuilder;

public class DialogSpell extends InstantSpell implements TargetedEntitySpell {

	private ConfigData<Dialog> dialog;

	public DialogSpell(MagicConfig config, String spellName) {
		super(config, spellName);
	}

	@Override
	protected void initializeModifiers() {
		super.initializeModifiers();

		String error = "DialogSpell '" + internalName + "' reports - ";
		dialog = DialogBuilder.create(
			getConfigSection(""),
			extra -> SpellEngine.error(error + extra),
			extra -> SpellEngine.debug("    " + error + extra)
		);
	}

	@Override
	public CastResult cast(SpellData data) {
		return castAtEntity(data.target(data.caster()));
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player player)) return noTarget(data);

		Dialog dialog = this.dialog.get(data);
		if (dialog == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		player.showDialog(dialog);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
