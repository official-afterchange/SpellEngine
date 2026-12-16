package me.afterchange.spellengine;

import java.util.*;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.inventory.ItemStack;

import me.afterchange.spellengine.util.text.MessageUtil;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.spells.BuffSpell;
import me.afterchange.spellengine.util.compat.EventUtil;
import me.afterchange.spellengine.events.SpellSelectionChangeEvent;
import me.afterchange.spellengine.events.SpellSelectionChangedEvent;
import me.afterchange.spellengine.util.entity.PlayerUtil;
import me.afterchange.spellengine.runtime.MagicLog;

public class Spellbook {

	private Player player;
	private String playerName;
	private String uniqueId;

	private final Set<Spell> spells = new HashSet<>() {

		@Override
		public boolean remove(Object o) {
			boolean ret = super.remove(o);
			if (o instanceof Spell spell) spell.unloadPlayerEffectTracker(player);
			return ret;
		}

		@Override
		public boolean add(Spell s) {
			if (s == null) throw new NullPointerException("Spell cant be null here");
			boolean ret = super.add(s);
			// A known spell keeps its tracker: a new one would lose its running effects, which could no longer be cancelled.
			if (ret) s.initializePlayerEffectTracker(player);
			return ret;
		}

		@Override
		public void clear() {
			for (Spell s : this) {
				s.unloadPlayerEffectTracker(player);
			}
			super.clear();
		}

	};

	private final Set<String> cantLearn = new HashSet<>();

	private final Map<CastItem, List<Spell>> itemSpells = new HashMap<>();
	private final Map<CastItem, Integer> activeSpells = new HashMap<>();
	private final Map<Spell, Set<CastItem>> customBindings = new HashMap<>();
	private final Map<Plugin, Set<Spell>> temporarySpells = new HashMap<>();

	// Whether the stored spells are in this spellbook. Until then it is not saved, so it cannot overwrite them.
	private boolean loaded;
	// Increased by each load, so a slow load that finishes after a newer one, or after destroy(), is ignored.
	private int loadGeneration;
	// Set when save() is called before the stored spells are in: the spellbook is saved once they are.
	private boolean saveWhenLoaded;

	// The services of the load this spellbook belongs to.
	private final SpellEngineServices services;

	public Spellbook(SpellEngineServices services, Player player) {
		this.services = services;
		this.player = player;
		playerName = player.getName();
		uniqueId = PlayerUtil.getUniqueId(player);

		MagicLog.debug(1, "Loading player spell list: " + playerName);
		load();
	}

	public void destroy() {
		// Spells learned while the stored ones were loading would be lost: add them to the stored ones.
		if (!loaded && saveWhenLoaded && player != null) services.getStorageHandler().saveAddedBeforeLoad(this);

		loaded = false;
		saveWhenLoaded = false;
		loadGeneration++;

		spells.clear();
		cantLearn.clear();
		itemSpells.clear();
		activeSpells.clear();
		customBindings.clear();
		temporarySpells.clear();

		player = null;
		playerName = null;
	}

	public void load() {
		MagicLog.debug("  Loading data for player '" + player.getName() + "'...");
		loadFromStorage(this::finishLoad);
	}

	/**
	 * Loads the stored spells, then runs {@code onLoaded} on the main thread: at once, or later if the storage
	 * reads off the main thread. The result is dropped if the spellbook is reloaded or destroyed in the meantime.
	 */
	private void loadFromStorage(Runnable onLoaded) {
		loaded = false;
		int generation = ++loadGeneration;

		services.getStorageHandler().load(this, () -> generation == loadGeneration && isCurrent(), () -> {
			loaded = true;
			onLoaded.run();

			if (saveWhenLoaded) save();
		});
	}

	// A plugin reload replaces every spellbook without destroying the old ones.
	private boolean isCurrent() {
		if (player == null) return false;
		Map<UUID, Spellbook> spellbooks = services.getSpellbooks();
		return spellbooks != null && spellbooks.get(player.getUniqueId()) == this;
	}

