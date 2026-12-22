package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.Set;
import java.util.HashSet;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.EntityEquipment;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.runtime.MagicLog;

@Name("durability")
public class DurabilityCondition extends Condition {

	// Longest names first: "helmet" before "helm".
	private static final String[] SLOT_NAMES = {"helmet", "helm", "chestplate", "leggings", "boots", "offhand", "mainhand", "hand"};
	private static final int[] SLOT_INDEXES = {0, 0, 1, 2, 3, 4, 5, 5};

	private Set<DurabilityChecker> durabilitySet;

	@Override
	public boolean initialize(@NotNull String var) {
		durabilitySet = new HashSet<>();

		for (String arg : var.split(",")) {
			arg = arg.trim().toLowerCase();

			DurabilityChecker durability = new DurabilityChecker();
			String value = null;
			for (int i = 0; i < SLOT_NAMES.length; i++) {
				if (!arg.startsWith(SLOT_NAMES[i])) continue;

				durability.slot = SLOT_INDEXES[i];
				value = arg.substring(SLOT_NAMES[i].length());
				break;
			}

			// Each entry is a slot, an operator and a durability ("helmet>10"): anything else is an error, which the
			// condition would otherwise skip, and pass without it.
			if (value == null || !durability.determineOperatorAndValue(value)) {
				MagicLog.error("Invalid durability condition entry '" + arg + "': expected a slot (helmet, chestplate, leggings, boots, offhand, mainhand), then =, < or >, then a number.");
				return false;
			}

			durabilitySet.add(durability);
		}

		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkDurability(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkDurability(target);
	}
	
	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean checkDurability(LivingEntity target) {
		EntityEquipment equipment = target.getEquipment();
		if (equipment == null) return false;
		for (DurabilityChecker d : durabilitySet) {
			ItemStack item = switch (d.slot) {
				case 0 -> equipment.getHelmet();
				case 1 -> equipment.getChestplate();
				case 2 -> equipment.getLeggings();
				case 3 -> equipment.getBoots();
				case 4 -> equipment.getItemInOffHand();
				case 5 -> equipment.getItemInMainHand();
				default -> null;
			};

			if (item == null) return false;
			ItemMeta meta = item.getItemMeta();
			if (meta == null) return false;
			if (!(meta instanceof Damageable)) return false;

			int max = item.getType().getMaxDurability();
			if (max > 0) {
				if (d.equals && max - ((Damageable) meta).getDamage() != d.durability) return false;
				else if (d.moreThan && max - ((Damageable) meta).getDamage() <= d.durability) return false;
				else if (d.lessThan && max - ((Damageable) meta).getDamage() >= d.durability) return false;
			}
		}

		return true;
	}

	private static class DurabilityChecker {

		private int slot;
		private int durability;

		private boolean equals;
		private boolean moreThan;
		private boolean lessThan;

		private DurabilityChecker() {

		}

		private boolean determineOperatorAndValue(String str) {
			if (str.length() < 2) return false;

			switch (str.charAt(0)) {
				case '=', ':' -> equals = true;
				case '<' -> lessThan = true;
				case '>' -> moreThan = true;
				default -> {
					return false;
				}
			}

			try {
				durability = Integer.parseInt(str.substring(1));
				return true;
			} catch (NumberFormatException e) {
				MagicLog.debugNumberFormat(e);
				return false;
			}
		}

	}

}
