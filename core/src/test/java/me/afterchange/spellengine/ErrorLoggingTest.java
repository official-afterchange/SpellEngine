package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Error files: repeated errors are written once, and the folder keeps at most error-log-limit files.
 */
class ErrorLoggingTest extends SpellEngineTestBase {

	private File errors;

	@BeforeEach
	void setUp() {
		errors = new File(plugin.getDataFolder(), "errors");
		SpellEngine.clearRepeatedErrors();
	}

	@Test
	void anErrorRepeatedEveryTickIsWrittenOnce() {
		for (int i = 0; i < 20; i++) SpellEngine.handleException(sameError());

		assertEquals(1, files());
	}

	@Test
	void differentErrorsAreAllWritten() throws InterruptedException {
		SpellEngine.handleException(sameError());
		Thread.sleep(2);
		SpellEngine.handleException(new IllegalArgumentException("another place"));

		assertEquals(2, files());
	}

	@Test
	void theFolderKeepsAtMostTheLimit() throws IOException, InterruptedException {
		assertEquals(100, SpellEngine.getErrorLogLimit(), "the default limit");

		File general = new File(plugin.getDataFolder(), "general.yml");
		Files.writeString(general.toPath(), Files.readString(general.toPath()).replace("error-log-limit: 100", "error-log-limit: 2"));
		reload();

		// Thrown from different places, so none is a repeat of another.
		for (int i = 0; i < 4; i++) {
			SpellEngine.handleException(errorFromDepth(i));
			Thread.sleep(2);
		}

		assertEquals(2, files());
	}

	private static Exception sameError() {
		return new IllegalStateException("the same place");
	}

	private static Exception errorFromDepth(int depth) {
		if (depth == 0) return new IllegalStateException("depth");
		return errorFromDepth(depth - 1);
	}

	private int files() {
		String[] names = errors.list();
		return names == null ? 0 : names.length;
	}

}
