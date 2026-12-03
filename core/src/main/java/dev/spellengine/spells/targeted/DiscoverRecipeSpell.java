package dev.spellengine.spells.targeted;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;

import dev.spellengine.util.*;
import dev.spellengine.PostCastAction;
import dev.spellengine.spells.TargetedSpell;
import dev.spellengine.util.config.ConfigData;
import dev.spellengine.spells.TargetedEntitySpell;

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
		if (!(data.caster() instanceof Player target)) return noTarget(data);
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
