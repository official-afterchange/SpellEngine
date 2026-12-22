package me.afterchange.spellengine.castmodifiers.conditions;

import java.util.Set;
import java.util.HashSet;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.advancement.Advancement;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.runtime.MagicLog;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("advancement")
public class AdvancementCondition extends Condition {

	private Set<Advancement> advancements;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;

		advancements = new HashSet<>();

		// Without a namespace, an advancement is a minecraft one ("story/mine_stone").
		String[] split = var.split(",");
		for (String data : split) {
			NamespacedKey key = NamespacedKey.fromString(data.trim().toLowerCase());
			Advancement advancement = key == null ? null : Bukkit.getAdvancement(key);

			// Skipped, an unknown advancement would leave the condition always true.
			if (advancement == null) {
				MagicLog.error("Invalid advancement '" + data + "' in an advancement condition.");
				return false;
			}

			advancements.add(advancement);
		}

		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return hasAdvancement(caster);
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return hasAdvancement(target);
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return false;
	}

	private boolean hasAdvancement(LivingEntity target) {
		if (!(target instanceof Player player)) return false;
		for (Advancement advancement : advancements) {
			if (!player.getAdvancementProgress(advancement).isDone()) return false;
		}
		return true;
	}

}
