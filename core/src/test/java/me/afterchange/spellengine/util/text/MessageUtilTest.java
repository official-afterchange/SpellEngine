package me.afterchange.spellengine.util.text;

import org.junit.jupiter.api.Test;
import me.afterchange.spellengine.util.text.MessageUtil;

import static org.junit.jupiter.api.Assertions.*;

class MessageUtilTest {

	@Test
	void argumentSubstitutionReplacesByIndex() {
		String[] args = {"Alice", "fire"};
		assertEquals("Alice casts fire", MessageUtil.doArgumentSubstitution("%arg:1% casts %arg:2%", args));
	}

	@Test
	void argumentSubstitutionUsesDefaultWhenMissing() {
		assertEquals("hello world", MessageUtil.doArgumentSubstitution("hello %arg:1:world%", null));
		assertEquals("hello world", MessageUtil.doArgumentSubstitution("hello %arg:3:world%", new String[] {"a"}));
	}

	@Test
	void argumentSubstitutionWithoutDefaultBecomesEmpty() {
		assertEquals("value: ", MessageUtil.doArgumentSubstitution("value: %arg:2%", new String[] {"a"}));
	}

	@Test
	void argumentSubstitutionKeepsSpecialCharacters() {
		assertEquals("cost: $5", MessageUtil.doArgumentSubstitution("cost: %arg:1%", new String[] {"$5"}));
	}

	@Test
	void argumentSubstitutionHandlesNullAndEmpty() {
		assertNull(MessageUtil.doArgumentSubstitution(null, new String[] {"a"}));
		assertEquals("", MessageUtil.doArgumentSubstitution("", new String[] {"a"}));
	}

	@Test
	void requireReplacementDetectsPlaceholders() {
		assertTrue(MessageUtil.requireReplacement("%arg:1%"));
		assertTrue(MessageUtil.requireReplacement("%var:mana%"));
		assertTrue(MessageUtil.requireReplacement("%castervar:mana:2%"));
		assertTrue(MessageUtil.requireReplacement("%playervar:Bob:mana%"));
		assertTrue(MessageUtil.requireReplacement("%papi:player_name%"));
		assertTrue(MessageUtil.requireReplacement("Hit by %a"));
		assertTrue(MessageUtil.requireReplacement("%t was hit"));
	}

	@Test
	void requireReplacementIgnoresPlainText() {
		assertFalse(MessageUtil.requireReplacement("Just a message"));
		assertFalse(MessageUtil.requireReplacement("100% sure"));
	}

	@Test
	void formatMessageAppliesReplacementPairs() {
		assertEquals("You learned Fireball!", MessageUtil.formatMessage("You learned %s!", "%s", "Fireball"));
		assertEquals("a-b", MessageUtil.formatMessage("%1-%2", "%1", "a", "%2", "b"));
	}

	@Test
	void formatMessageTreatsNullReplacementAsEmpty() {
		assertEquals("value: ", MessageUtil.formatMessage("value: %v", "%v", null));
	}

	@Test
	void formatMessageIgnoresUnpairedReplacement() {
		assertEquals("keep %x", MessageUtil.formatMessage("keep %x", "%x"));
	}

	@Test
	void formatMessageReturnsEmptyForNullOrEmpty() {
		assertEquals("", MessageUtil.formatMessage(null));
		assertEquals("", MessageUtil.formatMessage(""));
	}

}
