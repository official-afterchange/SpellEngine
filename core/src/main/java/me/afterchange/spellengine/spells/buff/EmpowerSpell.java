package me.afterchange.spellengine.spells.buff;

import java.util.*;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellFilter;
import me.afterchange.spellengine.util.config.MagicConfig;

public class EmpowerSpell extends BuffSpell {

	private final Map<UUID, Supplier<Float>> entities;

	private final ConfigData<Float> powerMultiplier;
	private final ConfigData<Float> maxPowerMultiplier;

	private final ConfigData<Boolean> constantMultiplier;
	private final ConfigData<Boolean> powerAffectsMultiplier;

	private SpellFilter filter;

	public EmpowerSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		powerMultiplier = getConfigDataFloat("power-multiplier", 1.5F);
		maxPowerMultiplier = getConfigDataFloat("max-power-multiplier", 1.5F);

		constantMultiplier = getConfigDataBoolean("constant-multiplier", true);
		powerAffectsMultiplier = getConfigDataBoolean("power-affects-multiplier", true);

		entities = new HashMap<>();
	}

	@Override
	public void initialize() {
		super.initialize();

		filter = getConfigSpellFilter();
	}

	@Override
	public boolean castBuff(SpellData data) {
		Supplier<Float> supplier;
		if (constantMultiplier.get(data)) {
			float multiplier = powerMultiplier.get(data);
			if (powerAffectsMultiplier.get(data)) multiplier *= data.power();
			multiplier = Math.min(multiplier, maxPowerMultiplier.get(data));

			float finalMultiplier = multiplier;
			supplier = () -> finalMultiplier;
		} else {
			supplier = () -> {
				float multiplier = powerMultiplier.get(data);
				if (powerAffectsMultiplier.get(data)) multiplier *= data.power();

				return Math.min(multiplier, maxPowerMultiplier.get(data));
			};
		}

		entities.put(data.target().getUniqueId(), supplier);
		return true;
	}

	@Override
	public boolean recastBuff(SpellData data) {
		stopEffects(data.target());
		return castBuff(data);
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return entities.containsKey(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		entities.remove(entity.getUniqueId());
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return entities.keySet();
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onSpellCast(SpellCastEvent event) {
		// Only a cast that goes ahead: one on cooldown, without reagents or cancelled must not use the buff.
		if (event.getSpellCastState() != SpellCastState.NORMAL) return;

		LivingEntity caster = event.getCaster();
		if (caster == null || !isActive(caster) || !filter.check(event.getSpell())) return;

		event.increasePower(entities.get(caster.getUniqueId()).get());
		addUseAndChargeCost(caster);
	}

	public Map<UUID, Supplier<Float>> getEntities() {
		return entities;
	}

	public SpellFilter getFilter() {
		return filter;
	}

	public void setFilter(SpellFilter filter) {
		this.filter = filter;
	}

}
