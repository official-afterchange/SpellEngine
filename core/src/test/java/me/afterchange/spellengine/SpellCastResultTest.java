package me.afterchange.spellengine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class SpellCastResultTest {

	@Test
	void normalCastHandledNormallyIsSuccess() {
		SpellCastResult result = new SpellCastResult(SpellCastState.NORMAL, PostCastAction.HANDLE_NORMALLY);
		assertTrue(result.success());
		assertFalse(result.fail());
	}

	@Test
	void alreadyHandledIsFailure() {
		SpellCastResult result = new SpellCastResult(SpellCastState.NORMAL, PostCastAction.ALREADY_HANDLED);
		assertFalse(result.success());
		assertTrue(result.fail());
	}

	@ParameterizedTest
	@EnumSource(value = SpellCastState.class, names = "NORMAL", mode = EnumSource.Mode.EXCLUDE)
	void nonNormalStateIsFailure(SpellCastState state) {
		SpellCastResult result = new SpellCastResult(state, PostCastAction.HANDLE_NORMALLY);
		assertFalse(result.success());
		assertTrue(result.fail());
	}

	@ParameterizedTest
	@EnumSource(PostCastAction.class)
	void successAndFailAreOpposites(PostCastAction action) {
		for (SpellCastState state : SpellCastState.values()) {
			SpellCastResult result = new SpellCastResult(state, action);
			assertNotEquals(result.success(), result.fail());
		}
	}

	@Test
	void postCastActionFlags() {
		assertAll(
			() -> assertFlags(PostCastAction.HANDLE_NORMALLY, true, true, true),
			() -> assertFlags(PostCastAction.ALREADY_HANDLED, false, false, false),
			() -> assertFlags(PostCastAction.NO_MESSAGES, true, true, false),
			() -> assertFlags(PostCastAction.NO_REAGENTS, true, false, true),
			() -> assertFlags(PostCastAction.NO_COOLDOWN, false, true, true),
			() -> assertFlags(PostCastAction.MESSAGES_ONLY, false, false, true),
			() -> assertFlags(PostCastAction.REAGENTS_ONLY, false, true, false),
			() -> assertFlags(PostCastAction.COOLDOWN_ONLY, true, false, false),
			() -> assertFlags(PostCastAction.DELAYED, false, false, false)
		);
	}

	private static void assertFlags(PostCastAction action, boolean cooldown, boolean reagents, boolean messages) {
		assertEquals(cooldown, action.setCooldown(), action + " cooldown");
		assertEquals(reagents, action.chargeReagents(), action + " reagents");
		assertEquals(messages, action.sendMessages(), action + " messages");
	}

}
