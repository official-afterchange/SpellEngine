package me.afterchange.spellengine.storage;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;


import org.jetbrains.annotations.ApiStatus;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.storage.AsyncStorageHandler.StorageKey;
import me.afterchange.spellengine.storage.AsyncStorageHandler.ImportResult;

/**
 * Copies the spellbooks of another storage type into the storage in use ({@code /se storage migrate <type>}).
 * <p>
 * Spellbooks are merged: one the storage in use already has keeps its spells and gets the ones it lacks.
 * The other storage is only read, so its data stays as it was.
 */
@ApiStatus.Internal
public final class StorageMigration {

	private StorageMigration() {
	}

	/**
	 * Starts copying the spellbooks of {@code sourceType} into the storage in use. Call it on the main thread;
	 * the copy runs on the storage thread, and the result completes on the main thread.
	 *
	 * @param sourceType txt, sqlite or mysql, with its settings from general.yml
	 * @throws IllegalArgumentException if the type is invalid or already in use
	 * @throws IllegalStateException    if the storage in use is not one of SpellEngine's (set by another plugin)
	 */
	public static CompletableFuture<ImportResult> migrate(String sourceType) {
		String type = sourceType.toLowerCase();
		if (type.equals(SpellEngine.services().getStorageType()))
			throw new IllegalArgumentException("Spellbooks are already stored with '" + type + "'.");

		if (SpellEngine.services().getStorageType().equals("none"))
			throw new IllegalStateException("Spellbooks are not saved (storage type 'none'): there is nowhere to copy them.");

		if (!(SpellEngine.services().getStorageHandler() instanceof AsyncStorageHandler target))
			throw new IllegalStateException("The storage in use is provided by another plugin and cannot import spellbooks.");

		AsyncStorageHandler source = SpellEngine.services().createStorage(type);

		// Online players keep their spellbooks in memory: the imported spells are added there, then saved.
		Map<StorageKey, Spellbook> online = new HashMap<>();
		for (Spellbook spellbook : SpellEngine.services().getSpellbooks().values()) {
			if (!spellbook.isLoaded() || spellbook.getPlayer() == null) continue;

			StorageKey key = StorageKey.of(spellbook);
			online.put(new StorageKey(key.playerId(), key.world(), ""), spellbook);
		}

		SpellEngine plugin = SpellEngine.getInstance();
		Executor mainThread = MagicScheduler::run;

		return target.importFrom(source, online.keySet()).thenApplyAsync(result -> {
			result.online().forEach((key, data) -> {
				Spellbook spellbook = online.get(key);
				if (spellbook.getPlayer() == null || SpellEngine.services().getSpellbooks().get(spellbook.getPlayer().getUniqueId()) != spellbook) return;

				data.applyTo(spellbook);
				spellbook.save();
			});
			return result;
		}, mainThread);
	}

}
