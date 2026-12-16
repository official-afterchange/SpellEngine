package me.afterchange.spellengine.spells.passive;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.util.BoundingBox;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.Name;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.util.config.OverridePriority;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.spells.passive.util.BodyHit;
import me.afterchange.spellengine.events.ParticleProjectileHitEvent;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;
import me.afterchange.spellengine.util.trackers.ParticleProjectileTracker;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Activates when an entity is hit, with the body part that was hit and the side the hit came from.
 * Sources: melee attacks, projectiles (arrows, tridents, snowballs...) and spells that target the entity
 * (with the impact point of particle projectiles). One hit triggers once, even when a spell also deals damage.
 */
@Name("bodyhit")
public class BodyHitListener extends PassiveListener {

	private Mode mode;

	private EnumSet<BodyHit.Part> parts;
	private EnumSet<BodyHit.Direction> directions;
	private EnumSet<Source> sources;

	private boolean relativeToHead;

	private SpellFilter spellFilter;

	/** Hits already handled this tick, by "hit entity|attacker". */
	private final Map<String, Integer> handled = new HashMap<>();

	/** Particle projectiles that just hit an entity, by the entity's UUID. */
	private final Map<UUID, ProjectileHit> projectileHits = new HashMap<>();

	@Override
	public void initialize(@NotNull String var) {
		// Never called: supportsStringFormat() is false.
	}

	@Override
	public boolean supportsStringFormat() {
		return false;
	}

