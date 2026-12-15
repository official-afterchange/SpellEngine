package me.afterchange.spellengine.util.text;

import org.junit.jupiter.api.Test;
import me.afterchange.spellengine.util.text.TxtUtil;

import static org.junit.jupiter.api.Assertions.*;

class TxtUtilTest {

	@Test
	void roundsHalfUp() {
		assertEquals("2.35", TxtUtil.getStringNumber(2.345, 2));
		assertEquals("3", TxtUtil.getStringNumber(2.5, 0));
		assertEquals("10.00", TxtUtil.getStringNumber(10, 2));
	}

	@Test
	void negativePlacesKeepsFullValue() {
		assertEquals("2.345", TxtUtil.getStringNumber(2.345, -1));
	}

	@Test
	void nonFiniteNumbersAreNotRounded() {
		assertEquals("NaN", TxtUtil.getStringNumber(Double.NaN, 2));
		assertEquals("Infinity", TxtUtil.getStringNumber(Double.POSITIVE_INFINITY, 2));
	}

	@Test
	void textNumbersAreParsed() {
		assertEquals("1.5", TxtUtil.getStringNumber("1.49", 1));
	}

	@Test
	void nonNumericTextIsReturnedAsIs() {
		assertEquals("abc", TxtUtil.getStringNumber("abc", 2));
	}

}
