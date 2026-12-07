package me.afterchange.spellengine.storage.types;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.StorageHandler;

/**
 * Keeps spellbooks in memory only: nothing is read or written. Players then have only the spells
 * that permissions, {@code always-granted} or op status give them, and spells learned in game
 * are lost when they leave or the plugin reloads.
 */
public class NoStorage extends StorageHandler {

	public NoStorage(SpellEngine plugin) {
		super(plugin);
	}

	@Override
	public void initialize() {
	}

	@Override
	public void load(Spellbook spellbook) {
	}

	@Override
	public void save(Spellbook spellbook) {
	}

	@Override
	public void disable() {
	}

}