	private void finishLoad() {
		// Lend all spells to ops, or if ignoring grant perms: they are not saved, so a player who loses op loses them
		if ((services.getSettings().ignoreGrantPerms() && services.getSettings().ignoreGrantPermsFakeValue()) || (player.isOp() && services.getSettings().grantOpsAllSpells())) {
			MagicLog.debug("  ...is Op, lending all spells...");
			for (Spell spell : services.getSpellRegistry().getSpellsOrdered()) {
				if (spell.isHelperSpell()) continue;
				if (!spells.contains(spell)) addTemporarySpell(spell, SpellEngine.getInstance());
			}
		}

		// Add spells granted by permissions
		if (!services.getSettings().ignoreGrantPerms()) addGrantedSpells();
		removeUngrantedSpells();

		// Sort spells or pre-select if just one
		for (CastItem i : itemSpells.keySet()) {
			List<Spell> spells = itemSpells.get(i);
			if (spells.size() == 1 && !services.getSettings().canCycleToNoSpell()) activeSpells.put(i, 0);
			else Collections.sort(spells);
		}

		MagicLog.debug("  ...done");
	}

	/**
	 * Saves the spellbook. While its stored spells are not loaded yet, the save waits until they are
	 * (spells added in the meantime are kept, together with the stored ones).
	 */
	public void save() {
		if (!loaded) {
			MagicLog.debug(1, "The spellbook of '" + playerName + "' will be saved once it is loaded.");
			saveWhenLoaded = true;
			return;
		}

		saveWhenLoaded = false;
		services.getStorageHandler().save(this);
	}

	public void reload() {
		MagicLog.debug(1, "Reloading data for player '" + playerName + "'...");
		removeAllSpells();
		// Granted and lent spells are not all stored: add them again, as on join.
		loadFromStorage(() -> {
			finishLoad();
			MagicLog.debug(1, "...done reloading data for player '" + playerName + "'.");
		});
	}

	/**
	 * @return whether the stored spells are in this spellbook
	 */
	public boolean isLoaded() {
		return loaded;
	}

	public void addGrantedSpells() {
		MagicLog.debug( "  Adding granted spells...");
		boolean added = false;
		for (Spell spell : services.getSpellRegistry().getSpellsOrdered()) {
			MagicLog.debug(3, "    ...checking spell '" + spell.getInternalName() + "'...");
			if (spell.isHelperSpell()) continue;
			if (hasSpell(spell, false)) continue;
			if (spell.isAlwaysGranted() || Perm.GRANT.has(player, spell)) {
				addSpell(spell);
				added = true;
			}
		}
		if (added) save();
	}

	/**
	 * With {@code remove-ungranted-spells}, removes the spells whose grant permission the player lost.
	 */
	public void removeUngrantedSpells() {
		if (!services.getSettings().removeUngrantedSpells()) return;

		boolean removed = false;
		for (Spell spell : new ArrayList<>(spells)) {
			if (isStillGranted(spell)) continue;

			MagicLog.debug("Removing spell '" + spell.getInternalName() + "' from player '" + player.getName() + "': its grant permission is gone.");
			removeSpell(spell);
			removed = true;
		}
		if (removed) save();
	}

	private boolean isStillGranted(Spell spell) {
		if (!services.getSettings().removeUngrantedSpells()) return true;
		if (spell.isHelperSpell() || spell.isAlwaysGranted() || isTemporary(spell)) return true;
		return Perm.GRANT.has(player, spell);
	}

	public boolean canLearn(Spell spell) {
		if (spell.isHelperSpell()) {
			MagicLog.debug("Cannot learn spell '" + spell.getName() + "' because it is a helper spell.");
			return false;
		}

		if (cantLearn.contains(spell.getInternalName().toLowerCase())) {
			MagicLog.debug("Cannot learn spell '" + spell.getName() + "' because another spell precludes it.");
			return false;
		}

		if (spell.getPrerequisites() != null) {
			for (String spellName : spell.getPrerequisites()) {
				Spell sp = services.getSpellRegistry().getByInternalName(spellName);
				if (sp == null || !hasSpell(sp)) {
					MagicLog.debug("Cannot learn " + spell.getName() + " because the prerequisite of " + spellName + " has not been satisfied.");
					return false;
				}
			}
		}

		MagicLog.debug("Checking learn permissions for player '" + player.getName() + "'.");
		return Perm.LEARN.has(player, spell);
	}

