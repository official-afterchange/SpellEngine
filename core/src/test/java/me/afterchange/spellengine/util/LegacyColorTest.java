package me.afterchange.spellengine.util;

import org.junit.jupiter.api.Test;
import me.afterchange.spellengine.util.text.ComponentUtil;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyColorTest {

	@Test
	void translatesAlternateCodes() {
		assertEquals("§aHello §lbold", ComponentUtil.translateAlternateColorCodes("&aHello &Lbold"));
	}

	@Test
	void keepsInvalidAlternateCodes() {
		assertEquals("&zNope & more", ComponentUtil.translateAlternateColorCodes("&zNope & more"));
	}

	@Test
	void convertsLegacyColorsToMiniMessage() {
		assertEquals("<green>Hi <gold>there", ComponentUtil.getMiniMessageFromLegacy("&aHi §6there"));
	}

	@Test
	void convertsLegacyDecorationsToMiniMessage() {
		assertEquals("<underlined>a<obfuscated>b<reset>c", ComponentUtil.getMiniMessageFromLegacy("&na&kb&rc"));
	}

	@Test
	void convertsHexColorsToMiniMessage() {
		assertEquals("<#ff0000>red", ComponentUtil.getMiniMessageFromLegacy("&#ff0000red"));
	}

}
