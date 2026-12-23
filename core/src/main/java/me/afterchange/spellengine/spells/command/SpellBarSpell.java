package me.afterchange.spellengine.spells.command;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.*;
import java.util.logging.Level;

import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.configuration.ConfigurationSection;

import net.kyori.adventure.text.Component;

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.events.ISpellEngineCompatEvent;
import me.afterchange.spellengine.spells.CommandSpell;
import me.afterchange.spellengine.events.SpellBarIconEvent;
import me.afterchange.spellengine.events.SpellBarToggleEvent;
import me.afterchange.spellengine.events.SpellBarToggleEvent.Cause;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.volatilecode.HotbarOverride;
import me.afterchange.spellengine.util.text.ComponentUtil;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * A spell bar: a mode that shows the spells a player assigned, in place of their hotbar.
 * <p>
 * The first hotbar slot shows the toggle item and the 8 others the assigned spells. Nothing is moved in the
 * inventory: the bar is made of fake slot updates, sent again whenever the server may have sent the real items back.
 * Where the server version supports it, the packets that would send the real hotbar back are also rewritten (see
 * {@link HotbarOverride}), so the real items never flash on the bar.
 * Casting goes through {@link me.afterchange.spellengine.listeners.CastListener}, like a cast item.
 */
public class SpellBarSpell extends CommandSpell implements BlockingSuggestionProvider.Strings<CommandSourceStack> {

	private static final NamespacedKey TOGGLE_KEY = new NamespacedKey(SpellEngine.getInstance(), "spell_bar");

	private static final int BAR_SIZE = 9;
	private static final int PAGE_SIZE = 36;
	private static final int MENU_SIZE = 54;
	private static final int PREVIOUS_PAGE_SLOT = 36;
	private static final int NEXT_PAGE_SLOT = 44;
	// The last row mirrors the hotbar: toggle item, then the 8 spell slots.
	private static final int BAR_ROW_START = 45;
	// A click may reach the server as both an interaction and an arm swing.
	private static final int TOGGLE_DEBOUNCE_TICKS = 4;

	private static final Map<UUID, ActiveBar> ACTIVE_BARS = new HashMap<>();
	private static final Set<UUID> RECENT_TOGGLES = new HashSet<>();

	private final Map<UUID, String[]> assignments = new HashMap<>();
	private final Set<UUID> pendingRefreshes = new HashSet<>();

	private final ItemStack toggleItem;
	private final ItemStack emptySlotItem;
	private final ItemStack defaultSpellIcon;
	private final ItemStack separatorItem;

	private final Component menuTitle;
	private final boolean toggleWithSwapHands;
	private final boolean showHeldItem;
	private final boolean menuToggleItem;
	private final int refreshInterval;

	private final String strMenuSelect;
	private final String strMenuSelected;
	private final String strMenuAssign;
	private final String strMenuClear;
	private final String strMenuEmptySlot;
	private final String strMenuGetToggleItem;
	private final String strMenuPreviousPage;
	private final String strMenuNextPage;

	private int refreshTaskId = -1;

	public SpellBarSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		ItemStack toggle = createItem("toggle-item", "nether_star");
		if (toggle == null) {
			MagicLog.error("SpellBarSpell '" + internalName + "' has an invalid 'toggle-item' defined!");
			toggle = new ItemStack(Material.NETHER_STAR);
		}
		toggle.editMeta(meta -> meta.getPersistentDataContainer().set(TOGGLE_KEY, PersistentDataType.STRING, internalName));
		toggleItem = toggle;

		defaultSpellIcon = createItem("default-spell-icon", "redstone");
		emptySlotItem = createItem("empty-slot-item", "");
		separatorItem = createItem("menu-separator-item", "gray_stained_glass_pane");
		if (separatorItem != null) separatorItem.editMeta(meta -> meta.setHideTooltip(true));

		menuTitle = ComponentUtil.getMiniMessage(getConfigString("menu-title", "Spell bar"));
		toggleWithSwapHands = getConfigBoolean("toggle-with-swap-hands", false);
		showHeldItem = getConfigBoolean("show-held-item", false);
		menuToggleItem = getConfigBoolean("menu-toggle-item", true);
		refreshInterval = getConfigInt("refresh-interval", 20);

