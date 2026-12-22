package me.afterchange.spellengine.spelleffects.effecttypes;

import java.util.List;
import java.util.ArrayList;

import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.configuration.ConfigurationSection;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spelleffects.SpellEffect;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("fireworks")
public class FireworksEffect extends SpellEffect {

	public static final NamespacedKey MS_FIREWORK = new NamespacedKey(SpellEngine.getInstance(), "fireworks_effect");

	private ConfigData<Integer> type;
	private ConfigData<Integer> flightDuration;

	private ConfigData<Boolean> trail;
	private ConfigData<Boolean> flicker;

	private int[] colors = new int[] { 0xFF0000 };
	private int[] fadeColors = new int[] { 0xFF0000 };

	@Override
	public void loadFromConfig(ConfigurationSection config) {
		type = ConfigDataUtil.getInteger(config, "type", 0);
		flightDuration = ConfigDataUtil.getInteger(config, "flight", 0);

		trail = ConfigDataUtil.getBoolean(config, "trail", false);
		flicker = ConfigDataUtil.getBoolean(config, "flicker", false);

		colors = parseColors(config.getString("colors", "FF0000"), "colors");
		// No fade by default: an empty list used to give a black fade.
		fadeColors = parseColors(config.getString("fade-colors", ""), "fade-colors");
		// A firework needs a color.
		if (colors.length == 0) colors = new int[] { 0xFF0000 };
	}

	@Override
	public Runnable playEffectLocation(Location location, SpellData data) {
		FireworkEffect.Type t = FireworkEffect.Type.BALL;
		int type = this.type.get(data);
		if (type == 1) t = FireworkEffect.Type.BALL_LARGE;
		else if (type == 2) t = FireworkEffect.Type.STAR;
		else if (type == 3) t = FireworkEffect.Type.CREEPER;
		else if (type == 4) t = FireworkEffect.Type.BURST;

		Color[] c1 = new Color[colors.length];
		for (int i = 0; i < colors.length; i++) {
			c1[i] = Color.fromRGB(colors[i]);
		}
		Color[] c2 = new Color[fadeColors.length];
		for (int i = 0; i < fadeColors.length; i++) {
			c2[i] = Color.fromRGB(fadeColors[i]);
		}

		FireworkEffect effect = FireworkEffect.builder()
				.flicker(flicker.get(data))
				.trail(trail.get(data))
				.with(t)
				.withColor(c1)
				.withFade(c2)
				.build();

		location.getWorld().spawn(location, Firework.class, firework -> {
			FireworkMeta meta = firework.getFireworkMeta();
			meta.addEffect(effect);
			meta.setPower(0);
			firework.setFireworkMeta(meta);

			firework.setSilent(true);
			firework.setTicksToDetonate(flightDuration.get(data));

			firework.getPersistentDataContainer().set(MS_FIREWORK, PersistentDataType.BOOLEAN, true);
		});

		return null;
	}

	private static int[] parseColors(String value, String option) {
		List<Integer> colors = new ArrayList<>();
		for (String color : value.replace(" ", "").split(",")) {
			if (color.isEmpty()) continue;

			try {
				colors.add(Integer.parseInt(color, 16));
			} catch (NumberFormatException e) {
				MagicLog.error("Invalid color '" + color + "' in '" + option + "' of a fireworks effect: expected a hex color such as FF0000.");
			}
		}
		return colors.stream().mapToInt(Integer::intValue).toArray();
	}

}
