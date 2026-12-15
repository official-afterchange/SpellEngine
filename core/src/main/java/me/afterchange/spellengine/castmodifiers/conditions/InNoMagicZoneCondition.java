package me.afterchange.spellengine.castmodifiers.conditions;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.castmodifiers.Condition;
import me.afterchange.spellengine.zones.NoMagicZoneManager;

@Name("innomagiczone")
public class InNoMagicZoneCondition extends Condition {

	private String zone;
	
	@Override
	public boolean initialize(@NotNull String var) {
		if (var.isEmpty()) return false;
		zone = var;
		return true;
	}

	@Override
	public boolean check(LivingEntity caster) {
		return checkZone(caster.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, LivingEntity target) {
		return checkZone(target.getLocation());
	}

	@Override
	public boolean check(LivingEntity caster, Location location) {
		return checkZone(location);
	}

	private boolean checkZone(Location location) {
		NoMagicZoneManager manager = SpellEngine.getNoMagicZoneManager();
		if (manager == null) return false;
		return manager.inZone(location, zone);
	}

}
