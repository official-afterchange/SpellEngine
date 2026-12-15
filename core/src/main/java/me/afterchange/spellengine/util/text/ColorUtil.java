package me.afterchange.spellengine.util.text;

import java.util.regex.Pattern;

import org.bukkit.Color;

import me.afterchange.spellengine.handlers.DebugHandler;

public class ColorUtil {

	public static final Pattern HEX_PATTERN = Pattern.compile("&(#\\w{6})");

	public static Color getColorFromHexString(String hex, boolean debug) {
		if (hex == null) return null;

		String working = hex.replace("#", "");
		try {
			int value = Integer.parseInt(working, 16);
			return Color.fromRGB(value);
		} catch (IllegalArgumentException e) {
			if (debug) DebugHandler.debugIllegalArgumentException(e);
			return null;
		}
	}

	public static Color getColorFromHexString(String hex) {
		return getColorFromHexString(hex, true);
	}

	public static Color getColorFromARGHexString(String hex, boolean debug) {
		if (hex == null) return null;

		if (hex.startsWith("#")) hex = hex.substring(1);

		try {
			int value = Integer.parseUnsignedInt(hex, 16);
			return Color.fromARGB(value);
		} catch (IllegalArgumentException e) {
			if (debug) DebugHandler.debugIllegalArgumentException(e);
			return null;
		}
	}

	public static Color[] getColorsFromString(String str) {
		int[] colors = new int[] { 0xFF0000 };
		String[] args = str.replace(" ", "").split(",");
		if (args.length > 0) {
			colors = new int[args.length];
			for (int i = 0; i < colors.length; i++) {
				try {
					colors[i] = Integer.parseInt(args[i], 16);
				} catch (NumberFormatException e) {
					colors[i] = 0;
				}
			}
		}

		Color[] c = new Color[colors.length];
		for (int i = 0; i < colors.length; i++) {
			c[i] = Color.fromRGB(colors[i]);
		}
		return c;
	}

}
