package me.afterchange.spellengine.util;

import org.junit.jupiter.api.Test;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import org.bukkit.Input;

import me.afterchange.spellengine.util.grammars.*;

import static org.junit.jupiter.api.Assertions.*;

class InputPredicateTest {

	private record TestInput(boolean isForward, boolean isBackward, boolean isLeft, boolean isRight,
							 boolean isJump, boolean isSneak, boolean isSprint) implements Input {}

	private static final TestInput NONE = new TestInput(false, false, false, false, false, false, false);
	private static final TestInput FORWARD = new TestInput(true, false, false, false, false, false, false);
	private static final TestInput JUMP = new TestInput(false, false, false, false, true, false, false);
	private static final TestInput SNEAK = new TestInput(false, false, false, false, false, true, false);
	private static final TestInput JUMP_SNEAK = new TestInput(false, false, false, false, true, true, false);
	private static final TestInput FORWARD_SPRINT = new TestInput(true, false, false, false, false, false, true);

	@Test
	void singleInput() {
		InputPredicate predicate = InputPredicate.fromString("jump");
		assertNotNull(predicate);
		assertTrue(predicate.test(JUMP));
		assertFalse(predicate.test(NONE));
	}

	@Test
	void isCaseInsensitive() {
		InputPredicate predicate = InputPredicate.fromString("SnEaK");
		assertNotNull(predicate);
		assertTrue(predicate.test(SNEAK));
	}

	@Test
	void operators() {
		assertTrue(InputPredicate.fromString("jump & sneak").test(JUMP_SNEAK));
		assertFalse(InputPredicate.fromString("jump & sneak").test(JUMP));

		assertTrue(InputPredicate.fromString("jump | sneak").test(SNEAK));
		assertFalse(InputPredicate.fromString("jump | sneak").test(NONE));

		assertTrue(InputPredicate.fromString("jump ^ sneak").test(JUMP));
		assertFalse(InputPredicate.fromString("jump ^ sneak").test(JUMP_SNEAK));

		assertTrue(InputPredicate.fromString("!jump").test(NONE));
		assertFalse(InputPredicate.fromString("!jump").test(JUMP));
	}

	@Test
	void andBindsTighterThanOr() {
		// forward | (jump & sneak)
		InputPredicate predicate = InputPredicate.fromString("forward | jump & sneak");
		assertTrue(predicate.test(FORWARD));
		assertTrue(predicate.test(JUMP_SNEAK));
		assertFalse(predicate.test(JUMP));
	}

	@Test
	void parenthesesOverridePrecedence() {
		// (forward | jump) & sneak
		InputPredicate predicate = InputPredicate.fromString("(forward | jump) & sneak");
		assertFalse(predicate.test(FORWARD));
		assertTrue(predicate.test(JUMP_SNEAK));
	}

	@Test
	void notBindsTighterThanAnd() {
		// (!forward) & sprint
		InputPredicate predicate = InputPredicate.fromString("!forward & sprint");
		assertFalse(predicate.test(FORWARD_SPRINT));
		assertTrue(predicate.test(new TestInput(false, false, false, false, false, false, true)));
	}

	@Test
	void emptyOrNullGivesNoPredicate() {
		assertNull(InputPredicate.fromString(null));
		assertNull(InputPredicate.fromString(""));
	}

	@Test
	void invalidSyntaxIsRejected() {
		assertThrows(RuntimeException.class, () -> parse("jump &"));
		assertThrows(RuntimeException.class, () -> parse("fly"));
		assertThrows(RuntimeException.class, () -> parse("(jump"));
	}

	private static void parse(String input) {
		InputPredicateLexer lexer = new InputPredicateLexer(CharStreams.fromString(input));
		lexer.removeErrorListeners();
		lexer.addErrorListener(GrammarUtils.LEXER_LISTENER);

		InputPredicateParser parser = new InputPredicateParser(new CommonTokenStream(lexer));
		parser.removeErrorListeners();
		parser.addErrorListener(GrammarUtils.PARSER_LISTENER);

		new InputPredicateVisitorImpl().visit(parser.parse());
	}

}
