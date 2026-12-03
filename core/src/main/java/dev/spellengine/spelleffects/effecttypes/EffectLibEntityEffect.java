package dev.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;

import dev.spellengine.util.Name;
import dev.spellengine.util.SpellData;

@Name("effectlibentity")
public class EffectLibEntityEffect extends EffectLibEffect {
	
	@Override
	protected Runnable playEffectEntity(final Entity e, final SpellData data) {
		if (!initialize()) return null;
		return manager.start(className, getParameters(data), e);
	}

}
