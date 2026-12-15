package me.afterchange.spellengine.spells.instant;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.config.DeprecationNotice;

/**
 * {@code WallSpell} builds on the block the caster looks at: it is a targeted spell, {@code .targeted.WallSpell}. This
 * class keeps {@code .instant.WallSpell} working until 2.0.0.
 */
@Deprecated(since = "1.1.0", forRemoval = true)
public class WallSpell extends me.afterchange.spellengine.spells.targeted.WallSpell {

	private static final DeprecationNotice DEPRECATION = new DeprecationNotice(
		"'.instant.WallSpell' builds on the block the caster looks at: it is a targeted spell.",
		"Use 'spell-class: \".targeted.WallSpell\"' (same options).",
		"'.instant.WallSpell' will be removed in 2.0.0."
	);

	public WallSpell(MagicConfig config, String spellName) {
		super(config, spellName);
		SpellEngine.getDeprecationManager().addDeprecation(this, DEPRECATION);
	}

}
