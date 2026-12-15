package me.afterchange.spellengine.spells.command;

import java.io.File;
import java.util.*;
import java.io.IOException;
import java.util.function.Consumer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.itemreader.alternative.AlternativeReaderManager;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;

/**
 * Serializes items of the caster into a magic item YAML file in the plugin's "items" folder.
 */
public class ItemSerializeSpell extends CommandSpell {

	private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

	private File dataFolder;

	private final ConfigData<Integer> indentation;

	private final ConfigData<String> serializerKey;
	private final ConfigData<String> items;
	private final ConfigData<String> fileName;
	private final ConfigData<String> itemName;
	private final ConfigData<String> header;

	private final String strNoItem;
	private final String strFailed;
	private final String strSaved;

	public ItemSerializeSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		indentation = getConfigDataInt("indentation", 4);

		serializerKey = getConfigDataString("serializer-key", "external::spigot");
		items = getConfigDataString("items", "main_hand");
		fileName = getConfigDataString("file-name", "");
		itemName = getConfigDataString("item-name", "");
		header = getConfigDataString("header", "");

		strNoItem = getConfigString("str-no-item", "You must be holding an item in your hand.");
		strFailed = getConfigString("str-failed", "Unable to serialize the item.");
		strSaved = getConfigString("str-saved", "Saved %count item(s) to %file.");
	}

	@Override
	protected void initialize() {
		// Setup data folder
		dataFolder = new File(SpellEngine.getInstance().getDataFolder(), "items");
		if (!dataFolder.exists()) dataFolder.mkdirs();
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		List<ItemStack> stacks = collectItems(caster.getInventory(), items.get(data));
		if (stacks.isEmpty()) {
			sendMessage(strNoItem, caster, data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		// Serialize on the main thread, since it reads item data.
		YamlConfiguration config = new YamlConfiguration();
		config.options().indent(indentation.get(data));

		String header = this.header.get(data);
		if (header != null && !header.isEmpty()) config.options().setHeader(Arrays.asList(header.split("\n")));

		String baseName = itemName.get(data);
		Set<String> usedNames = new HashSet<>();
		for (ItemStack stack : stacks) {
			ConfigurationSection section = AlternativeReaderManager.serialize(serializerKey.get(data), stack);
			if (section == null) {
				sendMessage(strFailed, caster, data);
				return new CastResult(PostCastAction.ALREADY_HANDLED, data);
			}

			String name = baseName == null || baseName.isEmpty() ? stack.getType().getKey().getKey() : sanitize(baseName);
			config.set("magic-items." + unique(name, usedNames), section);
		}

		String name = fileName.get(data);
		if (name == null || name.isEmpty()) name = caster.getName() + "-" + LocalDateTime.now().format(TIMESTAMP);
		File file = uniqueFile(sanitize(name));

		// Write the file off the main thread, then report back on it, unless SpellEngine was unloaded meanwhile.
		String count = String.valueOf(stacks.size());
		SpellData reportData = data;
		Consumer<Boolean> report = SpellEngine.whileLoaded(success -> {
			if (!caster.isOnline()) return;
			if (success) sendMessage(strSaved, caster, reportData, "%file", file.getName(), "%count", count);
			else sendMessage(strFailed, caster, reportData);
		});

		SpellEngine plugin = SpellEngine.getInstance();
		MagicScheduler.runAsync(() -> {
			boolean saved;
			try {
				config.save(file);
				saved = true;
			} catch (IOException e) {
				plugin.getLogger().warning("ItemSerializeSpell '" + internalName + "' could not save '" + file.getName() + "': " + e.getMessage());
				saved = false;
			}

			boolean success = saved;
			try {
				MagicScheduler.run(() -> report.accept(success));
			} catch (IllegalPluginAccessException ignored) {
				// The plugin was disabled in the meantime.
			}
		});

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	private static List<ItemStack> collectItems(PlayerInventory inventory, String source) {
		List<ItemStack> stacks = new ArrayList<>();
		switch (source == null ? "" : source.toLowerCase(Locale.ROOT)) {
			case "off_hand", "offhand" -> stacks.add(inventory.getItemInOffHand());
			case "hotbar" -> {
				for (int slot = 0; slot < 9; slot++) stacks.add(inventory.getItem(slot));
			}
			case "armor" -> stacks.addAll(Arrays.asList(inventory.getArmorContents()));
			case "inventory" -> stacks.addAll(Arrays.asList(inventory.getContents()));
			default -> stacks.add(inventory.getItemInMainHand());
		}
		stacks.removeIf(stack -> stack == null || stack.getType().isAir());
		return stacks;
	}

	private static String sanitize(String name) {
		String sanitized = name.replaceAll("[^A-Za-z0-9_.-]", "_");
		return sanitized.isEmpty() ? "item" : sanitized;
	}

	private static String unique(String name, Set<String> used) {
		String result = name;
		for (int i = 2; !used.add(result); i++) result = name + "_" + i;
		return result;
	}

	private File uniqueFile(String name) {
		File file = new File(dataFolder, name + ".yml");
		for (int i = 2; file.exists(); i++) file = new File(dataFolder, name + "-" + i + ".yml");
		return file;
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		return false;
	}

	public File getDataFolder() {
		return dataFolder;
	}

	public void setDataFolder(File dataFolder) {
		this.dataFolder = dataFolder;
	}

}
