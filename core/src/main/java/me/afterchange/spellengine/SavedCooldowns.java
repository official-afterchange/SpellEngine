package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;

import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.Collection;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * Keeps spell cooldowns across a reload ({@code cooldowns-persist-through-reload}), in {@code cooldowns.txt}.
 * Each line is {@code <spell>:<uuid>:<end time in milliseconds>}.
 */
final class SavedCooldowns {

	static final String FILE_NAME = "cooldowns.txt";

	private SavedCooldowns() {
	}

	/**
	 * Writes the cooldowns that have not ended yet.
	 */
	static void save(File file, Collection<Spell> spells) {
		long now = System.currentTimeMillis();
		StringBuilder builder = new StringBuilder();

		for (Spell spell : spells) {
			for (Map.Entry<UUID, Long> entry : spell.getCooldowns().entrySet()) {
				if (entry.getValue() <= now) continue;
				builder.append(spell.getInternalName()).append(':')
					.append(entry.getKey()).append(':')
					.append(entry.getValue()).append('\n');
			}
		}

		try {
			Files.writeString(file.toPath(), builder, StandardCharsets.UTF_8);
		} catch (IOException e) {
			MagicLog.error("Failed to save cooldowns to '" + FILE_NAME + "'.", e);
			file.delete();
		}
	}

	/**
	 * Gives the saved cooldowns that have not ended yet back to their spells, then deletes the file.
	 */
	static void restore(File file) {
		if (!file.exists()) return;

		try {
			long now = System.currentTimeMillis();
			List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
			for (String line : lines) {
				if (line.isEmpty()) continue;

				String[] data = line.split(":");
				long cooldown = Long.parseLong(data[2]);
				if (cooldown <= now) continue;

				Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(data[0]);
				if (spell != null) spell.setCooldownManually(UUID.fromString(data[1]), cooldown);
			}
		} catch (Exception e) {
			MagicLog.error("Failed to load saved cooldowns from '" + FILE_NAME + "'.", e);
		} finally {
			file.delete();
		}
	}

}
