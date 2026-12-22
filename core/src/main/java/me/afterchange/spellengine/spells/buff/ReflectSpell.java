package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellPreImpactEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.events.SpellTargetLocationEvent;
import me.afterchange.spellengine.spells.targeted.HomingMissileSpell;
import me.afterchange.spellengine.spells.targeted.HomingProjectileSpell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.MagicConfig;

/**
 * Sends spells aimed at the buffed entity back to their caster, whatever their kind:
 * <ul>
 *     <li>spells targeting the entity: the caster and the target are swapped;</li>
 *     <li>projectiles and beams: redirected on impact;</li>
 *     <li>spells targeting a location close to the entity: the location is moved next to the caster;</li>
 *     <li>spell damage reaching the entity any other way (explosions, lightning...): dealt to the caster instead.</li>
 * </ul>
 */
public class ReflectSpell extends BuffSpell {

	// The event a reflect already handled: two reflectors must not send the same spell back and forth within it.
	private static Event handled;

	private final Map<UUID, ReflectData> reflectors = new HashMap<>();
	private final Set<String> shieldBreakerNames = new HashSet<>();
	private final Set<String> delayedReflectionSpells = new HashSet<>();

	private SpellFilter reflectableSpells;

	private final ConfigData<Float> reflectedSpellPowerMultiplier;

	private final ConfigData<Double> locationRadius;

	private final ConfigData<Boolean> reflectDamage;
	private final ConfigData<Boolean> reflectBeneficial;
	private final ConfigData<Boolean> spellPowerAffectsReflectedPower;
	private final ConfigData<Boolean> constantReflectedSpellPowerMultiplier;
	private final ConfigData<Boolean> delayedReflectionSpellsUsePayloadShieldBreaker;

	private final String spellOnReflectName;
	private Subspell spellOnReflect;

	public ReflectSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		shieldBreakerNames.addAll(getConfigStringList("shield-breakers", new ArrayList<>()));
		delayedReflectionSpells.addAll(getConfigStringList("delayed-reflection-spells", new ArrayList<>()));

		reflectedSpellPowerMultiplier = getConfigDataFloat("reflected-spell-power-multiplier", 1F);

		locationRadius = getConfigDataDouble("location-radius", 2);

		reflectDamage = getConfigDataBoolean("reflect-damage", true);
		reflectBeneficial = getConfigDataBoolean("reflect-beneficial", false);
		spellPowerAffectsReflectedPower = getConfigDataBoolean(renamedOption("power-affects-reflected-power", "spell-power-affects-reflected-power"), false);
		constantReflectedSpellPowerMultiplier = getConfigDataBoolean("constant-reflected-spell-power-multiplier", true);
		delayedReflectionSpellsUsePayloadShieldBreaker = getConfigDataBoolean("delayed-reflection-spells-use-payload-shield-breaker", true);

