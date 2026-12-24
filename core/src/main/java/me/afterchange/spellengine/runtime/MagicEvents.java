package me.afterchange.spellengine.runtime;

import java.util.Set;
import java.util.logging.Level;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.Sets;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.EventExecutor;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.config.OverridePriority;

/**
 * Registers the event listeners of SpellEngine and of its addons: each handler is measured by the profiler, and its
 * exceptions go to the {@link ErrorReporter}. They are unregistered when SpellEngine unloads.
 */
public final class MagicEvents {

	private MagicEvents() {
	}

	public static void register(final Listener listener) {
		register(listener, EventPriority.NORMAL);
	}

	/**
	 * Registers the event handlers of a listener.
	 * @param listener the listener
	 * @param customPriority the priority of its handlers marked with {@link OverridePriority}
	 */
	public static void register(final Listener listener, EventPriority customPriority) {
		if (DryRun.isRunning()) return;

		SpellEngine plugin = SpellEngine.getInstance();
		Profiler profiler = plugin.getProfiler();

		if (customPriority == null) customPriority = EventPriority.NORMAL;
		Class<?> listenerClass = listener.getClass();

		Set<Method> methods;
		try {
			methods = Sets.union(
				Set.of(listenerClass.getMethods()),
				Set.of(listenerClass.getDeclaredMethods())
			);
		} catch (NoClassDefFoundError e) {
			MagicLog.debugException(e);
			return;
		}

		MethodHandles.Lookup lookup;
		try {
			lookup = MethodHandles.privateLookupIn(listenerClass, MethodHandles.lookup());
		} catch (IllegalAccessException e) {
			MagicLog.debugException(e);
			return;
		}

		for (final Method method : methods) {
			final EventHandler handler = method.getAnnotation(EventHandler.class);
			if (handler == null) continue;
			EventPriority priority = handler.priority();

			if (method.getAnnotation(OverridePriority.class) != null) priority = customPriority;

			final Class<?>[] paramTypes = method.getParameterTypes();
			if (paramTypes.length != 1 || !Event.class.isAssignableFrom(paramTypes[0])) {
				MagicLog.log(Level.SEVERE, "Wrong method arguments used for event type registered");
				continue;
			}

			final Class<? extends Event> eventClass = paramTypes[0].asSubclass(Event.class);
			final MethodHandle methodHandle;
			try {
				MethodHandle handle = lookup.unreflect(method);
				if (!Modifier.isStatic(method.getModifiers())) handle = handle.bindTo(listener);
				methodHandle = handle.asType(MethodType.methodType(void.class, Event.class));
			} catch (IllegalAccessException e) {
				MagicLog.log(Level.SEVERE, "Failed to create method handle for " + method.getName() + ": " + e.getMessage());
				continue;
			}

			EventExecutor executor = new EventExecutor() {
				// Built even when profiling is off: it can be started later with /se profile start.
				final String eventKey = "Event:" + listenerClass.getName().replace("me.afterchange.spellengine.", "") + '.' + method.getName() + '(' + eventClass.getSimpleName() + ')';

				@Override
				public void execute(@NotNull Listener listener, @NotNull Event event) {
					try {
						if (!eventClass.isAssignableFrom(event.getClass())) return;
						long start = System.nanoTime();
						methodHandle.invokeExact(event);
						profiler.add(eventKey, System.nanoTime() - start);
					} catch (Throwable ex) {
						if (ex instanceof Error e) throw e;
						ErrorReporter.report(ex instanceof Exception exception ? exception : new RuntimeException(ex));
					}
				}
			};
			Bukkit.getPluginManager().registerEvent(eventClass, listener, priority, executor, plugin, handler.ignoreCancelled());
		}
	}

}