	public boolean canCast(Spell spell) {
		if (spell.isHelperSpell()) return true;
		return services.getSettings().hasCastPermsIgnored() || Perm.CAST.has(player, spell);
	}

	public boolean canTeach(Spell spell) {
		if (spell.isHelperSpell()) return false;
		return Perm.TEACH.has(player, spell);
	}

	public boolean hasAdvancedPerm(String spell) {
		return player.hasPermission(Perm.ADVANCED.getNode() + spell);
	}

	public void addSpell(Spell spell) {
		addSpell(spell, (CastItem[]) null);
	}

	public void addSpell(Spell spell, CastItem castItem) {
		addSpell(spell, new CastItem[] {castItem});
	}

	public void addSpell(Spell spell, CastItem[] castItems) {
		if (spell == null) return;
		MagicLog.debug(3, "    Added spell '" + spell.getInternalName() + "'.");
		spells.add(spell);

		// Add cast items
		CastItem[] items = spell.getCastItems();
		if (castItems != null && castItems.length > 0) {
			items = castItems;
			Set<CastItem> set = new HashSet<>();
			for (CastItem item : items) {
				if (item == null) continue;
				set.add(item);
			}
			customBindings.put(spell, set);
		} else if (services.getSettings().ignoreDefaultBindings()) return;

		for (CastItem item : items) {
			MagicLog.debug(3, "        Cast item: " + item + (castItems != null ? " (custom)" : " (default)"));
			if (item == null) continue;
			List<Spell> temp = itemSpells.get(item);
			if (temp != null) {
				temp.add(spell);
				continue;
			}
			temp = new ArrayList<>();
			temp.add(spell);
			itemSpells.put(item, temp);
			activeSpells.put(item, services.getSettings().canCycleToNoSpell() ? -1 : 0);
		}

		// Remove any spells that this spell replaces
		if (spell.getReplaces() != null) {
			for (String spellName : spell.getReplaces()) {
				Spell sp = services.getSpellRegistry().getByInternalName(spellName);
				if (sp == null) continue;
				MagicLog.debug(3, "        Removing replaced spell '" + sp.getInternalName() + "'.");
				removeSpell(sp);
			}
		}
		// Prevent learning of spells this spell precludes
		if (spell.getPrecludes() != null) {
			for (String s : spell.getPrecludes()) {
				cantLearn.add(s.toLowerCase());
			}
		}
	}

	public void removeSpell(Spell spell) {
		if (spell instanceof BuffSpell buffSpell) buffSpell.turnOff(player);
		CastItem[] items = spell.getCastItems();
		if (customBindings.containsKey(spell)) items = customBindings.remove(spell).toArray(new CastItem[]{});
		for (CastItem item : items) {
			if (item == null) continue;
			List<Spell> temp = itemSpells.get(item);
			if (temp == null) continue;
			temp.remove(spell);
			if (temp.isEmpty()) {
				itemSpells.remove(item);
				activeSpells.remove(item);
				continue;
			}
			activeSpells.put(item, -1);
		}
		spells.remove(spell);
		// Learned again later, it must be saved.
		temporarySpells.values().forEach(temps -> temps.remove(spell));
	}

	public boolean hasSpell(Spell spell) {
		return hasSpell(spell, true);
	}

	public boolean hasSpell(Spell spell, boolean checkGranted) {
		if (services.getSettings().ignoreGrantPerms() && services.getSettings().ignoreGrantPermsFakeValue()) return true;
		if (spells.contains(spell)) {
			if (isStillGranted(spell)) return true;

			MagicLog.debug("Removing spell '" + spell.getInternalName() + "' from player '" + player.getName() + "': its grant permission is gone.");
			removeSpell(spell);
			save();
		}

		if (checkGranted && !services.getSettings().ignoreGrantPerms() && Perm.GRANT.has(player, spell)) {
			MagicLog.debug("Adding granted spell '" + spell.getName() + "' for player '" + player.getName() + "'.");
			addSpell(spell);
			return true;
		}
		return services.getSettings().areTempGrantPermsEnabled() && Perm.TEMPGRANT.has(player, spell);
	}

