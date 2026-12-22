package me.afterchange.spellengine.variables.meta;

import java.time.Instant;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class TimestampHoursVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Instant instant = Instant.now();
		long mins = instant.getEpochSecond();
		// Whole numbers: through a float, the epoch seconds lose up to a minute.
		return mins / 3600;
	}

}
