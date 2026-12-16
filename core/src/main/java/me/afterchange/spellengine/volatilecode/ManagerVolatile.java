package me.afterchange.spellengine.volatilecode;

import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.Listener;
import org.bukkit.configuration.file.YamlConfiguration;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.latest.VolatileCodeLatest;
import me.afterchange.spellengine.volatilecode.v26_2.VolatileCode_v26_2;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.runtime.MagicEvents;

public class ManagerVolatile {

	private static final VolatileCodeHelper helper = new VolatileCodeHelper() {

		@Override
		public void error(String message) {
			MagicLog.error(message);
		}

		@Override
		public int scheduleDelayedTask(Runnable task, long delay) {
			return MagicScheduler.runLater(task, delay);
		}

		@Override
		public void cancelTask(int id) {
			MagicScheduler.cancel(id);
		}

		@Override
		public void registerEvents(Listener listener) {
			MagicEvents.register(listener);
		}

		@Override
		public YamlConfiguration getMainConfig() {
			return SpellEngine.services().getMagicConfig().getMainConfig();
		}

		@Override
		public Plugin getPlugin() {
			return SpellEngine.getInstance();
		}

	};

	public static VolatileCodeHandle constructVolatileCodeHandler() {
		// Paper 26.3 and 26.4 use the latest NMS code (it compiles to the same bytecode on both);
		// Paper 26.2 only differs in how toasts are sent.
		try {
			String version = Bukkit.getMinecraftVersion();
			if (version.equals("26.2") || version.startsWith("26.2.")) return new VolatileCode_v26_2(helper);

			return new VolatileCodeLatest(helper);
		} catch (Throwable throwable) {
			MagicLog.log(Level.WARNING, "Failed to initialize volatile code handler for '" + Bukkit.getMinecraftVersion() + "'.", throwable);

			return new VolatileCodeDisabled();
		}
	}

}
