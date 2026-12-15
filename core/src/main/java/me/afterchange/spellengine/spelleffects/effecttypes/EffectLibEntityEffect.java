package me.afterchange.spellengine.spelleffects.effecttypes;

import org.bukkit.entity.Entity;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;

@Name("effectlibentity")
public class EffectLibEntityEffect extends EffectLibEffect {
	
	@Override
	protected Runnable playEffectEntity(final Entity e, final SpellData data) {
		if (!initialize()) return null;
		return manager.start(className, getParameters(data), e);
	}

}