	protected CastItem getCastItemForCycling(ItemStack item) {
		CastItem castItem;
		if (item != null) castItem = new CastItem(item);
		else castItem = new CastItem(new ItemStack(Material.AIR));

		List<Spell> spells = itemSpells.get(castItem);
		if (spells != null && (spells.size() > 1 || (spells.size() == 1 && services.getSettings().canCycleToNoSpell()))) return castItem;
		return null;
	}

	public Spell nextSpell(ItemStack item) {
		CastItem castItem = getCastItemForCycling(item);
		if (castItem != null) return nextSpell(castItem);
		return null;
	}

	protected Spell nextSpell(CastItem castItem) {
		Integer i = activeSpells.get(castItem); // Get the index of the active spell for the cast item
		if (i == null) return null;
		List<Spell> spells = itemSpells.get(castItem); // Get all the spells for the cast item
		if (!(spells.size() > 1 || i.equals(-1) || services.getSettings().canCycleToNoSpell() || services.getSettings().showMessageOnCycle())) return null;
		int count = 0;
		SpellSelectionChangeEvent event;
		while (count++ < spells.size()) {
			i++;
			if (i >= spells.size()) {
				if (services.getSettings().canCycleToNoSpell()) {
					event = new SpellSelectionChangeEvent(null, player, castItem, this);
					EventUtil.call(event);
					if (event.isCancelled()) return null;

					activeSpells.put(castItem, -1);
					EventUtil.call(new SpellSelectionChangedEvent(null, player, castItem, this));
					MessageUtil.sendMessage(services.getSettings().getSpellChangeEmptyMessage(), player, SpellEngine.NULL_ARGS);
					return null;
				} else {
					i = 0;
				}
			}
			if (!services.getSettings().cycleToCastableSpells() || canCast(spells.get(i))) {
				event = new SpellSelectionChangeEvent(spells.get(i), player, castItem, this);
				EventUtil.call(event);
				if (event.isCancelled()) return null;

				activeSpells.put(castItem, i);
				EventUtil.call(new SpellSelectionChangedEvent(spells.get(i), player, castItem, this));
				return spells.get(i);
			}
		}
		return null;
	}

	public Spell prevSpell(ItemStack item) {
		CastItem castItem = getCastItemForCycling(item);
		if (castItem != null) return prevSpell(castItem);
		return null;
	}

	protected Spell prevSpell(CastItem castItem) {
		Integer i = activeSpells.get(castItem); // Get the index of the active spell for the cast item
		if (i == null) return null;

		List<Spell> spells = itemSpells.get(castItem); // Get all the spells for the cast item
		if (spells.size() > 1 || i.equals(-1) || services.getSettings().canCycleToNoSpell()) {
			int count = 0;
			SpellSelectionChangeEvent event;
			while (count++ < spells.size()) {
				i--;
				if (i < 0) {
					if (services.getSettings().canCycleToNoSpell() && i == -1) {
						event = new SpellSelectionChangeEvent(null, player, castItem, this);
						EventUtil.call(event);
						if (event.isCancelled()) return null;

						activeSpells.put(castItem, -1);
						EventUtil.call(new SpellSelectionChangedEvent(null, player, castItem, this));
						MessageUtil.sendMessage(services.getSettings().getSpellChangeEmptyMessage(), player, SpellEngine.NULL_ARGS);
						return null;
					} else {
						i = spells.size() - 1;
					}
				}
				if (!services.getSettings().cycleToCastableSpells() || canCast(spells.get(i))) {
					event = new SpellSelectionChangeEvent(spells.get(i), player, castItem, this);
					EventUtil.call(event);
					if (event.isCancelled()) return null;

					activeSpells.put(castItem, i);
					EventUtil.call(new SpellSelectionChangedEvent(spells.get(i), player, castItem, this));
					return spells.get(i);
				}
			}
			return null;
		}
		return null;
	}

