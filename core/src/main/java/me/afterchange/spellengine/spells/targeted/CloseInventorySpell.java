package me.afterchange.spellengine.spells.targeted;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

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
			MagicScheduler.runLater(() -> {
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
