package dev.spellengine.storage.types;

import dev.spellengine.Spellbook;
import dev.spellengine.SpellEngine;
import dev.spellengine.storage.Database;
import dev.spellengine.storage.StorageHandler;

public class DatabaseStorage extends StorageHandler {

	private final Database database;

	public DatabaseStorage(SpellEngine plugin, Database database) {
		super(plugin);
		this.database = database;
	}

	@Override
	public void initialize() {
		database.initialize();
	}

	@Override
	public void load(Spellbook spellbook) {
		database.load(spellbook);
		database.getConnection();
	}

	@Override
	public void save(Spellbook spellbook) {
		database.save(spellbook);
	}

	@Override
	public void disable() {
		database.disable();
	}

}