	public Spell getActiveSpell(ItemStack item) {
		CastItem castItem = new CastItem(item);
		return getActiveSpell(castItem);
	}

	public Spell getActiveSpell(CastItem castItem) {
		Integer i = activeSpells.get(castItem);
		if (i != null && i != -1) return itemSpells.get(castItem).get(i);
		return null;
	}

	public void addTemporarySpell(Spell spell, Plugin plugin) {
		if (hasSpell(spell)) return;
		addSpell(spell);
		Set<Spell> temps = temporarySpells.computeIfAbsent(plugin, pl -> new HashSet<>());
		temps.add(spell);
	}

	public void removeTemporarySpells(Plugin plugin) {
		Set<Spell> temps = temporarySpells.remove(plugin);
		if (temps == null) return;
		for (Spell spell : temps) {
			removeSpell(spell);
		}
	}

	public boolean isTemporary(Spell spell) {
		for (Set<Spell> temps : temporarySpells.values()) {
			if (temps.contains(spell)) return true;
		}
		return false;
	}

	public void addCastItem(Spell spell, CastItem castItem) {
		// Add to custom bindings
		Set<CastItem> bindings = customBindings.computeIfAbsent(spell, s -> new HashSet<>());
		bindings.add(castItem);

		// Add to item bindings
		List<Spell> bindList = itemSpells.get(castItem);
		if (bindList == null) {
			bindList = new ArrayList<>();
			itemSpells.put(castItem, bindList);
			activeSpells.put(castItem, services.getSettings().canCycleToNoSpell() ? -1 : 0);
		}
		bindList.add(spell);
	}

	public boolean removeCastItem(Spell spell, CastItem castItem) {
		boolean removed = false;

		// Remove from custom bindings
		Set<CastItem> bindings = customBindings.get(spell);
		if (bindings != null) {
			removed = bindings.remove(castItem);
			if (bindings.isEmpty()) bindings.add(new CastItem());
		}

		// Remove from active bindings
		List<Spell> bindList = itemSpells.get(castItem);
		if (bindList != null) {
			removed = bindList.remove(spell) || removed;
			if (bindList.isEmpty()) {
				itemSpells.remove(castItem);
				activeSpells.remove(castItem);
			} else activeSpells.put(castItem, -1);
		}

		return removed;
	}

	public void removeAllCustomBindings() {
		customBindings.clear();
		save();
		reload();
	}

	public void removeAllSpells() {
		for (Spell spell : spells) {
			if (!(spell instanceof BuffSpell buffSpell)) continue;
			buffSpell.turnOff(player);
		}

		spells.clear();
		itemSpells.clear();
		activeSpells.clear();
		customBindings.clear();
		temporarySpells.clear();
	}

	/**
	 * Removes every spell, except the {@code always-granted} ones: every player is meant to know them.
	 */
	public void forgetAllSpells() {
		for (Spell spell : new ArrayList<>(spells)) {
			if (spell.isAlwaysGranted()) continue;
			removeSpell(spell);
		}
	}

	public Player getPlayer() {
		return player;
	}

	public Set<Spell> getSpells() {
		return spells;
	}

	public Set<String> getCantLearn() {
		return cantLearn;
	}

	public Map<CastItem, List<Spell>> getItemSpells() {
		return itemSpells;
	}

	public Map<CastItem, Integer> getActiveSpells() {
		return activeSpells;
	}

	public Map<Spell, Set<CastItem>> getCustomBindings() {
		return customBindings;
	}

	public Map<Plugin, Set<Spell>> getTemporarySpells() {
		return temporarySpells;
	}

	@Override
	public String toString() {
		return "Spellbook:[playerName=" + playerName
				+ ",uniqueId=" + uniqueId
				+ ",spells=" + spells
				+ ",itemSpells=" + itemSpells
				+ ",activeSpells=" + activeSpells
				+ ",customBindings=" + customBindings
				+ ",temporarySpells=" + temporarySpells
				+ ",cantLearn=" + cantLearn
				+ ']';
	}

}
