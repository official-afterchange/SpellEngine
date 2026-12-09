package me.afterchange.spellengine.volatilecode;

import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.Listener;
import org.bukkit.configuration.file.YamlConfiguration;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.latest.VolatileCodeLatest;

public class ManagerVolatile {

	private static final VolatileCodeHelper helper = new VolatileCodeHelper() {

		@Override
		public void error(String message) {
			SpellEngine.error(message);
		}

		@Override
		public int scheduleDelayedTask(Runnable task, long delay) {
			return SpellEngine.scheduleDelayedTask(task, delay);
		}

		@Override
		public void cancelTask(int id) {
			SpellEngine.cancelTask(id);
		}

		@Override
		public void registerEvents(Listener listener) {
			SpellEngine.registerEvents(listener);
		}

		@Override
		public YamlConfiguration getMainConfig() {
			return SpellEngine.getMagicConfig().getMainConfig();
		}

		@Override
		public Plugin getPlugin() {
			return SpellEngine.getInstance();
		}

	};

	public static VolatileCodeHandle constructVolatileCodeHandler() {
		// Paper 26.3 and 26.4 are supported: the NMS code compiles to the same bytecode on both.
		try {
			return new VolatileCodeLatest(helper);
		} catch (Throwable throwable) {
			SpellEngine.getInstance().getLogger().log(Level.WARNING, "Failed to initialize volatile code handler for '" + Bukkit.getMinecraftVersion() + "'.", throwable);

			return new VolatileCodeDisabled();
		}
	}

}
