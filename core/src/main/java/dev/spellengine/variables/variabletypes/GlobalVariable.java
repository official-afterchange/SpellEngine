package dev.spellengine.variables.variabletypes;

import dev.spellengine.util.Name;
import dev.spellengine.variables.Variable;

@Name("global")
public class GlobalVariable extends Variable {

	private double value = 0;
	
	@Override
	protected void init() {
		value = defaultValue;
	}

	@Override
	public void set(String player, double amount) {
		if (amount > maxValue) amount = maxValue;
		else if (amount < minValue) amount = minValue;
		value = amount;
	}

	@Override
	public double getValue(String player) {
		return value;
	}

	@Override
	public void reset(String player) {
		value = defaultValue;
	}

}
