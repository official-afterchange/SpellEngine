package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;
import me.afterchange.spellengine.util.entity.PlayerUtil;

public class SkinSpell extends TargetedSpell implements TargetedEntitySpell {

	private ConfigData<String> texture;
	private ConfigData<String> signature;

	public SkinSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		texture = getConfigDataString("texture", null);
		signature = getConfigDataString("signature", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);

		String texture = this.texture.get(data);
		if (texture == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		PlayerUtil.setSkin(target, texture, signature.get(data));
		playSpellEffects(data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
