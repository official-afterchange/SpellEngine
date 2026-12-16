package me.afterchange.spellengine.spells.passive;

import java.io.File;
import java.net.URL;

import java.util.Set;
import java.util.List;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockbukkit.mockbukkit.exception.UnimplementedOperationException;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spells.PassiveSpell;
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.util.managers.PassiveManager;
import me.afterchange.spellengine.spells.passive.util.PassiveListener;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every passive trigger is registered, can be created, and refuses bad values without throwing.
 */
class PassiveRegistryTest extends SpellEngineTestBase {

	private static final String PASSIVE_PACKAGE = "me.afterchange.spellengine.spells.passive";

	@Test
	void everyListenerClassIsRegistered() throws Exception {
		Set<String> registered = new TreeSet<>();
		for (Class<? extends PassiveListener> type : passiveManager().getListeners().values())
			registered.add(type.getName());

		Set<String> missing = new TreeSet<>();
		for (Class<?> type : listenerClasses()) {
			if (!registered.contains(type.getName())) missing.add(type.getSimpleName());
		}

		assertEquals(Set.of(), missing, "passive listeners not registered in PassiveManager");
	}

	@Test
	void everyRegisteredListenerCanBeCreated() {
		List<String> failed = new ArrayList<>();
		passiveManager().getListeners().forEach((name, type) -> {
			if (type.isAnnotationPresent(DependsOn.class)) return;
			if (passiveManager().getListenerByName(name) == null) failed.add(name);
		});

		assertEquals(List.of(), failed);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("listenerNames")
	void badValuesAreRefusedWithoutThrowing(String name) {
		loadSpells("""
			test-passive:
			    spell-class: ".PassiveSpell"
			    triggers: []
			""");
		PassiveSpell spell = spell("test-passive", PassiveSpell.class);

		for (String value : List.of("", " ", "%%%", "a:b:c:d", "-1", "notaspell", "1,2,x")) {
			PassiveListener listener = passiveManager().getListenerByName(name);
			if (listener == null || !listener.supportsStringFormat()) return;
			listener.setPassiveSpell(spell);

			assertDoesNotThrow(() -> {
				try {
					listener.initialize(value);
				} catch (UnimplementedOperationException ignored) {
					// A part of the server MockBukkit does not provide, not an error of the listener.
				}
			}, "trigger '" + name + "' with value '" + value + "'");
		}
	}

	static Stream<String> listenerNames() {
		// The registry is built by its constructor and does not need a running plugin.
		return new PassiveManager().getListeners().keySet().stream().sorted();
	}

	private static PassiveManager passiveManager() {
		return SpellEngine.services().getPassiveManager();
	}

	private static List<Class<?>> listenerClasses() throws Exception {
		URL url = PassiveListener.class.getClassLoader().getResource(PASSIVE_PACKAGE.replace('.', '/'));
		assertNotNull(url);

		File[] files = new File(url.toURI()).listFiles((dir, file) -> file.endsWith("Listener.class") && !file.contains("$"));
		assertNotNull(files);

		List<Class<?>> classes = new ArrayList<>();
		for (File file : files) {
			// Not initialized: some listeners use plugins that are not on the test classpath.
			Class<?> type = Class.forName(PASSIVE_PACKAGE + "." + file.getName().replace(".class", ""), false, PassiveListener.class.getClassLoader());
			if (PassiveListener.class.isAssignableFrom(type) && !java.lang.reflect.Modifier.isAbstract(type.getModifiers()))
				classes.add(type);
		}
		return classes;
	}

}
