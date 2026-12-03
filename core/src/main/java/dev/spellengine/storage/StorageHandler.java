package dev.spellengine.storage;

import dev.spellengine.Spellbook;
import dev.spellengine.MagicSpells;

public abstract class StorageHandler {

	protected MagicSpells plugin;

	public StorageHandler(MagicSpells plugin) {
		this.plugin = plugin;
	}

	public abstract void initialize();

	public abstract void load(Spellbook spellbook);

	public abstract void save(Spellbook spellbook);

	public abstract void disable();

}
