package me.afterchange.spellengine.spells.instant;

import org.bukkit.entity.Player;

import io.papermc.paper.dialog.Dialog;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.util.config.dialog.DialogBuilder;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;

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
