package me.afterchange.spellengine.variables;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import me.afterchange.spellengine.variables.VariableMod.Operation;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.variables.VariableMod;

import static org.junit.jupiter.api.Assertions.*;

class VariableModTest {

	@ParameterizedTest
	@CsvSource({
		"=5, SET",
		"+5, ADD",
		"5, ADD",
		"*5, MULTIPLY",
		"/5, DIVIDE",
		"%5, MODULO",
		"^5, POWER",
		"?5, RANDOM"
	})
	void parsesOperationPrefix(String input, Operation expected) {
		assertEquals(expected, new VariableMod(input).getOperation());
	}

	@Test
	void appliesConstantOperations() {
		assertEquals(7, new VariableMod("+5").getValue(SpellData.NULL, 2));
		assertEquals(5, new VariableMod("=5").getValue(SpellData.NULL, 2));
		assertEquals(10, new VariableMod("*5").getValue(SpellData.NULL, 2));
		assertEquals(4, new VariableMod("/5").getValue(SpellData.NULL, 20));
		assertEquals(2, new VariableMod("%5").getValue(SpellData.NULL, 12));
		assertEquals(8, new VariableMod("^3").getValue(SpellData.NULL, 2));
	}

	@Test
	void negatesConstants() {
		VariableMod mod = new VariableMod("-3");
		assertTrue(mod.isConstantValue());
		assertEquals(-3, mod.getValue(SpellData.NULL));
		assertEquals(-1, mod.getValue(SpellData.NULL, 2));
	}

	@Test
	void randomStaysInRange() {
		VariableMod mod = new VariableMod("?10");
		for (int i = 0; i < 100; i++) {
			double value = mod.getValue(SpellData.NULL, 0);
			assertTrue(value >= 0 && value < 10, "value out of range: " + value);
		}
	}

	@Test
	void detectsVariableReferences() {
		assertFalse(new VariableMod("+mana").isConstantValue());
		assertFalse(new VariableMod("=target:points").isConstantValue());
	}

	@Test
	void keepsRawValue() {
		assertEquals("target:points", new VariableMod("=target:points").getValue());
	}

}
