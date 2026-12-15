package me.afterchange.spellengine.spells.targeted;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class DiscoverRecipeSpell extends TargetedSpell implements TargetedEntitySpell {

	private final ConfigData<Boolean> discover;

	private final ConfigData<NamespacedKey> recipe;

	public DiscoverRecipeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		discover = getConfigDataBoolean("discover", true);

		recipe = getConfigDataNamespacedKey("recipe", null);
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<Player> info = getTargetedPlayer(data);
		if (info.noTarget()) return noTarget(info);
		return discover(info.target(), info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (!(data.target() instanceof Player target)) return noTarget(data);
		return discover(target, data);
	}

	private CastResult discover(Player target, SpellData data) {
		NamespacedKey recipe = this.recipe.get(data);
		if (recipe == null) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		if (discover.get(data)) target.discoverRecipe(recipe);
		else target.undiscoverRecipe(recipe);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

}
