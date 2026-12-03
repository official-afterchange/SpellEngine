package me.afterchange.spellengine.spells.buff;

import java.util.*;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.MagicConfig;
import me.afterchange.spellengine.util.SpellFilter;
import me.afterchange.spellengine.events.SpellTargetEvent;

public class ImpactRecordSpell extends BuffSpell {
	
	private final Set<UUID> entities;

	private String variableName;

	private SpellFilter recordFilter;

	private boolean recordCancelled;
	
	public ImpactRecordSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		variableName = getConfigString("variable-name", null);
		recordCancelled = getConfigBoolean("record-cancelled", false);

		entities = new HashSet<>();
	}

	@Override
	public void initialize() {
		super.initialize();

		recordFilter = getConfigSpellFilter("filter");
	}

	@Override
	public void initializeVariables() {
		super.initializeVariables();
		
		if (variableName == null || SpellEngine.getVariableManager().getVariable(variableName) == null) {
			SpellEngine.error("ImpactRecordSpell '" + internalName + "' has an invalid variable-name defined!");
			variableName = null;
		}
	}

	@Override
	public boolean castBuff(SpellData data) {
		entities.add(data.target().getUniqueId());
		return true;
	}

	@Override
	public boolean isActive(LivingEntity entity) {
		return entities.contains(entity.getUniqueId());
	}

	@Override
	public void turnOffBuff(LivingEntity entity) {
		entities.remove(entity.getUniqueId());
	}

	@Override
	protected @NotNull Collection<UUID> getActiveEntities() {
		return entities;
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onSpellTarget(SpellTargetEvent event) {
		if (event.isCancelled() && !recordCancelled) return;
		
		LivingEntity target = event.getTarget();
		if (!(target instanceof Player playerTarget)) return;
		if (!isActive(playerTarget)) return;
		
		Spell spell = event.getSpell();
		if (!recordFilter.check(spell)) return;
		
		addUseAndChargeCost(playerTarget);
		SpellEngine.getVariableManager().set(variableName, playerTarget, spell.getInternalName());
	}

	public Set<UUID> getEntities() {
		return entities;
	}

	public SpellFilter getFilter() {
		return recordFilter;
	}

	public void setFilter(SpellFilter recordFilter) {
		this.recordFilter = recordFilter;
	}

	public boolean isRecordCancelled() {
		return recordCancelled;
	}

	public void setRecordCancelled(boolean recordCancelled) {
		this.recordCancelled = recordCancelled;
	}

}
