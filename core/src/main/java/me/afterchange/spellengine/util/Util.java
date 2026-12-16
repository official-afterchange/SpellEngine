package me.afterchange.spellengine.util;

import org.bukkit.Bukkit;

import me.afterchange.spellengine.runtime.MagicLog;

public class Util {

	public static <E extends Enum<E>> E enumValueSafe(Class<E> clazz, String name) {
		try {
			return Enum.valueOf(clazz, name.toUpperCase());
		} catch (Exception e) {
			return null;
		}
	}

	public static boolean checkPluginsEnabled(String[] plugins) {
		boolean all = true;
		for (String plugin : plugins) {
			if (Bukkit.getPluginManager().isPluginEnabled(plugin)) continue;
			MagicLog.error("Plugin '" + plugin + "' is not enabled.");
			all = false;
		}
		return all;
	}

}
