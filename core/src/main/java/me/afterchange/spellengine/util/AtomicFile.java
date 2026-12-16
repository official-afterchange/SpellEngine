package me.afterchange.spellengine.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

import org.jetbrains.annotations.NotNull;

/**
 * Writes files so that an error never leaves them empty or half written: the text goes to a temporary file next to
 * it, which then replaces it. Until then, the previous content stays.
 */
public final class AtomicFile {

	private AtomicFile() {
	}

	/**
	 * Replaces the content of a file, creating its folder if needed.
	 * @param file the file
	 * @param content the new content, written in UTF-8
	 * @throws IOException if it could not be written; the file then keeps its previous content
	 */
	public static void write(@NotNull File file, @NotNull String content) throws IOException {
		Path target = file.toPath().toAbsolutePath();
		Files.createDirectories(target.getParent());

		Path temporary = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
		try {
			Files.writeString(temporary, content, StandardCharsets.UTF_8);
			try {
				Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporary);
		}
	}

}
