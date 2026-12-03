package dev.spellengine.spells.passive;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import dev.spellengine.util.Name;
import dev.spellengine.util.OverridePriority;
import dev.spellengine.events.SpellEngineLoadedEvent;
import dev.spellengine.spells.passive.util.PassiveListener;

@Name("spellengineloaded")
public class SpellEngineLoadedListener extends PassiveListener {

	@Override
	public void initialize(@NotNull String var) {
	}

	@OverridePriority
	@EventHandler
	public void onLoaded(SpellEngineLoadedEvent e) {
		for (World world : Bukkit.getWorlds())
			for (LivingEntity livingEntity : world.getLivingEntities())
				if (canTrigger(livingEntity)) passiveSpell.activate(livingEntity);
	}

}
