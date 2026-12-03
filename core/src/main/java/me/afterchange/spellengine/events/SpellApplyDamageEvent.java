package me.afterchange.spellengine.events;

import org.bukkit.damage.DamageType;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.Spell;

public class SpellApplyDamageEvent extends SpellEvent {

	private final LivingEntity target;
	private final double damage;
	private final String spellDamageType;
	private final DamageType damageType;
	private final long timestamp;
	private float modifier;
	private double flatModifier;

	public SpellApplyDamageEvent(Spell spell, LivingEntity caster, LivingEntity target, double damage, String spellDamageType) {
		this(spell, caster, target, damage, DamageType.GENERIC, spellDamageType);
	}

	public SpellApplyDamageEvent(Spell spell, LivingEntity caster, LivingEntity target, double damage, DamageType damageType, String spellDamageType) {
		super(spell, caster);

		this.target = target;
		this.spellDamageType = spellDamageType;
		this.damage = damage;
		this.damageType = damageType;

		timestamp = System.currentTimeMillis();

		modifier = 1.0F;
		flatModifier = 0.0D;
	}

	public void applyDamageModifier(float modifier) {
		this.modifier *= modifier;
	}

	public void applyFlatDamageModifier(double flatModifier) {
		this.flatModifier += flatModifier;
	}

	public void setFlatModifier(double flatModifier) {
		this.flatModifier = flatModifier;
	}

	public LivingEntity getTarget() {
		return target;
	}

	public double getDamage() {
		return damage;
	}

	public DamageType getDamageType() {
		return damageType;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public float getDamageModifier() {
		return modifier;
	}

	public double getFlatDamageModifier() {
		return flatModifier;
	}

	public double getFinalDamage() {
		return (damage * modifier) + flatModifier;
	}

	public String getSpellDamageType() {
		return spellDamageType;
	}

}
