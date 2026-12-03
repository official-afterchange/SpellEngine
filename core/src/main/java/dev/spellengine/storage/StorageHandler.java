package dev.spellengine.storage;

import dev.spellengine.Spellbook;
import dev.spellengine.SpellEngine;

public abstract class StorageHandler {

	protected SpellEngine plugin;

	public StorageHandler(SpellEngine plugin) {
		this.plugin = plugin;
	}

	public abstract void initialize();

	public abstract void load(Spellbook spellbook);

	public abstract void save(Spellbook spellbook);

	public abstract void disable();

}
