package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;

import java.util.List;
import java.util.ArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.runtime.ErrorReporter;
import me.afterchange.spellengine.runtime.MagicScheduler;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Error files: repeated errors are written once, the folder keeps at most error-log-limit files, and a message
 * repeated by a wrapping exception is shown once.
 */
class ErrorLoggingTest extends SpellEngineTestBase {

	private File errors;

	@BeforeEach
	void setUp() {
		errors = new File(plugin.getDataFolder(), "errors");
		ErrorReporter.clearRepeated();
	}

	@Test
	void anErrorInAScheduledTaskIsSaved() {
		MagicScheduler.runLater(() -> {
			throw new IllegalStateException("from a task");
		}, 1);
		server.getScheduler().performTicks(2);

		assertEquals(1, files());
	}

	@Test
	void anErrorRepeatedEveryTickIsWrittenOnce() {
		for (int i = 0; i < 20; i++) ErrorReporter.report(sameError());

		assertEquals(1, files());
	}

	@Test
	void differentErrorsAreAllWritten() {
		// In the same millisecond too: each error gets its own file.
		ErrorReporter.report(sameError());
		ErrorReporter.report(new IllegalArgumentException("another place"));

		assertEquals(2, files());
	}

	@Test
	void theFolderKeepsAtMostTheLimit() throws IOException, InterruptedException {
		assertEquals(100, SpellEngine.services().getSettings().getErrorLogLimit(), "the default limit");

		File general = new File(plugin.getDataFolder(), "general.yml");
		Files.writeString(general.toPath(), Files.readString(general.toPath()).replace("error-log-limit: 100", "error-log-limit: 2"));
		reload();

		// Thrown from different places, so none is a repeat of another.
		for (int i = 0; i < 4; i++) {
			ErrorReporter.report(errorFromDepth(i));
			Thread.sleep(2);
		}

		assertEquals(2, files());
	}

	@Test
	void aWrappedErrorIsShownOnce() throws IOException {
		List<String> logged = new ArrayList<>();
		Handler handler = new Handler() {
			@Override
			public void publish(LogRecord record) {
				logged.add(record.getMessage());
			}

			@Override
			public void flush() {}

			@Override
			public void close() {}
		};

		plugin.getLogger().addHandler(handler);
		try {
			IllegalStateException cause = new IllegalStateException("inner message");
			ErrorReporter.report(new RuntimeException(cause.getMessage(), cause));
		} finally {
			plugin.getLogger().removeHandler(handler);
		}

		assertEquals(1, logged.stream().filter(line -> line.contains("inner message")).count(), "logged: " + logged);

		File[] written = errors.listFiles();
		assertNotNull(written);
		assertEquals(1, written.length);
		String file = Files.readString(written[0].toPath());
		assertEquals(1, file.split("java.lang.IllegalStateException: inner message", -1).length - 1, file);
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
