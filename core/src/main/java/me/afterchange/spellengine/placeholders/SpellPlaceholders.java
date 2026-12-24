package me.afterchange.spellengine.placeholders;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.mana.ManaHandler;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.SpellEngineServices;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.variables.Variable;
import me.afterchange.spellengine.util.managers.VariableManager;
import me.afterchange.spellengine.variables.variabletypes.GlobalVariable;
import me.afterchange.spellengine.variables.variabletypes.GlobalStringVariable;

/**
 * The values of the <code>%spellengine_...%</code> placeholders, without anything of PlaceholderAPI, which may be
 * missing. Reads the services of the current load each time, so a reload needs nothing here.
 */
public final class SpellPlaceholders {

	private static final int DEFAULT_DECIMALS = 1;
	private static final int MAX_DECIMALS = 9;

	private SpellPlaceholders() {}

	/**
	 * @param player the player the placeholder is about, null when there is none
	 * @param params the placeholder, without <code>spellengine_</code>
	 * @return the value; empty when there is nothing to show; null when it is no placeholder of SpellEngine (such as an
	 * unknown spell), which PlaceholderAPI then shows as it is written
	 */
	@Nullable
	public static String resolve(@Nullable Player player, @NotNull String params) {
		if (!SpellEngine.isLoaded()) return "";
		SpellEngineServices services = SpellEngine.services();

		if (params.startsWith("variable_")) return variable(services, player, params.substring("variable_".length()));
		if (player == null) return "";

		switch (params) {
			case "mana", "mana_max", "mana_percent", "mana_regen" -> {
				return mana(services, player, params);
			}
			case "selected_spell" -> {
				Spell spell = selectedSpell(services, player);
				return spell == null ? "" : name(spell);
			}
		}

		// "<placeholder>,<decimals>"
		int decimals = DEFAULT_DECIMALS;
		int comma = params.lastIndexOf(',');
		if (comma >= 0) {
			decimals = decimals(params.substring(comma + 1));
			if (decimals < 0) return null;
			params = params.substring(0, comma);
		}

		if (params.equals("selected_spell_cooldown")) {
			Spell spell = selectedSpell(services, player);
			return spell == null ? "" : cooldown(spell, player, decimals);
		}

		Spell spell;
		if ((spell = spell(services, params, "cooldown_")) != null) return cooldown(spell, player, decimals);
		if ((spell = spell(services, params, "charges_")) != null) return String.valueOf(spell.getCharges() - spell.getCharges(player));
		if ((spell = spell(services, params, "charges_max_")) != null) return String.valueOf(spell.getCharges());
		if ((spell = spell(services, params, "has_spell_")) != null) {
			Spellbook spellbook = spellbook(services, player);
			return yesNo(spellbook != null && spellbook.hasSpell(spell));
		}
		if ((spell = spell(services, params, "buff_active_")) instanceof BuffSpell buff) return yesNo(buff.isActiveAndNotExpired(player));
		if ((spell = spell(services, params, "buff_time_")) instanceof BuffSpell buff)
			return seconds(buff.isActiveAndNotExpired(player) ? buff.getDuration(player) : 0, decimals);

		return null;
	}

	private static String mana(SpellEngineServices services, Player player, String params) {
		ManaHandler mana = services.getManaHandler();
		// The mana system is turned off.
		if (mana == null) return "";

		return String.valueOf(switch (params) {
			case "mana" -> mana.getMana(player);
			case "mana_max" -> mana.getMaxMana(player);
			case "mana_regen" -> mana.getRegenAmount(player);
			default -> {
				int max = mana.getMaxMana(player);
				yield max <= 0 ? 0 : (int) (100L * mana.getMana(player) / max);
			}
		});
	}

	@Nullable
	private static String variable(SpellEngineServices services, @Nullable Player player, String name) {
		VariableManager manager = services.getVariableManager();
		if (manager == null) return "";

		int decimals = -1;
		int comma = name.lastIndexOf(',');
		if (comma >= 0) {
			decimals = decimals(name.substring(comma + 1));
			if (decimals < 0) return null;
			name = name.substring(0, comma);
		}

		Variable variable = manager.getVariable(name);
		if (variable == null) return null;
		if (player == null && !(variable instanceof GlobalVariable) && !(variable instanceof GlobalStringVariable)) return "";

		String playerName = player == null ? "" : player.getName();
		if (decimals < 0) return variable.getStringValue(playerName);

		double value = variable.getValue(playerName);
		return Double.isFinite(value) ? BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).toPlainString() : String.valueOf(value);
	}

	/**
	 * Placeholders can be asked from other threads: a missing spellbook is not made here, as
	 * {@link SpellEngineServices#getSpellbook(Player)} would.
	 */
	@Nullable
	private static Spellbook spellbook(SpellEngineServices services, Player player) {
		return services.getSpellbooks() == null ? null : services.getSpellbooks().get(player.getUniqueId());
	}

	@Nullable
	private static Spell selectedSpell(SpellEngineServices services, Player player) {
		Spellbook spellbook = spellbook(services, player);
		return spellbook == null ? null : spellbook.getActiveSpell(player.getInventory().getItemInMainHand());
	}

	@Nullable
	private static Spell spell(SpellEngineServices services, String params, String prefix) {
		return params.startsWith(prefix) ? services.getSpellRegistry().getByName(params.substring(prefix.length())) : null;
	}

	// Without the MiniMessage tags of the name: what shows the placeholder may not read them.
	private static String name(Spell spell) {
		return ComponentUtil.getPlainString(spell.getName());
	}

	private static String cooldown(Spell spell, Player player, int decimals) {
		return seconds(spell.onCooldown(player) ? spell.getCooldown(player) : 0, decimals);
	}

	/**
	 * Rounded up: a countdown only shows 0 once it is over.
	 */
	private static String seconds(float seconds, int decimals) {
		if (seconds <= 0) return "0";
		return BigDecimal.valueOf(seconds).setScale(decimals, RoundingMode.CEILING).toPlainString();
	}

	private static String yesNo(boolean value) {
		return value ? "yes" : "no";
	}

	/**
	 * @return the number of decimals, -1 when the text is not one
	 */
	private static int decimals(String text) {
		if (text.length() != 1) return -1;
		int decimals = Character.digit(text.charAt(0), 10);
		return decimals <= MAX_DECIMALS ? decimals : -1;
	}

}
