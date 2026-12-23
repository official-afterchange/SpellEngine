package me.afterchange.spellengine.skript;

import org.bukkit.plugin.java.JavaPlugin;

import ch.njol.skript.Skript;

/**
 * SpellEngine in Skript: spell events, and the syntax to cast, teach and read spells, mana, cooldowns and variables.
 */
public class SpellEngineSkript extends JavaPlugin {

	@Override
	public void onEnable() {
		// Skript only takes new syntax until its first tick: enabled later (by a plugin manager), it would throw.
		if (!Skript.isAcceptRegistrations()) {
			getLogger().severe("Skript no longer accepts new syntax: restart the server to use this addon.");
			getServer().getPluginManager().disablePlugin(this);
			return;
		}

		Skript.instance().registerAddon(SpellEngineSkript.class, "SpellEngineSkript").loadModules(new SpellModule());
	}

}
