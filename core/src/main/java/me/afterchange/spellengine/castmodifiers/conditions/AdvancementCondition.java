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
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;

@Name("advancement")
public class AdvancementCondition extends Condition {

	private Set<Advancement> advancements;

	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;

		advancements = new HashSet<>();

		// minecraft advancements must start with minecraft:
		String[] split = var.split(",");
		for (String data : split) {
			NamespacedKey key = NamespacedKey.fromString(data, SpellEngine.getInstance());
			if (key == null) continue;

			Advancement advancement = Bukkit.getAdvancement(key);
			if (advancement == null) continue;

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
