package me.afterchange.spellengine.util.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.handlers.DebugHandler;
import me.afterchange.spellengine.handlers.PotionEffectHandler;
import me.afterchange.spellengine.util.BooleanUtils;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.config.ConfigReaderUtil;

public class PotionUtil {

	private PotionUtil() {
	}

	// - <potionEffectType> (amplifier) (duration) (ambient) (particles) (icon)
	public static PotionEffect buildPotionEffect(String effectString) {
		String[] data = effectString.split(" ");
		PotionEffectType type = PotionEffectHandler.getPotionEffectType(data[0]);

		if (type == null) {
			SpellEngine.error('\'' + data[0] + "' could not be connected to a potion effect type");
			return null;
		}

		int amplifier = 0;
		if (data.length > 1) {
			try {
				amplifier = Integer.parseInt(data[1]);
			} catch (NumberFormatException ex) {
				DebugHandler.debugNumberFormat(ex);
			}
		}

		int duration = 600;
		if (data.length > 2) {
			try {
				duration = Integer.parseInt(data[2]);
			} catch (NumberFormatException ex) {
				DebugHandler.debugNumberFormat(ex);
			}
		}

		boolean ambient = data.length > 3 && (BooleanUtils.isYes(data[3]) || data[3].equalsIgnoreCase("ambient"));

		boolean particles = data.length > 4 && (BooleanUtils.isYes(data[4]) || data[4].equalsIgnoreCase("particles"));

		boolean icon = data.length > 5 && (BooleanUtils.isYes(data[5]) || data[5].equalsIgnoreCase("icon"));

		return new PotionEffect(type, duration, amplifier, ambient, particles, icon);
	}

	// - <potionEffectType> (duration)
	public static PotionEffect buildSuspiciousStewPotionEffect(String effectString) {
		String[] data = effectString.split(" ");
		PotionEffectType t = PotionEffectHandler.getPotionEffectType(data[0]);

		if (t == null) {
			SpellEngine.error('\'' + data[0] + "' could not be connected to a potion effect type");
			return null;
		}

		int duration = 600;
		if (data.length > 1) {
			try {
				duration = Integer.parseInt(data[1]);
			} catch (NumberFormatException ex) {
				DebugHandler.debugNumberFormat(ex);
			}
		}
		return new PotionEffect(t, duration, 0, true);
	}

	@Nullable
	public static List<ConfigData<PotionEffect>> getPotionEffects(@Nullable List<?> potionEffectData, @Nullable String internalName) {
		return getPotionEffects(potionEffectData, internalName, false, false);
	}

	@Nullable
	public static List<ConfigData<PotionEffect>> getPotionEffects(@Nullable List<?> potionEffectData, @Nullable String internalName, boolean spellPowerAffectsDuration, boolean spellPowerAffectsStrength) {
		if (potionEffectData == null || potionEffectData.isEmpty()) return null;

		List<ConfigData<PotionEffect>> potionEffects = new ArrayList<>();

		for (Object potionEffectObj : potionEffectData) {
			if (potionEffectObj instanceof String potionEffectString) {
				String[] data = potionEffectString.split(" ");

				PotionEffectType type = PotionEffectHandler.getPotionEffectType(data[0]);
				if (type == null) {
					SpellEngine.error("Invalid potion effect string '" + potionEffectString + "'" + (internalName == null ? "" : " in spell '" + internalName + "'."));
					continue;
				}

				int duration = 0;
				if (data.length >= 2) {
					try {
						duration = Integer.parseInt(data[1]);
					} catch (NumberFormatException e) {
						SpellEngine.error("Invalid duration '" + duration + "' in potion effect string '" + potionEffectString + "'" + (internalName == null ? "" : " in spell '" + internalName + "'."));
						continue;
					}
				}

				int strength = 0;
				if (data.length >= 3) {
					try {
						strength = Integer.parseInt(data[2]);
					} catch (NumberFormatException e) {
						SpellEngine.error("Invalid strength '" + strength + "' in potion effect string '" + potionEffectString + "'" + (internalName == null ? "" : " in spell '" + internalName + "'."));
						continue;
					}
				}

				boolean particles = data.length < 4 || !Boolean.parseBoolean(data[3]);
				boolean ambient = data.length >= 5 && Boolean.parseBoolean(data[4]);
				boolean icon = data.length < 6 || Boolean.parseBoolean(data[5]);

				if (data.length > 6)
					SpellEngine.error("Trailing data found in potion effect string '" + potionEffectString + "'" + (internalName == null ? "" : " in spell '" + internalName + "'."));

				if (spellPowerAffectsDuration || spellPowerAffectsStrength) {
					int finalDuration = duration;
					int finalStrength = strength;

					ConfigData<PotionEffect> effect;
					if (!spellPowerAffectsStrength)
						effect = spellData -> new PotionEffect(type, Math.round(finalDuration * spellData.power()), finalStrength, ambient, particles, icon);
					else if (!spellPowerAffectsDuration)
						effect = spellData -> new PotionEffect(type, finalDuration, Math.round(finalStrength * spellData.power()), ambient, particles, icon);
					else
						effect = spellData -> new PotionEffect(type, Math.round(finalDuration * spellData.power()), Math.round(finalStrength * spellData.power()), ambient, particles, icon);

					potionEffects.add(effect);
				} else {
					PotionEffect effect = new PotionEffect(type, duration, strength, ambient, particles, icon);
					potionEffects.add(spellData -> effect);
				}
			} else if (potionEffectObj instanceof Map<?, ?> potionEffectMap) {
				ConfigurationSection section = ConfigReaderUtil.mapToSection(potionEffectMap);

				ConfigData<PotionEffectType> type = ConfigDataUtil.getPotionEffectType(section, "type", PotionEffectType.SPEED);
				ConfigData<Integer> duration = ConfigDataUtil.getInteger(section, "duration", 0);
				ConfigData<Integer> strength = ConfigDataUtil.getInteger(section, "strength", 0);
				ConfigData<Boolean> ambient = ConfigDataUtil.getBoolean(section, "ambient", false);
				ConfigData<Boolean> hidden = ConfigDataUtil.getBoolean(section, "hidden", false);
				ConfigData<Boolean> icon = ConfigDataUtil.getBoolean(section, "icon", true);

				ConfigData<PotionEffect> effect = spellData -> {
					int d = duration.get(spellData);
					if (spellPowerAffectsDuration) d = Math.round(d * spellData.power());

					int s = strength.get(spellData);
					if (spellPowerAffectsStrength) s = Math.round(s * spellData.power());

					return new PotionEffect(
						type.get(spellData),
						d,
						s,
						ambient.get(spellData),
						!hidden.get(spellData),
						icon.get(spellData)
					);
				};

				potionEffects.add(effect);
			}
		}

		return potionEffects.isEmpty() ? null : potionEffects;
	}

}
