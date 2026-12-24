package me.afterchange.spellengine.util;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import me.afterchange.spellengine.runtime.DryRun;

/**
 * One object shared by every spell of a class, such as a listener or a monitor: the first spell that needs it
 * creates it, and it is disposed of when the last one turns off.
 * <p>
 * Each spell calls {@link #acquire()} once (in its constructor or {@code initialize()}) and {@link #release()} once
 * (in {@code turnOff()}). Turning one spell off therefore leaves the object to the others. Unloading SpellEngine
 * closes every shared resource with {@link #closeAll()}, even one a spell did not release.
 * <p>
 * Used on the main thread only.
 *
 * @param <T> the shared object
 */
public final class SharedResource<T> {

	private static final List<SharedResource<?>> RESOURCES = new ArrayList<>();

	private final Consumer<T> dispose;

	private T value;
	private int users;

	/**
	 * @param dispose disposes of the object (unregisters a listener, stops a task...), when the last spell releases it
	 */
	public SharedResource(@NotNull Consumer<T> dispose) {
		this.dispose = dispose;
		RESOURCES.add(this);
	}

	/**
	 * @param create creates the object, if this is its first user (spells often share an inner class instance).
	 *               It may return {@code null} when the object is not available, to be tried again by the next user.
	 * @return the shared object, or {@code null} if it could not be created, or during a {@link DryRun}
	 */
	public @Nullable T acquire(@NotNull Supplier<T> create) {
		if (DryRun.isRunning()) return null;
		if (users++ == 0 || value == null) value = create.get();
		return value;
	}

	/**
	 * Gives the object up. The last user disposes of it.
	 */
	public void release() {
		if (users <= 0) return;
		if (--users == 0) close();
	}

	/**
	 * @return the shared object, or {@code null} while no spell uses it
	 */
	public @Nullable T get() {
		return value;
	}

	private void close() {
		T current = value;
		value = null;
		users = 0;
		if (current != null) dispose.accept(current);
	}

	/**
	 * Disposes of every shared object, used or not: called when SpellEngine unloads.
	 */
	public static void closeAll() {
		for (SharedResource<?> resource : RESOURCES) resource.close();
	}

}
