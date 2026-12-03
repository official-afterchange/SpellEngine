package me.afterchange.spellengine.variables.meta;

import java.time.Instant;

import me.afterchange.spellengine.variables.variabletypes.MetaVariable;

public class TimestampSecondsVariable extends MetaVariable {

	@Override
	public double getValue(String player) {
		Instant instant = Instant.now();
		return instant.getEpochSecond();
	}

}
