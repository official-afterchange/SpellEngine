package me.afterchange.spellengine.spells.targeted;

import java.util.*;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.EntityDeathEvent;

import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

/**
 * Changes the target's tempo for a while: below 1 it is slowed down, above 1 sped up. Its movement
 * ({@code speed-multiplier}), its jumps, which keep their height but play in slow or fast motion
 * ({@code jump-multiplier}: jump strength times it, gravity times its square), and its attack speed
 * ({@code attack-speed-multiplier}: how fast a player's attacks recharge, unchanged by default).
 * <p>
 * The camera is not changed: the client turns it from the mouse, so a server can only pull it back afterwards, which
 * shakes the view (tried: relative rotations sent back at the client's ping felt awful).
 * <p>
 * Attribute changes are transient modifiers: they are never saved with the entity.
 */
public class TempoSpell extends TargetedSpell implements TargetedEntitySpell {

	private final Map<UUID, Changed> changedEntities = new HashMap<>();

	private final NamespacedKey key;

	private final ConfigData<Integer> duration;
	private final ConfigData<Double> speedMultiplier;
	private final ConfigData<Double> jumpMultiplier;
	private final ConfigData<Double> attackSpeedMultiplier;
	private final ConfigData<Boolean> powerAffectsDuration;

	private int taskId = -1;

	public TempoSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		key = new NamespacedKey(SpellEngine.getInstance(), "tempo/" + internalName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"));

		duration = getConfigDataInt("duration", 100);
		speedMultiplier = getConfigDataDouble("speed-multiplier", 0.4);
		jumpMultiplier = getConfigDataDouble("jump-multiplier", 0.5);
		attackSpeedMultiplier = getConfigDataDouble("attack-speed-multiplier", 1);
		powerAffectsDuration = getConfigDataBoolean("power-affects-duration", true);
	}

	@Override
	public void initialize() {
		super.initialize();
		registerEvents(new TempoListener());
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		LivingEntity target = data.target();
		remove(target.getUniqueId());

		int ticks = duration.get(data);
		if (powerAffectsDuration.get(data)) ticks = Math.round(ticks * data.power());
		if (ticks <= 0) return noTarget(data);

		double speed = Math.max(0, speedMultiplier.get(data));
		double jump = Math.max(0, jumpMultiplier.get(data));
		double attackSpeed = Math.max(0, attackSpeedMultiplier.get(data));

		List<Attribute> changed = new ArrayList<>();
		modify(target, Attribute.MOVEMENT_SPEED, speed, changed);
		modify(target, Attribute.JUMP_STRENGTH, jump, changed);
		// A slow-motion jump keeps its height: speed x jump, gravity x jump². With 0 (no jumps), gravity is kept,
		// or the target would float.
		if (jump > 0) modify(target, Attribute.GRAVITY, jump * jump, changed);
		// Only players have it: their attacks recharge faster or slower. Mobs keep their attack rhythm.
		modify(target, Attribute.ATTACK_SPEED, attackSpeed, changed);

		changedEntities.put(target.getUniqueId(), new Changed(target, Bukkit.getCurrentTick() + ticks, changed));

		if (taskId == -1) taskId = MagicScheduler.runRepeating(this::tick, 1, 1);

		playSpellEffects(data);
		playSpellEffectsBuff(target, this::isChanged, data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private void modify(LivingEntity target, Attribute attribute, double multiplier, List<Attribute> changed) {
		if (multiplier == 1) return;

		AttributeInstance instance = target.getAttribute(attribute);
		if (instance == null) return;

		instance.removeModifier(key);
		instance.addTransientModifier(new AttributeModifier(key, multiplier - 1, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
		changed.add(attribute);
	}

	public boolean isChanged(Entity entity) {
		return changedEntities.containsKey(entity.getUniqueId());
	}

	public void removeTempo(LivingEntity entity) {
		remove(entity.getUniqueId());
	}

	private void remove(UUID id) {
		Changed info = changedEntities.remove(id);
		if (info != null) {
			for (Attribute attribute : info.changed) {
				AttributeInstance instance = info.entity.getAttribute(attribute);
				if (instance != null) instance.removeModifier(key);
			}
		}

		if (changedEntities.isEmpty() && taskId != -1) {
			MagicScheduler.cancel(taskId);
			taskId = -1;
		}
	}

	@Override
	protected void turnOff() {
		super.turnOff();
		for (UUID id : new ArrayList<>(changedEntities.keySet())) remove(id);
	}

	private void tick() {
		int now = Bukkit.getCurrentTick();
		for (UUID id : new ArrayList<>(changedEntities.keySet())) {
			Changed info = changedEntities.get(id);
			if (info == null) continue;

			if (now >= info.until || !info.entity.isValid()) remove(id);
		}
	}

	private record Changed(LivingEntity entity, int until, List<Attribute> changed) {
	}

	private class TempoListener implements Listener {

		@EventHandler
		private void onQuit(PlayerQuitEvent event) {
			removeTempo(event.getPlayer());
		}

		@EventHandler
		private void onDeath(EntityDeathEvent event) {
			removeTempo(event.getEntity());
		}

		@EventHandler
		private void onRemove(EntityRemoveFromWorldEvent event) {
			if (event.getEntity() instanceof LivingEntity entity) removeTempo(entity);
		}

	}

}
