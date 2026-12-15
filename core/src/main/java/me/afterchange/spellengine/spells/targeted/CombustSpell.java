package me.afterchange.spellengine.spells.targeted;

import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.TargetedSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.TargetInfo;

public class CombustSpell extends TargetedSpell implements TargetedEntitySpell {

	private final Map<UUID, CombustData> combusting;

	private final ConfigData<Integer> fireTicks;
	private final ConfigData<Double> fireTickDamage;

	private final ConfigData<Boolean> checkPlugins;
	private final ConfigData<Boolean> preventImmunity;
	private final ConfigData<Boolean> powerAffectsFireTicks;
	private final ConfigData<Boolean> constantFireTickDamage;
	private final ConfigData<Boolean> powerAffectsFireTickDamage;

	public CombustSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		fireTicks = getConfigDataInt("fire-ticks", 100);
		fireTickDamage = getConfigDataDouble("fire-tick-damage", 1);

		checkPlugins = getConfigDataBoolean("check-plugins", true);
		preventImmunity = getConfigDataBoolean("prevent-immunity", true);
		powerAffectsFireTicks = getConfigDataBoolean("power-affects-fire-ticks", true);
		constantFireTickDamage = getConfigDataBoolean("constant-fire-tick-damage", true);
		powerAffectsFireTickDamage = getConfigDataBoolean("power-affects-fire-tick-damage", true);

		combusting = new HashMap<>();
	}

	@Override
	public CastResult cast(SpellData data) {
		TargetInfo<LivingEntity> info = getTargetedEntity(data);
		if (info.noTarget()) return noTarget(info);

		return castAtEntity(info.spellData());
	}

	@Override
	public CastResult castAtEntity(SpellData data) {
		if (data.hasCaster() && checkPlugins.get(data) && checkFakeDamageEvent(data.caster(), data.target()))
			return noTarget(data);

		int duration = fireTicks.get(data);
		if (powerAffectsFireTicks.get(data)) duration = Math.round(duration * data.power());
		data.target().setFireTicks(duration);

		boolean constantFireTickDamage = this.constantFireTickDamage.get(data);
		double fireTickDamage = 0;
		if (constantFireTickDamage) {
			fireTickDamage = this.fireTickDamage.get(data);
			if (powerAffectsFireTickDamage.get(data)) fireTickDamage *= data.power();
		}

		combusting.put(data.target().getUniqueId(), new CombustData(data, fireTickDamage, constantFireTickDamage, preventImmunity.get(data)));

		playSpellEffects(data);

		MagicScheduler.runLater(() -> combusting.remove(data.target().getUniqueId()), duration + 2);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@EventHandler(ignoreCancelled = true)
	public void onEntityDamage(EntityDamageEvent event) {
		if (event.getCause() != DamageCause.FIRE_TICK) return;

		Entity entity = event.getEntity();
		if (!(entity instanceof LivingEntity target)) return;

		CombustData data = combusting.get(target.getUniqueId());
		if (data == null) return;

		double fireTickDamage = data.fireTickDamage;
		if (!data.constantFireTickDamage) {
			fireTickDamage = this.fireTickDamage.get(data.spellData);
			if (powerAffectsFireTickDamage.get(data.spellData)) fireTickDamage *= data.spellData.power();
		}

		SpellApplyDamageEvent spellEvent = new SpellApplyDamageEvent(this, data.spellData.caster(), target, fireTickDamage, "");
		spellEvent.callEvent();
		event.setDamage(spellEvent.getFinalDamage());

		if (data.preventImmunity) MagicScheduler.runLater(() -> target.setNoDamageTicks(0), 0);
	}

	private record CombustData(SpellData spellData, double fireTickDamage, boolean constantFireTickDamage, boolean preventImmunity) {
	}

}