	@Override
	public boolean initialize(@NotNull ConfigurationSection config) {
		String modeString = config.getString("mode");
		if (modeString == null) {
			error("No 'mode' defined");
			return false;
		}

		mode = switch (modeString.toLowerCase(Locale.ROOT)) {
			case "give" -> Mode.GIVE;
			case "take" -> Mode.TAKE;
			default -> null;
		};
		if (mode == null) {
			error("Invalid 'mode' value '" + modeString + "'");
			return false;
		}

		parts = EnumSet.noneOf(BodyHit.Part.class);
		for (String part : config.getStringList("parts")) {
			switch (part.toLowerCase(Locale.ROOT).replace('_', '-')) {
				case "head" -> parts.add(BodyHit.Part.HEAD);
				case "torso" -> parts.add(BodyHit.Part.TORSO);
				case "left-arm" -> parts.add(BodyHit.Part.LEFT_ARM);
				case "right-arm" -> parts.add(BodyHit.Part.RIGHT_ARM);
				case "left-leg" -> parts.add(BodyHit.Part.LEFT_LEG);
				case "right-leg" -> parts.add(BodyHit.Part.RIGHT_LEG);
				case "arms", "arm" -> parts.addAll(EnumSet.of(BodyHit.Part.LEFT_ARM, BodyHit.Part.RIGHT_ARM));
				case "legs", "leg" -> parts.addAll(EnumSet.of(BodyHit.Part.LEFT_LEG, BodyHit.Part.RIGHT_LEG));
				default -> {
					error("Invalid part '" + part + "' in 'parts'");
					return false;
				}
			}
		}
		if (parts.isEmpty()) parts = EnumSet.allOf(BodyHit.Part.class);

		directions = EnumSet.noneOf(BodyHit.Direction.class);
		for (String direction : config.getStringList("directions")) {
			try {
				directions.add(BodyHit.Direction.valueOf(direction.toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException e) {
				error("Invalid direction '" + direction + "' in 'directions'");
				return false;
			}
		}
		if (directions.isEmpty()) directions = EnumSet.allOf(BodyHit.Direction.class);

		sources = EnumSet.noneOf(Source.class);
		for (String source : config.getStringList("sources")) {
			try {
				sources.add(Source.valueOf(source.toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException e) {
				error("Invalid source '" + source + "' in 'sources'");
				return false;
			}
		}
		if (sources.isEmpty()) sources = EnumSet.allOf(Source.class);

		String relativeTo = config.getString("relative-to", "body").toLowerCase(Locale.ROOT);
		switch (relativeTo) {
			case "body" -> relativeToHead = false;
			case "head" -> relativeToHead = true;
			default -> {
				error("Invalid 'relative-to' value '" + relativeTo + "'");
				return false;
			}
		}

		if (config.contains("spell-filter")) spellFilter = SpellFilter.fromConfig(config, "spell-filter");

		return true;
	}

	private void error(String message) {
		MagicLog.error(message + " in bodyhit trigger on passive spell '" + passiveSpell.getInternalName() + "'.");
	}

	@OverridePriority
	@EventHandler
	public void onDamage(EntityDamageByEntityEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;
		if (!(event.getEntity() instanceof LivingEntity hit)) return;

		Entity direct = event.getDamager();
		Entity causing = Objects.requireNonNullElse(event.getDamageSource().getCausingEntity(), direct);
		if (!(causing instanceof LivingEntity attacker) || attacker.equals(hit)) return;

		if (!markHandled(hit, attacker)) return;

		Vector center = hit.getBoundingBox().getCenter();
		boolean activated;

		if (direct instanceof Projectile projectile) {
			Vector location = projectile.getLocation().toVector();
			activated = triggerProjectile(Source.PROJECTILE, hit, attacker, location, projectile.getVelocity(), center);
		} else if (direct.equals(attacker)) {
			Location eyes = attacker.getEyeLocation();
			Vector origin = eyes.toVector();
			activated = trigger(Source.MELEE, hit, attacker, origin, eyes.getDirection(), origin.clone().subtract(center));
		} else return;

		if (cancelDefaultAction(activated)) event.setCancelled(true);
	}

	@OverridePriority
	@EventHandler
	public void onSpellTarget(SpellTargetEvent event) {
		if (!isCancelStateOk(event.isCancelled())) return;

		Spell spell = event.getSpell();
		if (spell instanceof PassiveSpell) return;

		LivingEntity hit = event.getTarget();
		LivingEntity attacker = event.getCaster();
		if (hit == null || attacker == null || attacker.equals(hit)) return;

		if (spellFilter != null && !spellFilter.check(spell)) return;

		if (!markHandled(hit, attacker)) return;

		Vector center = hit.getBoundingBox().getCenter();
		ProjectileHit projectileHit = projectileHits.remove(hit.getUniqueId());

		boolean activated;
		if (projectileHit != null && projectileHit.tick == Bukkit.getCurrentTick())
			activated = triggerProjectile(Source.SPELL, hit, attacker, projectileHit.location, projectileHit.velocity, center);
		else {
			Vector origin = attacker.getEyeLocation().toVector();
			activated = trigger(Source.SPELL, hit, attacker, origin, center.clone().subtract(origin), origin.clone().subtract(center));
		}

		if (cancelDefaultAction(activated)) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onParticleProjectileHit(ParticleProjectileHitEvent event) {
		LivingEntity hit = event.getTarget();
		ParticleProjectileTracker tracker = event.getTracker();
		if (hit == null || tracker == null) return;

		Location location = tracker.getCurrentLocation();
		Vector velocity = tracker.getCurrentVelocity();
		if (location == null || velocity == null) return;

		if (projectileHits.size() > 256) projectileHits.values().removeIf(h -> h.tick != Bukkit.getCurrentTick());
		projectileHits.put(hit.getUniqueId(), new ProjectileHit(Bukkit.getCurrentTick(), location.toVector(), velocity.clone()));
	}

	/**
	 * Damage dealt by a spell is the spell's hit, not a melee attack: it never triggers as one.
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellDamage(SpellApplyDamageEvent event) {
		LivingEntity caster = event.getCaster();
		LivingEntity target = event.getTarget();
		if (caster == null || target == null) return;

		markHandled(target, caster);
	}

	/**
	 * Projectile geometry: the hit goes along {@code velocity} and reaches {@code location}.
	 */
	private boolean triggerProjectile(Source source, LivingEntity hit, LivingEntity attacker, Vector location, Vector velocity, Vector center) {
		if (velocity.lengthSquared() < 1.0E-6)
			return trigger(source, hit, attacker, location, center.clone().subtract(location), location.clone().subtract(center));

		Vector origin = location.clone().subtract(velocity.clone().multiply(2));
		return trigger(source, hit, attacker, origin, velocity, velocity.clone().multiply(-1));
	}

	private boolean trigger(Source source, LivingEntity hit, LivingEntity attacker, Vector origin, @Nullable Vector direction, Vector from) {
		if (!sources.contains(source)) return false;

		LivingEntity owner = mode == Mode.TAKE ? hit : attacker;
		if (!canTrigger(owner)) return false;

		BoundingBox box = hit.getBoundingBox();
		float yaw = relativeToHead ? hit.getLocation().getYaw() : hit.getBodyYaw();

		Vector point = BodyHit.impactPoint(box, origin, direction);
		BodyHit.Part part = BodyHit.part(box, point, yaw);
		BodyHit.Direction side = BodyHit.direction(from, yaw);
		if (!parts.contains(part) || !directions.contains(side)) return false;

		Location impact = point.toLocation(hit.getWorld());
		String[] args = {part.key(), side.key(), source.key()};

		SpellData data = switch (mode) {
			case TAKE -> new SpellData(hit, attacker, impact, 1f, args);
			case GIVE -> new SpellData(attacker, hit, impact, 1f, args);
		};

		return passiveSpell.activate(data);
	}

	/**
	 * @return false if this hit (same entities, same tick) was already handled
	 */
	private boolean markHandled(LivingEntity hit, LivingEntity attacker) {
		int tick = Bukkit.getCurrentTick();
		if (handled.size() > 256) handled.values().removeIf(t -> t != tick);

		Integer previous = handled.put(hit.getUniqueId() + "|" + attacker.getUniqueId(), tick);
		return previous == null || previous != tick;
	}

	private record ProjectileHit(int tick, Vector location, Vector velocity) {
	}

	private enum Mode {
		GIVE,
		TAKE
	}

	private enum Source {

		MELEE, PROJECTILE, SPELL;

		String key() {
			return name().toLowerCase(Locale.ROOT);
		}

	}

}
