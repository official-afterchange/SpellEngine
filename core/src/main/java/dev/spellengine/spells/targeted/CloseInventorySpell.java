package dev.spellengine.spells.targeted;

import org.bukkit.entity.Player;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.MagicSpells;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;

public class CloseInventorySpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Integer> delay;

	public CloseInventorySpell(MagicConfig config, String spellName) {
		super(config, spellName);
		delay = getConfigDataInt("delay", 0);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);

		return close(info.target(), info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);
		return close(target, data);
	}

	private CastResult close(Player target, SpellData data) {
		int delay = this.delay.get(data);

		if (delay > 0) {
			MagicSpells.scheduleDelayedTask(() -> {
				target.closeInventory();
				playSpellEffects(data);
			}, delay);
		} else {
			target.closeInventory();
			playSpellEffects(data);
		}

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
