package me.afterchange.spellengine.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyColorTest {

	@Test
	void translatesAlternateCodes() {
		assertEquals("§aHello §lbold", Util.translateAlternateColorCodes("&aHello &Lbold"));
	}

	@Test
	void keepsInvalidAlternateCodes() {
		assertEquals("&zNope & more", Util.translateAlternateColorCodes("&zNope & more"));
	}

	@Test
	void convertsLegacyColorsToMiniMessage() {
		assertEquals("<green>Hi <gold>there", Util.getMiniMessageFromLegacy("&aHi §6there"));
	}

	@Test
	void convertsLegacyDecorationsToMiniMessage() {
		assertEquals("<underlined>a<obfuscated>b<reset>c", Util.getMiniMessageFromLegacy("&na&kb&rc"));
	}

	@Test
	void convertsHexColorsToMiniMessage() {
		assertEquals("<#ff0000>red", Util.getMiniMessageFromLegacy("&#ff0000red"));
	}

}
