package me.afterchange.spellengine.util;

import org.bukkit.Color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SmallUtilTest {

	@ParameterizedTest
	@ValueSource(strings = {"yes", "TRUE", " Yes "})
	void recognisesYes(String value) {
		assertTrue(BooleanUtils.isYes(value));
		assertFalse(BooleanUtils.isNo(value));
	}

	@ParameterizedTest
	@ValueSource(strings = {"no", "FALSE", " No "})
	void recognisesNo(String value) {
		assertTrue(BooleanUtils.isNo(value));
		assertFalse(BooleanUtils.isYes(value));
	}

	@Test
	void neitherYesNorNo() {
		assertFalse(BooleanUtils.isYes("maybe"));
		assertFalse(BooleanUtils.isNo("maybe"));
	}

	@Test
	void relativeAngleAddsToReference() {
		assertEquals(100F, new Angle(10, true).apply(90));
	}

	@Test
	void absoluteAngleIgnoresReference() {
		assertEquals(10F, new Angle(10, false).apply(90));
	}

	@Test
	void defaultAngleKeepsReference() {
		assertEquals(45F, Angle.DEFAULT.apply(45));
	}

	@Test
	void parsesHexColors() {
		assertEquals(Color.fromRGB(0xFF8800), ColorUtil.getColorFromHexString("#ff8800"));
		assertEquals(Color.fromRGB(0x00FF00), ColorUtil.getColorFromHexString("00ff00"));
	}

	@Test
	void parsesArgbHexColors() {
		assertEquals(Color.fromARGB(0x80FF0000), ColorUtil.getColorFromARGHexString("#80ff0000", false));
	}

	@Test
	void rejectsInvalidHexColors() {
		assertNull(ColorUtil.getColorFromHexString("nothex", false));
		assertNull(ColorUtil.getColorFromHexString(null, false));
	}

	@Test
	void intMapCounts() {
		IntMap<String> map = new IntMap<>();
		assertEquals(0, map.get("a"));
		assertEquals(1, map.increment("a"));
		assertEquals(4, map.increment("a", 3));
		assertEquals(3, map.decrement("a"));
		assertEquals(1, map.decrement("a", 2));
	}

}
