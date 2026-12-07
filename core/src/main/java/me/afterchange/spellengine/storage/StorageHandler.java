package me.afterchange.spellengine.storage;

import java.util.UUID;
import java.util.function.BooleanSupplier;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;

/**
 * Loads and saves player spellbooks.
 * <p>
 * Every method is called on the main thread. A handler that does slow I/O (such as a database)
 * should override {@link #load(Spellbook, BooleanSupplier, Runnable)} and {@link #save(Spellbook)}
 * to do that work on another thread, and wait for it in {@link #disable()}.
 */
public abstract class StorageHandler {

	protected SpellEngine plugin;

	public StorageHandler(SpellEngine plugin) {
		this.plugin = plugin;
	}

	public abstract void initialize();

	/**
	 * Loads the stored spells into the spellbook, before returning.
	 */
	public abstract void load(Spellbook spellbook);

	/**
	 * Loads the stored spells into the spellbook, then runs {@code onLoaded}, both on the main thread.
	 * <p>
	 * The default loads at once through {@link #load(Spellbook)}. A handler that loads later must check
	 * {@code stillWanted} on the main thread first, and do nothing if it returns {@code false}
	 * (the player left, or the spellbook was reloaded in the meantime). If loading fails, it must not
	 * run {@code onLoaded}: the spellbook then stays unloaded and is never saved over the stored data.
	 *
	 * @param spellbook   the spellbook to fill
	 * @param stillWanted whether the result is still wanted
	 * @param onLoaded    what to run once the spells are in the spellbook
	 */
	public void load(Spellbook spellbook, BooleanSupplier stillWanted, Runnable onLoaded) {
		load(spellbook);
		onLoaded.run();
	}

	/**
	 * Called off the main thread while a player logs in, before the player joins: a handler that reads
	 * slowly can read the spellbook now, so {@link #load} finds it ready. The default does nothing.
	 */
	public void preload(UUID uuid, String playerName) {
	}

	public abstract void save(Spellbook spellbook);

	/**
	 * Saves the spells added to a spellbook dropped before its stored spells were in, keeping the stored ones.
	 * The default does nothing: {@link #load(Spellbook, BooleanSupplier, Runnable)} loads at once.
	 */
	public void saveAddedBeforeLoad(Spellbook spellbook) {
	}

	/**
	 * Stops the handler. Any save still pending must be written before this returns.
	 */
	public abstract void disable();

}
