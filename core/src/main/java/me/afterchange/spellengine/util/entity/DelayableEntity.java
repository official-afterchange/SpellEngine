package me.afterchange.spellengine.util.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.papermc.paper.math.Rotations;

import java.util.function.Function;
import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CancellationException;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ArmorStand;

import me.afterchange.spellengine.runtime.MagicScheduler;
import me.afterchange.spellengine.runtime.ErrorReporter;

/**
 * A wrapper class, which holds an {@link Entity} which may be immediately available, or delayed.
 */
public class DelayableEntity<E extends Entity> {

	private final CompletableFuture<E> future = new CompletableFuture<>();

	private Location spawnLocation;

	/**
	 * Operation to run when the {@link Entity} becomes available.
	 * @param consumer Consumer to run
	 * @see DelayableEntity#teleport(Location)
	 */
	public void accept(@NotNull Consumer<E> consumer) {
		future.thenAccept(consumer);
	}

	/**
	 * Teleport the {@link Entity}, if available, otherwise store its start location.
	 * @param location {@link Location} to teleport to.
	 * @see DelayableEntity#accept(Consumer)
	 */
	public void teleport(@NotNull Location location) {
		E entity = now();

		if (entity == null) {
			spawnLocation = location;
			return;
		}

		entity.teleportAsync(location);

		if (!(entity instanceof ArmorStand stand)) return;
		stand.setHeadRotations(Rotations.ZERO.withX(entity.getPitch()));
	}

	/**
	 * @return the {@link Entity}, or {@code null} while it is not spawned yet or if it failed to spawn
	 */
	@Nullable
	public E getEntity() {
		return now();
	}

	@Nullable
	private E now() {
		try {
			return future.getNow(null);
		} catch (CancellationException | CompletionException e) {
			return null;
		}
	}

	/**
	 * Remove the {@link Entity} or cancel its delayed spawning.
	 */
	public void remove() {
		E entity = now();
		if (entity != null) entity.remove();
		future.cancel(true);
	}

	/**
	 * Defer an {@link Entity}'s spawn with the provided delay. If {@link DelayableEntity#teleport(Location)}
	 * is called before the entity is present, its teleport location is overridden. If the {@code delay} is {@code <= 0},
	 * the underlying {@link CompletableFuture} is completed instantly.
	 * @param function Function, which spawns the {@link Entity} after the {@code delay}.
	 * @param location Initial {@link Location} to spawn the entity at.
	 * @param delay Delay in server ticks.
	 */
	public DelayableEntity(@NotNull Function<Location, E> function, @NotNull Location location, long delay) {
		spawnLocation = location;

		Runnable spawnEntity = () -> {
			try {
				future.complete(function.apply(spawnLocation));
			} catch (Exception e) {
				future.completeExceptionally(e);
			}
		};

		int taskId = -1;
		if (delay <= 0) spawnEntity.run();
		else taskId = MagicScheduler.runLater(spawnEntity, delay);

		int id = taskId;
		future.whenComplete((_, throwable) -> {
			if (future.isCancelled() && id != -1) MagicScheduler.cancel(id);
			if (throwable == null) return;
			ErrorReporter.report(new Exception("Delayed entity failed to spawn", throwable));
		});
	}

}