		strMenuSelect = getConfigString("str-menu-select", "<gray>Click to select this spell.");
		strMenuSelected = getConfigString("str-menu-selected", "<green>Selected: click a bar slot below.");
		strMenuAssign = getConfigString("str-menu-assign", "<gray>Left click: place the selected spell here.");
		strMenuClear = getConfigString("str-menu-clear", "<gray>Right click: empty this slot.");
		strMenuEmptySlot = getConfigString("str-menu-empty-slot", "<dark_gray>Empty slot");
		strMenuGetToggleItem = getConfigString("str-menu-get-toggle-item", "<gray>Click to get the toggle item.");
		strMenuPreviousPage = getConfigString("str-menu-previous-page", "<yellow>Previous page");
		strMenuNextPage = getConfigString("str-menu-next-page", "<yellow>Next page");
	}

	@Override
	protected void initialize() {
		super.initialize();

		if (refreshInterval > 0) refreshTaskId = MagicScheduler.runRepeating(this::refreshAll, refreshInterval, refreshInterval);
	}

	@Override
	protected void turnOff() {
		if (refreshTaskId != -1) {
			MagicScheduler.cancel(refreshTaskId);
			refreshTaskId = -1;
		}

		for (Player player : Bukkit.getOnlinePlayers()) {
			if (isActiveFor(player)) disable(player);

			InventoryView view = player.getOpenInventory();
			// No top inventory: nothing open (MockBukkit).
			if (view.getTopInventory() != null && view.getTopInventory().getHolder(false) instanceof BarMenu menu && menu.getSpell() == this)
				view.close();
		}

		ACTIVE_BARS.values().removeIf(bar -> bar.spell == this);
		RECENT_TOGGLES.clear();
		pendingRefreshes.clear();
		assignments.clear();
	}

	@Override
	public CastResult cast(SpellData data) {
		if (!(data.caster() instanceof Player caster)) return new CastResult(PostCastAction.ALREADY_HANDLED, data);

		String[] args = data.args();
		if (args != null && args.length > 0 && args[0].equalsIgnoreCase("toggle")) {
			if (isActiveFor(caster)) disable(caster, Cause.CAST);
			else enable(caster, Cause.CAST);
		} else openMenu(caster);

		playSpellEffects(data);
		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@Override
	public boolean castFromConsole(CommandSender sender, String[] args) {
		return false;
	}

	@Override
	public @NotNull Iterable<@NotNull String> stringSuggestions(@NotNull CommandContext<CommandSourceStack> context, @NotNull CommandInput input) {
		return List.of("toggle");
	}

	/**
	 * @return whether the player is using a spell bar
	 */
	public static boolean isActive(Player player) {
		return ACTIVE_BARS.containsKey(player.getUniqueId());
	}

	/**
	 * @return the spell the player holds on their spell bar, or null when the held slot has no spell they know
	 */
	public static Spell getHeldSpell(Player player) {
		ActiveBar bar = ACTIVE_BARS.get(player.getUniqueId());
		if (bar == null) return null;

		return bar.spell.getAssignedSpell(player, player.getInventory().getHeldItemSlot());
	}

	/**
	 * @return a copy of the item that toggles this spell bar
	 */
	public ItemStack getToggleItem() {
		return toggleItem.clone();
	}

	public boolean isToggleItem(ItemStack item) {
		if (item == null || !item.hasItemMeta()) return false;
		return internalName.equals(item.getItemMeta().getPersistentDataContainer().get(TOGGLE_KEY, PersistentDataType.STRING));
	}

	/**
	 * @return a copy of the icon of the spells that have no {@code spell-icon}, or null if there is none
	 */
	public ItemStack getDefaultSpellIcon() {
		return defaultSpellIcon == null ? null : defaultSpellIcon.clone();
	}

	/**
	 * @return whether the player is using this spell bar
	 */
	public boolean isOpenFor(Player player) {
		return isActiveFor(player);
	}

	/**
	 * Opens the bar if it is closed, closes it otherwise, as a click with the toggle item does.
	 * A second toggle within a few ticks is ignored: a click may reach the server twice.
	 *
	 * @return whether the bar changed: false if the player does not know the spell, the toggle was ignored or a
	 * {@link SpellBarToggleEvent} listener cancelled it
	 */
	public boolean toggle(Player player) {
		if (!isActiveFor(player) && !knowsSpell(player)) return false;
		return toggle(player, Cause.API);
	}

	/**
	 * @return whether the bar was opened: false if it already was, the player does not know the spell or a
	 * {@link SpellBarToggleEvent} listener cancelled it
	 */
	public boolean open(Player player) {
		if (isActiveFor(player) || !knowsSpell(player)) return false;
		return enable(player, Cause.API);
	}

	/**
	 * @return whether the bar was closed: false if it was not open or a {@link SpellBarToggleEvent} listener cancelled it
	 */
	public boolean close(Player player) {
		return disable(player, Cause.API);
	}

	/**
	 * @param slot the hotbar slot, from 1 to 8
	 * @return the spell assigned to the slot, or null if there is none or the player does not know it
	 */
	public Spell getAssignedSpell(Player player, int slot) {
		if (slot < 1 || slot >= BAR_SIZE) return null;

		String name = getAssignments(player)[slot];
		if (name == null) return null;

		Spell spell = services.getSpellRegistry().getByInternalName(name);
		if (spell == null || !services.getSpellbook(player).hasSpell(spell)) return null;

		return spell;
	}

	public void setAssignedSpell(Player player, int slot, Spell spell) {
		if (slot < 1 || slot >= BAR_SIZE) return;

		getAssignments(player)[slot] = spell == null ? null : spell.getInternalName();
		saveAssignments(player);

		if (isActiveFor(player)) sendBar(player);
	}

	private boolean isActiveFor(Player player) {
		ActiveBar bar = ACTIVE_BARS.get(player.getUniqueId());
		return bar != null && bar.spell == this;
	}

	private boolean knowsSpell(Player player) {
		return services.getSpellbook(player).hasSpell(this);
	}

	// Toggling

	private boolean toggle(Player player, Cause cause) {
		UUID uuid = player.getUniqueId();
		if (!RECENT_TOGGLES.add(uuid)) return false;
		MagicScheduler.runLater(() -> RECENT_TOGGLES.remove(uuid), TOGGLE_DEBOUNCE_TICKS);

		if (isActiveFor(player)) return disable(player, cause);
		return enable(player, cause);
	}

	private boolean enable(Player player, Cause cause) {
		ActiveBar current = ACTIVE_BARS.get(player.getUniqueId());
		if (current != null && current.spell == this) return false;

		if (!new SpellBarToggleEvent(this, player, true, cause).callEvent()) return false;

		if (current != null) current.spell.disable(player);

		PlayerInventory inventory = player.getInventory();
		ACTIVE_BARS.put(player.getUniqueId(), new ActiveBar(this, inventory.getHeldItemSlot()));

		inventory.setHeldItemSlot(0);
		sendBar(player);
		return true;
	}

	private boolean disable(Player player, Cause cause) {
		if (!isActiveFor(player)) return false;
		if (!new SpellBarToggleEvent(this, player, false, cause).callEvent()) return false;

		disable(player);
		return true;
	}

	/**
	 * Closes the bar without asking: no {@link SpellBarToggleEvent}.
	 */
	private void disable(Player player) {
		ActiveBar bar = ACTIVE_BARS.remove(player.getUniqueId());
		if (bar == null) return;

		clearOverride(player);
		player.getInventory().setHeldItemSlot(bar.previousSlot);
		// Sends the real items back.
		player.updateInventory();
	}

	private static void clearOverride(Player player) {
		HotbarOverride override = SpellEngine.services().getVolatileCodeHandler().getHotbarOverride();
		if (override != null) override.clear(player);
	}

	// Display

	private void sendBar(Player player) {
		var handler = services.getVolatileCodeHandler();

		ItemStack[] items = new ItemStack[BAR_SIZE];
		items[0] = getFirstSlotItem(player);

		ItemStack held = getOpeningItem(player);
		for (int slot = 1; slot < BAR_SIZE; slot++) {
			Spell spell = getAssignedSpell(player, slot);
			if (spell == null) {
				items[slot] = emptySlotItem;
				continue;
			}

			SpellBarIconEvent event = new SpellBarIconEvent(this, player, slot, spell, getIcon(spell), held);
			event.callEvent();
			items[slot] = event.getIcon();
		}

		// Where supported, every packet that would send the real hotbar back is rewritten: no flashing.
		HotbarOverride override = handler.getHotbarOverride();
		if (override != null) override.set(player, items);

		for (int slot = 0; slot < BAR_SIZE; slot++) handler.sendFakeSlotUpdate(player, slot, items[slot]);
	}

	private ItemStack getFirstSlotItem(Player player) {
		if (!showHeldItem) return toggleItem;

		ItemStack held = getOpeningItem(player);
		return held == null ? toggleItem : held;
	}

	/**
	 * @return the item held when the bar was opened (it stays in its slot, hidden by the bar), or null if none
	 */
	private ItemStack getOpeningItem(Player player) {
		ActiveBar bar = ACTIVE_BARS.get(player.getUniqueId());
		if (bar == null) return null;

		ItemStack held = player.getInventory().getItem(bar.previousSlot);
		return held == null || held.isEmpty() ? null : held;
	}

	private void scheduleRefresh(Player player) {
		if (!pendingRefreshes.add(player.getUniqueId())) return;

		MagicScheduler.runLater(() -> {
			pendingRefreshes.remove(player.getUniqueId());
			if (player.isOnline() && isActiveFor(player)) sendBar(player);
		}, 1);
	}

	private void refreshAll() {
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (!isActiveFor(player)) continue;

			if (knowsSpell(player)) sendBar(player);
			else disable(player);
		}
	}

	private ItemStack getIcon(Spell spell) {
		ItemStack icon = spell.getSpellIcon();
		if (icon == null || icon.getType().isAir()) icon = defaultSpellIcon;
		if (icon == null) icon = new ItemStack(Material.REDSTONE);

		icon = icon.clone();
		icon.editMeta(meta -> {
			if (!meta.hasCustomName()) meta.itemName(ComponentUtil.getMiniMessage(spell.getName()));
		});

		return icon;
	}

	// Assignments

	private String[] getAssignments(Player player) {
		return assignments.computeIfAbsent(player.getUniqueId(), uuid -> loadAssignments(player));
	}

	private File getAssignmentsFile(Player player) {
		return new File(SpellEngine.getInstance().getDataFolder(), "spellbar" + File.separator + player.getUniqueId() + ".yml");
	}

	private static YamlConfiguration newAssignmentsConfig() {
		YamlConfiguration config = new YamlConfiguration();
		// Internal spell names may contain dots.
		config.options().pathSeparator('/');
		return config;
	}

	private String[] loadAssignments(Player player) {
		String[] names = new String[BAR_SIZE];

		File file = getAssignmentsFile(player);
		if (!file.exists()) return names;

		try {
			YamlConfiguration config = newAssignmentsConfig();
			config.load(file);

			ConfigurationSection section = config.getConfigurationSection(internalName);
			if (section == null) return names;

			for (int slot = 1; slot < BAR_SIZE; slot++)
				names[slot] = section.getString(String.valueOf(slot));
		} catch (Exception e) {
			MagicLog.log(Level.SEVERE, "Failed to load the spell bar of " + player.getName(), e);
		}

		return names;
	}

	private void saveAssignments(Player player) {
		File file = getAssignmentsFile(player);
		String[] names = getAssignments(player);

		try {
			YamlConfiguration config = newAssignmentsConfig();
			if (file.exists()) config.load(file);

			config.set(internalName, null);
			for (int slot = 1; slot < BAR_SIZE; slot++)
				if (names[slot] != null) config.set(internalName + "/" + slot, names[slot]);

			File folder = file.getParentFile();
			if (!folder.exists() && !folder.mkdirs()) throw new IllegalStateException("Could not create " + folder);

			config.save(file);
		} catch (Exception e) {
			MagicLog.log(Level.SEVERE, "Failed to save the spell bar of " + player.getName(), e);
		}
	}

	// Menu

	private void openMenu(Player player) {
		BarMenu menu = new BarMenu(player);
		menu.render();
		player.openInventory(menu.getInventory());
	}

	private List<Spell> getMenuSpells(Player player) {
		// Through hasSpell: spells given by permission are only added to the spellbook when checked.
		Spellbook spellbook = services.getSpellbook(player);

		List<Spell> spells = new ArrayList<>();
		for (Spell spell : services.getSpellRegistry().getSpellsOrdered()) {
			if (spell.canCastWithItem() && !spell.isHelperSpell() && spellbook.hasSpell(spell)) spells.add(spell);
		}

		return spells;
	}

	private ItemStack withLore(ItemStack item, String... lines) {
		ItemStack copy = item.clone();
		copy.editMeta(meta -> {
			List<Component> lore = new ArrayList<>();
			for (String line : lines) {
				if (line != null && !line.isEmpty()) lore.add(ComponentUtil.getItemMiniMessage(line));
			}
			meta.lore(lore);
		});
		return copy;
	}

	private static ItemStack named(Material material, String name) {
		ItemStack item = new ItemStack(material);
		item.editMeta(meta -> meta.itemName(ComponentUtil.getMiniMessage(name)));
		return item;
	}

	@EventHandler
	public void onMenuClick(InventoryClickEvent event) {
		Inventory top = event.getView().getTopInventory();
		if (!(top.getHolder(false) instanceof BarMenu menu) || menu.getSpell() != this) return;

		event.setCancelled(true);
		if (event.getClickedInventory() != top) return;

		menu.click(event.getSlot(), event.isRightClick());
	}

	@EventHandler
	public void onMenuDrag(InventoryDragEvent event) {
		Inventory top = event.getView().getTopInventory();
		if (top.getHolder(false) instanceof BarMenu menu && menu.getSpell() == this) event.setCancelled(true);
	}

	// Toggling events

	@EventHandler(priority = EventPriority.LOW)
	public void onInteract(PlayerInteractEvent event) {
		Action action = event.getAction();
		if (action == Action.PHYSICAL) return;

		Player player = event.getPlayer();
		ActiveBar bar = ACTIVE_BARS.get(player.getUniqueId());

		if (bar != null) {
			if (bar.spell != this) return;

			// The real items are hidden: none of them may be used.
			event.setUseInteractedBlock(Event.Result.DENY);
			event.setUseItemInHand(Event.Result.DENY);

			if (action.isRightClick() && event.getHand() == EquipmentSlot.HAND && player.getInventory().getHeldItemSlot() == 0)
				toggle(player, Cause.ITEM);

			return;
		}

		if (!action.isRightClick() || event.getHand() != EquipmentSlot.HAND || !isToggleItem(event.getItem())) return;

		event.setUseInteractedBlock(Event.Result.DENY);
		event.setUseItemInHand(Event.Result.DENY);

		if (knowsSpell(player)) toggle(player, Cause.ITEM);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onArmSwing(PlayerArmSwingEvent event) {
		Player player = event.getPlayer();
		// A left click on the toggle item also leaves the bar: a right click on a fake item may reach the server
		// with an empty hand, which fires no interaction.
		if (isActiveFor(player) && player.getInventory().getHeldItemSlot() == 0) toggle(player, Cause.ITEM);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onSwapHands(PlayerSwapHandItemsEvent event) {
		Player player = event.getPlayer();
		ActiveBar bar = ACTIVE_BARS.get(player.getUniqueId());

		if (bar != null) {
			if (bar.spell != this) return;

			event.setCancelled(true);
			if (toggleWithSwapHands) toggle(player, Cause.SWAP_HANDS);
			else scheduleRefresh(player);

			return;
		}

		if (!toggleWithSwapHands || !knowsSpell(player)) return;

		event.setCancelled(true);
		toggle(player, Cause.SWAP_HANDS);
	}

	// Events that would use the hidden items

	@EventHandler(priority = EventPriority.LOW)
	public void onAttack(PrePlayerAttackEntityEvent event) {
		if (isActiveFor(event.getPlayer())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onInteractEntity(PlayerInteractEntityEvent event) {
		if (isActiveFor(event.getPlayer())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onBlockDamage(BlockDamageEvent event) {
		if (isActiveFor(event.getPlayer())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onBlockBreak(BlockBreakEvent event) {
		// A spell cast from the bar, asking whether it may break the block.
		if (event instanceof ISpellEngineCompatEvent) return;
		if (isActiveFor(event.getPlayer())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onBlockPlace(BlockPlaceEvent event) {
		if (event instanceof ISpellEngineCompatEvent) return;
		if (isActiveFor(event.getPlayer())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onDrop(PlayerDropItemEvent event) {
		Player player = event.getPlayer();
		if (!isActiveFor(player)) return;

		event.setCancelled(true);
		scheduleRefresh(player);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onPickItem(PlayerPickItemEvent event) {
		Player player = event.getPlayer();
		if (!isActiveFor(player)) return;

		event.setCancelled(true);
		scheduleRefresh(player);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onInventoryClick(InventoryClickEvent event) {
		if (!(event.getWhoClicked() instanceof Player player) || !isActiveFor(player)) return;

		if (touchesHotbar(event)) event.setCancelled(true);
		// A click, even cancelled, may send the real items back.
		scheduleRefresh(player);
	}

	private static boolean touchesHotbar(InventoryClickEvent event) {
		// A creative client sets slots itself, with the fake items it shows.
		if (event instanceof InventoryCreativeEvent) return true;
		if (event.getHotbarButton() != -1) return true;

		InventoryAction action = event.getAction();
		if (action == InventoryAction.MOVE_TO_OTHER_INVENTORY || action == InventoryAction.COLLECT_TO_CURSOR || action == InventoryAction.HOTBAR_SWAP)
			return true;

		return event.getClickedInventory() instanceof PlayerInventory && event.getSlot() < BAR_SIZE;
	}

	@EventHandler(priority = EventPriority.LOW)
	public void onInventoryDrag(InventoryDragEvent event) {
		if (!(event.getWhoClicked() instanceof Player player) || !isActiveFor(player)) return;

		InventoryView view = event.getView();
		for (int rawSlot : event.getRawSlots()) {
			if (view.getInventory(rawSlot) instanceof PlayerInventory && view.convertSlot(rawSlot) < BAR_SIZE) {
				event.setCancelled(true);
				break;
			}
		}

		scheduleRefresh(player);
	}

	// Events after which the server sends the real items again

	@EventHandler(priority = EventPriority.MONITOR)
	public void onInventoryClose(InventoryCloseEvent event) {
		if (event.getPlayer() instanceof Player player && isActiveFor(player)) scheduleRefresh(player);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onPickup(EntityPickupItemEvent event) {
		if (event.getEntity() instanceof Player player && isActiveFor(player)) scheduleRefresh(player);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onRespawn(PlayerRespawnEvent event) {
		if (isActiveFor(event.getPlayer())) scheduleRefresh(event.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onWorldChange(PlayerChangedWorldEvent event) {
		if (isActiveFor(event.getPlayer())) scheduleRefresh(event.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onGameModeChange(PlayerGameModeChangeEvent event) {
		if (isActiveFor(event.getPlayer())) scheduleRefresh(event.getPlayer());
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		UUID uuid = event.getPlayer().getUniqueId();

		ActiveBar bar = ACTIVE_BARS.get(uuid);
		if (bar != null && bar.spell == this) {
			ACTIVE_BARS.remove(uuid);
			clearOverride(event.getPlayer());
		}

		RECENT_TOGGLES.remove(uuid);
		pendingRefreshes.remove(uuid);
		assignments.remove(uuid);
	}

	private ItemStack createItem(String key, String def) {
		MagicItem magicItem = isConfigSection(key) ?
			MagicItems.getMagicItemFromSection(getConfigSection(key)) :
			MagicItems.getMagicItemFromString(getConfigString(key, def));

		ItemStack item = magicItem == null ? null : magicItem.getItemStack();
		if (item == null || item.getType().isAir()) return null;

		return item.clone();
	}

	private record ActiveBar(SpellBarSpell spell, int previousSlot) {
	}

	private class BarMenu implements InventoryHolder {

		private final Player player;
		private final Inventory inventory;

		private List<Spell> spells;
		private Spell selected;
		private int page;

		private BarMenu(Player player) {
			this.player = player;
			inventory = Bukkit.createInventory(this, MENU_SIZE, menuTitle);
		}

		@Override
		@NotNull
		public Inventory getInventory() {
			return inventory;
		}

		private SpellBarSpell getSpell() {
			return SpellBarSpell.this;
		}

		private void render() {
			spells = getMenuSpells(player);
			int pages = Math.max(1, (spells.size() + PAGE_SIZE - 1) / PAGE_SIZE);
			page = Math.min(page, pages - 1);

			inventory.clear();

			for (int index = 0; index < PAGE_SIZE; index++) {
				int spellIndex = page * PAGE_SIZE + index;
				if (spellIndex >= spells.size()) break;

				Spell spell = spells.get(spellIndex);
				ItemStack icon = withLore(getIcon(spell), spell == selected ? strMenuSelected : strMenuSelect);
				if (spell == selected) icon.editMeta(meta -> meta.setEnchantmentGlintOverride(true));

				inventory.setItem(index, icon);
			}

			for (int slot = PAGE_SIZE; slot < BAR_ROW_START; slot++) {
				if (separatorItem != null) inventory.setItem(slot, separatorItem);
			}
			if (page > 0) inventory.setItem(PREVIOUS_PAGE_SLOT, named(Material.ARROW, strMenuPreviousPage));
			if (page < pages - 1) inventory.setItem(NEXT_PAGE_SLOT, named(Material.ARROW, strMenuNextPage));

			if (menuToggleItem) inventory.setItem(BAR_ROW_START, withLore(toggleItem, strMenuGetToggleItem));
			else if (separatorItem != null) inventory.setItem(BAR_ROW_START, separatorItem);
			for (int slot = 1; slot < BAR_SIZE; slot++) {
				Spell spell = getAssignedSpell(player, slot);
				ItemStack item = spell == null ? named(Material.LIGHT_GRAY_STAINED_GLASS_PANE, strMenuEmptySlot) : getIcon(spell);
				inventory.setItem(BAR_ROW_START + slot, withLore(item, strMenuAssign, spell == null ? null : strMenuClear));
			}
		}

		private void click(int slot, boolean rightClick) {
			if (slot < PAGE_SIZE) {
				int spellIndex = page * PAGE_SIZE + slot;
				if (spellIndex >= spells.size()) return;

				Spell spell = spells.get(spellIndex);
				selected = spell == selected ? null : spell;
			} else if (slot == PREVIOUS_PAGE_SLOT) {
				if (page > 0) page--;
			} else if (slot == NEXT_PAGE_SLOT) {
				page++;
			} else if (slot == BAR_ROW_START) {
				if (menuToggleItem) giveToggleItem();
				return;
			} else if (slot > BAR_ROW_START) {
				int barSlot = slot - BAR_ROW_START;

				if (rightClick) setAssignedSpell(player, barSlot, null);
				else if (selected != null) {
					setAssignedSpell(player, barSlot, selected);
					selected = null;
				} else return;
			} else return;

			render();
		}

		private void giveToggleItem() {
			if (isToggleItem(player.getItemOnCursor())) return;
			for (ItemStack item : player.getInventory().getContents()) {
				if (isToggleItem(item)) return;
			}

			player.getInventory().addItem(getToggleItem()).values()
				.forEach(leftover -> player.getWorld().dropItem(player.getLocation(), leftover));
		}

	}

}
