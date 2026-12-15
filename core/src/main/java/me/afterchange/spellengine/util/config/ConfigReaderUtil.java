package me.afterchange.spellengine.util.config;

import java.util.Map;

import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.ConfigurationSection;

public class ConfigReaderUtil {

	public static ConfigurationSection mapToSection(Map<?, ?> map) {
		ConfigurationSection section = new MemoryConfiguration();
		for (Map.Entry<?, ?> entry : map.entrySet()) {
			String key = String.valueOf(entry.getKey());
			if (entry.getValue() instanceof Map<?, ?> inner) section.createSection(key, inner);
			else section.set(key, entry.getValue());
		}
		return section;
	}

}
