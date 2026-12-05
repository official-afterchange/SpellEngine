package me.afterchange.spellengine.storage.types;

import java.io.File;
import java.io.IOException;

import java.util.List;
import java.util.ArrayList;
import java.util.logging.Level;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import org.bukkit.entity.Player;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.util.Util;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.SpellbookData;
import me.afterchange.spellengine.storage.StorageHandler;

/**
 * Stores each spellbook in {@code spellbooks/<uuid>.txt}, or {@code spellbooks/<world>/<uuid>.txt}
 * when spellbooks are separated per world. Each line is a spell's internal name, optionally followed
 * by {@code :} and its custom cast items.
 * <p>
 * The files are small, so they are read and written on the main thread.
 */
public class TXTFileStorage extends StorageHandler {

	public TXTFileStorage(SpellEngine plugin) {
		super(plugin);
	}

	@Override
	public void initialize() {

	}

	@Override
	public void load(Spellbook spellbook) {
		Player player = spellbook.getPlayer();
		try {
			SpellEngine.debug("  ...retrieving files...");
			File file = getFile(player, true);
			if (!file.exists()) return;

			read(file).applyTo(spellbook);
		} catch (Exception e) {
			plugin.getLogger().log(Level.SEVERE, "Error loading the spellbook of player '" + player.getName() + "'.", e);
		}
	}

	@Override
	public void save(Spellbook spellbook) {
		Player player = spellbook.getPlayer();
		try {
			File file = getFile(player, false);
			write(file, SpellbookData.of(spellbook));
			SpellEngine.debug("Saved spellbook for player '" + player.getName() + "'.");
		} catch (Exception e) {
			plugin.getLogger().log(Level.SEVERE, "Error saving the spellbook of player '" + player.getName() + "'.", e);
		}
	}

	@Override
	public void disable() {

	}

	/**
	 * Finds the spellbook file of a player. Files named after the player, from older versions,
	 * are renamed to the player's UUID when loading and deleted when saving.
	 */
	private File getFile(Player player, boolean loading) {
		File folder = new File(plugin.getDataFolder(), "spellbooks");
		if (SpellEngine.arePlayerSpellsSeparatedPerWorld()) folder = new File(folder, player.getWorld().getName());
		if (!folder.exists()) folder.mkdirs();

		File file = new File(folder, Util.getUniqueId(player) + ".txt");
		if (loading) {
			File oldFile = new File(folder, player.getName().toLowerCase() + ".txt");
			if (!file.exists() && oldFile.exists()) oldFile.renameTo(file);
		} else {
			File oldFile = new File(folder, player.getName() + ".txt");
			if (oldFile.exists()) oldFile.delete();
		}

		return file;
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
