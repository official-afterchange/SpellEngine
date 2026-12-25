package me.afterchange.spellengine.spells.command;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.HashMap;
import java.util.Objects;
import java.io.IOException;
import java.util.Collections;
import java.util.logging.Level;

import com.google.common.collect.Iterables;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.configuration.file.YamlConfiguration;

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import io.papermc.paper.command.brigadier.CommandSourceStack;

import me.afterchange.spellengine.runtime.DryRun;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.*;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.commands.parsers.OwnedSpellParser;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class KeybindSpell extends CommandSpell implements BlockingSuggestionProvider.Strings<CommandSourceStack> {

	// By player unique id, as the files: a name can change hands. Emptied when the player leaves.
	private final Map<UUID, Keybinds> playerKeybinds;

	private ItemStack wandItem;
	private ItemStack defaultSpellIcon;

	public KeybindSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		playerKeybinds = new HashMap<>();

		MagicItem magicWandItem = MagicItems.getMagicItemFromString(getConfigString("wand-item", "blaze_rod"));
		if (magicWandItem != null) wandItem = magicWandItem.getItemStack();

		MagicItem magicIconItem = MagicItems.getMagicItemFromString(getConfigString("default-spell-icon", "redstone"));
		if (magicIconItem != null) defaultSpellIcon = magicIconItem.getItemStack();
	}

	@Override
	protected void initialize() {
		super.initialize();

		if (!DryRun.isRunning()) PlayerUtil.forEachPlayerOnline(this::loadKeybinds);
	}

	/**
	 * The keybinds file of a player, named after their unique id: it follows them when they change their name.
	 */
	private static File keybindsFile(Player player) {
		return new File(SpellEngine.getInstance().getDataFolder(), "spellbooks" + File.separator + "keybinds-" + player.getUniqueId() + ".txt");
	}

	/**
	 * The file of a player's keybinds before 3.0.0, named after their name.
	 */
	private static File legacyKeybindsFile(Player player) {
		return new File(SpellEngine.getInstance().getDataFolder(), "spellbooks" + File.separator + "keybinds-" + player.getName().toLowerCase() + ".txt");
	}

	private void loadKeybinds(Player player) {
		File file = keybindsFile(player);
		if (!file.exists()) {
			// Moved to the unique id the first time: the player has the name of the file now, so it is theirs.
			File legacy = legacyKeybindsFile(player);
			if (!legacy.exists()) return;
			if (!legacy.renameTo(file)) file = legacy;
		}
		try {
			Keybinds keybinds = new Keybinds(player);
			YamlConfiguration conf = new YamlConfiguration();
			conf.load(file);
			for (String key : conf.getKeys(false)) {
				int slot = Integer.parseInt(key);
				String spellName = conf.getString(key, "");
				Spell spell = services.getSpellRegistry().getByInternalName(spellName);
				if (spell != null) keybinds.setKeybind(slot, spell);
			}
			playerKeybinds.put(player.getUniqueId(), keybinds);
		} catch (Exception e) {
			MagicLog.log(Level.SEVERE, "Failed to load player keybinds for " + player.getName(), e);
		}

	}

	private void saveKeybinds(Keybinds keybinds) {
		File file = keybindsFile(keybinds.player);
		YamlConfiguration conf = new YamlConfiguration();
		Spell[] binds = keybinds.keybinds;
		for (int i = 0; i < binds.length; i++) {
			if (binds[i] == null) continue;
			conf.set(i + "", binds[i].getInternalName());
		}
		try {
			AtomicFile.write(file, conf.saveToString());
		} catch (IOException e) {
			MagicLog.log(Level.SEVERE, "Failed to save keybinds for " + keybinds.player.getName(), e);
		}
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		if (!data.hasArgs() || data.args().length != 1) {
			sendMessage("Invalid args.", caster);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Keybinds keybinds = playerKeybinds.computeIfAbsent(caster.getUniqueId(), uuid -> new Keybinds(caster));

		int slot = caster.getInventory().getHeldItemSlot();
		ItemStack item = caster.getEquipment().getItemInMainHand();

		if (data.args()[0].equalsIgnoreCase("clear")) {
			keybinds.clearKeybind(slot);
			saveKeybinds(keybinds);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		if (data.args()[0].equalsIgnoreCase("clearall")) {
			keybinds.clearKeybinds();
			saveKeybinds(keybinds);
			return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
		}

		if (!item.getType().isAir()) {
			caster.sendMessage("Not empty.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Spell spell = services.getSpellRegistry().getByName(data.args()[0]);
		if (spell == null || !services.getSpellbook(caster).hasSpell(spell)) {
			caster.sendMessage("No spell.");
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		keybinds.setKeybind(slot, spell);
		keybinds.select(slot);
		saveKeybinds(keybinds);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		return false;
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<CommandSourceStack> context, @NotNull CommandInput input) {
		CommandSourceStack stack = context.sender();

		CommandSender executor = Objects.requireNonNullElse(stack.getExecutor(), stack.getSender());
		if (!(executor instanceof Player caster)) return Collections.emptyList();

		return Iterables.concat(OwnedSpellParser.suggest(caster), List.of("clear", "clearall"));
	}

	@EventHandler
	public void onItemHeldChange(PlayerItemHeldEvent event) {
		Keybinds keybinds = playerKeybinds.get(event.getPlayer().getUniqueId());
		if (keybinds == null) return;
		keybinds.deselect(event.getPreviousSlot());
		keybinds.select(event.getNewSlot());
	}

	@EventHandler
	public void onAnimate(PlayerArmSwingEvent event) {
		Keybinds keybinds = playerKeybinds.get(event.getPlayer().getUniqueId());
		if (keybinds == null) return;
		boolean casted = keybinds.castKeybind(event.getPlayer().getInventory().getHeldItemSlot());
		if (casted) event.setCancelled(true);
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerInteract(PlayerInteractEvent event) {
		Keybinds keybinds = playerKeybinds.get(event.getPlayer().getUniqueId());
		if (keybinds == null) return;

		if (keybinds.hasKeybind(event.getPlayer().getInventory().getHeldItemSlot())) {
			event.setCancelled(true);
		}
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onPlayerJoin(PlayerJoinEvent event) {
		loadKeybinds(event.getPlayer());
	}

	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		playerKeybinds.remove(event.getPlayer().getUniqueId());
	}

	public ItemStack getWandItem() {
		return wandItem;
	}

	public void setWandItem(ItemStack wandItem) {
		this.wandItem = wandItem;
	}

	public ItemStack getDefaultSpellIcon() {
		return defaultSpellIcon;
	}

	public void setDefaultSpellIcon(ItemStack defaultSpellIcon) {
		this.defaultSpellIcon = defaultSpellIcon;
	}

	private class Keybinds {

		private Player player;
		private Spell[] keybinds;

		private Keybinds(Player player) {
			this.player = player;
			this.keybinds = new Spell[10];
		}

		private void deselect(int slot) {
			Spell spell = keybinds[slot];
			if (spell == null) return;
			ItemStack spellIcon = spell.getSpellIcon();
			if (spellIcon == null && defaultSpellIcon != null) spellIcon = defaultSpellIcon;
			services.getVolatileCodeHandler().sendFakeSlotUpdate(player, slot, spellIcon);
		}

		private void select(int slot) {
			Spell spell = keybinds[slot];
			if (spell == null) return;
			if (wandItem == null) return;
			services.getVolatileCodeHandler().sendFakeSlotUpdate(player, slot, wandItem);
		}

		private boolean hasKeybind(int slot) {
			return keybinds[slot] != null;
		}

		private boolean castKeybind(int slot) {
			Spell spell = keybinds[slot];
			if (spell == null) return false;
			spell.hardCast(new SpellData(player));
			return true;
		}

		private void setKeybind(int slot, Spell spell) {
			keybinds[slot] = spell;
		}

		private void clearKeybind(int slot) {
			keybinds[slot] = null;
			services.getVolatileCodeHandler().sendFakeSlotUpdate(player, slot, null);
		}

		private void clearKeybinds() {
			for (int i = 0; i < keybinds.length; i++) {
				if (keybinds[i] == null) continue;
				keybinds[i] = null;
				services.getVolatileCodeHandler().sendFakeSlotUpdate(player, i, null);
			}
		}

	}

}
