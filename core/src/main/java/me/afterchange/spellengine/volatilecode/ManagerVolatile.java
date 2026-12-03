package me.afterchange.spellengine.volatilecode;

import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.Listener;
import org.bukkit.configuration.file.YamlConfiguration;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.volatilecode.latest.VolatileCodeLatest;

public class ManagerVolatile {

	private static final Map<String, String> COMPATIBLE_VERSIONS = Map.of(
	);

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
		String mcVersion = Bukkit.getMinecraftVersion();
		String convertedVersion = COMPATIBLE_VERSIONS.getOrDefault(mcVersion, mcVersion);
		String version = "v" + convertedVersion.replace(".", "_");

		try {
			Class<?> volatileCode;
			try {
				volatileCode = Class.forName("me.afterchange.spellengine.volatilecode." + version + ".VolatileCode_" + version);
			} catch (ClassNotFoundException _) {
				VolatileCodeHandle handle = new VolatileCodeLatest(helper);
				SpellEngine.log("Using latest volatile code handler.");

				return handle;
			}

			VolatileCodeHandle handle = (VolatileCodeHandle) volatileCode.getConstructor(VolatileCodeHelper.class).newInstance(helper);
			SpellEngine.log("Found volatile code handler for '" + mcVersion + "'.");

			return handle;
		} catch (Throwable throwable) {
			SpellEngine.error("Failed to initialize volatile code handler for '" + mcVersion + "'.");
			throwable.printStackTrace();

			return new VolatileCodeDisabled();
		}
	}

}
