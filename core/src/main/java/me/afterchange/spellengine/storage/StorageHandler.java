package me.afterchange.spellengine.storage;

import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;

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
