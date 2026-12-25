package me.afterchange.spellengine.variables.variabletypes;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.bukkit.entity.LivingEntity;

import me.afterchange.spellengine.variables.Variable;

public abstract class MetaVariable extends Variable {

	public MetaVariable() {
		permanent = false;
		expBar = false;
		bossBarTitle = null;
		objective = null;
		minValue = Double.MIN_VALUE;
	}
	
	@Override
	protected void init() {
		permanent = false;
	}

	/**
	 * The value for an entity that is not a player, or {@code null} if this variable only exists for players.
	 */
	@Nullable
	public Double getEntityValue(@NotNull LivingEntity entity) {
		return null;
	}

	@Override
	public void set(String player, double amount) {
		// No op
	}
	
	@Override
	public void reset(String player) {
		// No op
	}

}
