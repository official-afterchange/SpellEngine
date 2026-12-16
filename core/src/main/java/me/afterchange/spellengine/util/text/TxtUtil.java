package me.afterchange.spellengine.util.text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;

public class TxtUtil {

	public static String getStringNumber(double number, int places) {
		if (places < 0 || !Double.isFinite(number)) return Double.toString(number);
		return new BigDecimal(number).setScale(places, RoundingMode.HALF_UP).toString();
	}

	public static String getStringNumber(String textNumber, int places) {
		String ret;
		try {
			ret = getStringNumber(Double.parseDouble(textNumber), places);
		} catch (NumberFormatException nfe) {
			ret = textNumber;
		}
		return ret;
	}

	public static List<String> tabCompleteSpellName(CommandSender sender) {
		List<Spell> spells;
		if (sender instanceof ConsoleCommandSender) {
			spells = SpellEngine.services().getSpellRegistry().getSpellsOrdered();
		} else if (sender instanceof Player player) {
			spells = new ArrayList<>(SpellEngine.services().getSpellbook(player).getSpells());
		} else return null;

		boolean added;
		List<String> options = new ArrayList<>();
		for (Spell spell : spells) {
			if (spell.isHelperSpell()) continue;
			if (!spell.canCastByCommand()) continue;

			added = false;
			if (SpellEngine.services().getSettings().tabCompleteInternalNames()) {
				options.add(spell.getInternalName());
				added = true;
			}

			// Add spell name
			String name = spell.getName();
			if (!name.equals(spell.getInternalName())) {
				options.add('"' + ComponentUtil.getPlainString(ComponentUtil.getMiniMessage(spell.getName())) + '"');
				added = true;
			}

			if (!added) options.add(spell.getInternalName());

			String[] aliases = spell.getAliases();
			if (aliases != null) Collections.addAll(options, aliases);
		}
		return options;
	}

	public static List<String> tabCompletePlayerName(CommandSender sender) {
		return tabCompletePlayerName(sender, true);
	}

	public static List<String> tabCompletePlayerName(CommandSender sender, boolean allowSelf) {
		List<String> matches = new ArrayList<>();

		for (Player p : Bukkit.getOnlinePlayers()) {
			if (!sender.isOp() && sender instanceof Player player && !player.canSee(p)) continue;
			if (!allowSelf && p.equals(sender)) continue;

			matches.add(p.getName());
		}

		return matches;
	}

	public static String arrayJoin(String[] array, char with) {
		if (array == null || array.length == 0) return "";
		int len = array.length;
		StringBuilder sb = new StringBuilder(16 + len << 3);
		sb.append(array[0]);
		for (int i = 1; i < len; i++) {
			sb.append(with);
			sb.append(array[i]);
		}
		return sb.toString();
	}

	public static String[] splitParams(String string, int max) {
		String[] words = string.trim().split(" ");
		if (words.length <= 1) return words;

		char quote = ' ';
		List<String> list = new ArrayList<>();
		StringBuilder building = new StringBuilder();

		for (String word : words) {
			if (word.isEmpty()) continue;
			if (max > 0 && list.size() == max - 1) {
				if (!building.isEmpty()) building.append(" ");
				building.append(word);
				continue;
			}

			if (quote == ' ') {
				if (word.length() == 1 || (word.charAt(0) != '"' && word.charAt(0) != '\'')) {
					list.add(word);
					continue;
				}

				quote = word.charAt(0);

				if (quote == word.charAt(word.length() - 1)) {
					quote = ' ';
					list.add(word.substring(1, word.length() - 1));
					continue;
				}

				building = new StringBuilder(word.substring(1));
				continue;
			}

			if (word.charAt(word.length() - 1) == quote) {
				list.add(building.toString() + ' ' + word.substring(0, word.length() - 1));
				building = new StringBuilder();
				quote = ' ';
				continue;
			}
			building.append(' ').append(word);
		}

		if (!building.isEmpty()) list.add(building.toString());

		return list.toArray(new String[0]);
	}

	public static String[] splitParams(String string) {
		return splitParams(string, 0);
	}

	public static String[] splitParams(String[] split, int max) {
		return splitParams(arrayJoin(split, ' '), max);
	}

	public static String[] splitParams(String[] split) {
		return splitParams(arrayJoin(split, ' '), 0);
	}

}
