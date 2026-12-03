package me.afterchange.spellengine.variables.meta;

import java.time.Instant;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class TimestampDaysVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Instant instant = Instant.now();
		long mins = instant.getEpochSecond();
		return Math.floor(mins / 60F / 60F / 24F);
	}

}
