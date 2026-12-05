package me.afterchange.spellengine.storage.types;

import java.io.File;
import java.io.IOException;

import java.util.List;
import java.util.ArrayList;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.SpellbookData;
import me.afterchange.spellengine.storage.AsyncStorageHandler;

/**
 * Stores each spellbook in {@code spellbooks/<uuid>.txt}, or {@code spellbooks/<world>/<uuid>.txt}
 * when spellbooks are separated per world. Each line is a spell's internal name, optionally followed
 * by {@code :} and its custom cast items.
 * <p>
 * Files are written on the storage thread. A spellbook that was not preloaded is read there too, while the
 * main thread waits: the files are small, so its spells are there at once.
 */
public class TXTFileStorage extends AsyncStorageHandler {

	public TXTFileStorage(SpellEngine plugin) {
		super(plugin);
	}

	@Override
	protected boolean loadsQuickly() {
		return true;
	}

	@Override
	protected String getName() {
		return "text files";
	}

	@Override
	protected SpellbookData read(StorageKey key) throws IOException {
		File folder = getFolder(key);
		File file = new File(folder, key.playerId() + ".txt");

		// Older versions named the file after the player.
		File oldFile = new File(folder, key.playerName().toLowerCase() + ".txt");
		if (!file.exists() && oldFile.exists()) oldFile.renameTo(file);

		if (!file.exists()) return SpellbookData.EMPTY;
		return read(file);
	}

	@Override
	protected void write(StorageKey key, SpellbookData data) throws IOException {
		File folder = getFolder(key);
		if (!folder.exists()) folder.mkdirs();

		File oldFile = new File(folder, key.playerName() + ".txt");
		if (oldFile.exists()) oldFile.delete();

		write(new File(folder, key.playerId() + ".txt"), data);
	}

	private File getFolder(StorageKey key) {
		File folder = new File(plugin.getDataFolder(), "spellbooks");
		return key.world().isEmpty() ? folder : new File(folder, key.world());
	}

	public static SpellbookData read(File file) throws IOException {
		List<SpellbookData.Entry> entries = new ArrayList<>();
		for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
			if (line.isEmpty()) continue;

			String[] data = line.split(":", 2);
			entries.add(new SpellbookData.Entry(data[0], data.length == 2 ? data[1] : null));
		}
		return new SpellbookData(entries);
	}

	public static void write(File file, SpellbookData data) throws IOException {
		StringBuilder builder = new StringBuilder();
		for (SpellbookData.Entry entry : data.entries()) {
			builder.append(entry.spell());
			if (entry.castItems() != null) builder.append(':').append(entry.castItems());
			builder.append('\n');
		}
		Files.writeString(file.toPath(), builder, StandardCharsets.UTF_8);
	}

}