		spellOnReflectName = getConfigString("spell-on-reflect", "");
	}

	@Override
	public void initialize() {
		super.initialize();

		// Read once every spell is loaded: the filter resolves spell names and tags.
		reflectableSpells = SpellFilter.fromConfig(config.getMainConfig(), internalKey + "reflectable-spells");

		spellOnReflect = initSubspell(spellOnReflectName,
			"ReflectSpell '" + internalName + "' has an invalid spell-on-reflect: '" + spellOnReflectName + "' defined!",
			true);
	}

	@Override
	public boolean castBuff(SpellData data) {
		boolean constant = constantReflectedSpellPowerMultiplier.get(data);

		reflectors.put(data.target().getUniqueId(), new ReflectData(
			data,
			constant ? reflectPower(data) : 0,
			constant,
			delayedReflectionSpellsUsePayloadShieldBreaker.get(data),
			reflectDamage.get(data),
			reflectBeneficial.get(data),
			locationRadius.get(data)
		));

		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return reflectors.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		reflectors.remove(entity.getUniqueId());
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return reflectors.keySet();
	}

	// Spells targeting the reflector.
	@EventHandler(ignoreCancelled = true)
	public void onSpellTarget(SpellTargetEvent event) {
		if (event == handled) return;

		LivingEntity reflector = event.getTarget();
		ReflectData data = reflectData(reflector, event.getCaster(), event.getSpell());
		if (data == null) return;

		if (shieldBreakerNames.contains(event.getSpell().getInternalName())) {
			turnOff(reflector);
			return;
		}

		// Projectiles go to the reflector, then are sent back on impact.
		if (isDelayed(event.getSpell())) return;

		LivingEntity caster = event.getCaster();
		event.setSpellData(event.getSpellData().invert());
		event.setPower(event.getPower() * power(data, caster));

		reflected(event, reflector, caster, event.getPower());
	}

	// Projectiles and beams hitting the reflector.
	@EventHandler(ignoreCancelled = true)
	public void onSpellPreImpact(SpellPreImpactEvent event) {
		if (event == handled) return;

		LivingEntity reflector = event.getTarget();
		ReflectData data = reflectData(reflector, event.getCaster(), event.getSpell() != null ? event.getSpell() : event.getDeliverySpell());
		if (data == null) return;

		if (data.delayedShieldBreaker && isShieldBreaker(event.getSpell(), event.getDeliverySpell())) {
			turnOff(reflector);
			return;
		}

		LivingEntity caster = event.getCaster();
		event.setRedirected(true);
		event.setPower(event.getPower() * power(data, caster));

		reflected(event, reflector, caster, event.getPower());
	}

	// Spells aimed at a location near the reflector (lightning, explosions, area spells cast at a location...).
	@EventHandler(ignoreCancelled = true)
	public void onSpellTargetLocation(SpellTargetLocationEvent event) {
		if (event == handled || reflectors.isEmpty()) return;

		LivingEntity caster = event.getCaster();
		Location location = event.getTargetLocation();
		if (caster == null || location == null) return;

		LivingEntity reflector = null;
		ReflectData data = null;
		double closest = Double.MAX_VALUE;

		for (ReflectData candidate : reflectors.values()) {
			LivingEntity entity = candidate.spellData.target();
			if (candidate.locationRadius <= 0 || !entity.isValid() || entity.equals(caster)) continue;
			if (!entity.getWorld().equals(location.getWorld())) continue;

			double radiusSq = candidate.locationRadius * candidate.locationRadius;
			double distanceSq = entity.getLocation().distanceSquared(location);
			if (distanceSq > radiusSq || distanceSq >= closest) continue;

			// A spell the caster aims at their own feet (an aura, a nova) is not aimed at the reflector.
			if (caster.getWorld().equals(location.getWorld()) && caster.getLocation().distanceSquared(location) <= radiusSq) return;

			reflector = entity;
			data = candidate;
			closest = distanceSq;
		}

		if (data == null || reflectData(reflector, caster, event.getSpell()) == null) return;

		if (shieldBreakerNames.contains(event.getSpell().getInternalName())) {
			turnOff(reflector);
			return;
		}

		// Keep the offset from the reflector, so the spell lands around the caster as it would have around the reflector.
		Location moved = caster.getLocation().add(location.toVector().subtract(reflector.getLocation().toVector()));
		moved.setYaw(location.getYaw());
		moved.setPitch(location.getPitch());

		event.setTargetLocation(moved);
		event.setPower(event.getPower() * power(data, caster));

		reflected(event, reflector, caster, event.getPower());
	}

	// Spell damage that reached the reflector without targeting it (explosion, lightning, falling block...).
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onSpellApplyDamage(SpellApplyDamageEvent event) {
		if (event == handled) return;

		LivingEntity reflector = event.getTarget();
		ReflectData data = reflectData(reflector, event.getCaster(), event.getSpell());
		if (data == null || !data.reflectDamage) return;

		if (event.getSpell() != null && shieldBreakerNames.contains(event.getSpell().getInternalName())) {
			turnOff(reflector);
			return;
		}

		LivingEntity caster = event.getCaster();
		double damage = event.getFinalDamage() * power(data, caster);

		event.applyDamageModifier(0);
		event.setFlatModifier(0);

		if (damage > 0) caster.damage(damage, reflector);

		reflected(event, reflector, caster, 1);
	}

	/**
	 * @return the reflect of the target, if it should reflect this spell from this caster
	 */
	@Nullable
	private ReflectData reflectData(@Nullable LivingEntity target, @Nullable LivingEntity caster, @Nullable Spell spell) {
		if (target == null || caster == null || target.equals(caster) || !target.isValid()) return null;

		ReflectData data = reflectors.get(target.getUniqueId());
		if (data == null) return null;

		if (spell != null) {
			if (spell == this) return null;
			if (spell.isBeneficial() && !data.reflectBeneficial) return null;
			if (!reflectableSpells.check(spell)) return null;
		}

		return data;
	}

	private boolean isDelayed(Spell spell) {
		return delayedReflectionSpells.contains(spell.getInternalName())
			|| spell instanceof HomingMissileSpell
			|| spell instanceof HomingProjectileSpell;
	}

	private boolean isShieldBreaker(@Nullable Spell payload, @Nullable Spell delivery) {
		return payload != null && shieldBreakerNames.contains(payload.getInternalName())
			|| delivery != null && shieldBreakerNames.contains(delivery.getInternalName());
	}

	private float power(ReflectData data, LivingEntity caster) {
		return data.constantReflectPower ? data.reflectPower : reflectPower(data.spellData.target(caster));
	}

	private float reflectPower(SpellData data) {
		float power = reflectedSpellPowerMultiplier.get(data);
		if (spellPowerAffectsReflectedPower.get(data)) power *= data.power();
		return power;
	}

	private void reflected(Event event, LivingEntity reflector, LivingEntity caster, float power) {
		handled = event;

		if (spellOnReflect != null) spellOnReflect.subcast(new SpellData(reflector, caster, power, null));

		// Last: the buff may end here.
		addUseAndChargeCost(reflector);
	}

	private record ReflectData(SpellData spellData, float reflectPower, boolean constantReflectPower,
							   boolean delayedShieldBreaker, boolean reflectDamage, boolean reflectBeneficial,
							   double locationRadius) {
	}

}
