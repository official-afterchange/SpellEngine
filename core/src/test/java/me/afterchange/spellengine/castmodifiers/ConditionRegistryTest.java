package me.afterchange.spellengine.castmodifiers;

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
import me.afterchange.spellengine.util.config.DependsOn;
import me.afterchange.spellengine.util.managers.ConditionManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every condition is registered, can be created, and refuses bad values without throwing.
 */
class ConditionRegistryTest extends SpellEngineTestBase {

	private static final String CONDITIONS_PACKAGE = "me.afterchange.spellengine.castmodifiers.conditions";

	@Test
	void everyConditionClassIsRegistered() throws Exception {
		Set<String> registered = new TreeSet<>();
		for (Class<? extends Condition> type : conditionManager().getConditions().values())
			registered.add(type.getName());

		Set<String> missing = new TreeSet<>();
		for (Class<?> type : conditionClasses()) {
			if (!registered.contains(type.getName())) missing.add(type.getSimpleName());
		}

		assertEquals(Set.of(), missing, "conditions not registered in ConditionManager");
	}

	@Test
	void everyRegisteredConditionCanBeCreated() {
		List<String> failed = new ArrayList<>();
		conditionManager().getConditions().forEach((name, type) -> {
			if (type.isAnnotationPresent(DependsOn.class)) return;
			if (conditionManager().getConditionByName(name) == null) failed.add(name);
		});

		assertEquals(List.of(), failed);
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("conditionNames")
	void badValuesAreRefusedWithoutThrowing(String name) {
		for (String value : List.of("", " ", "%%%", ">", "=", "<abc", "a:b:c:d", "-1")) {
			Condition condition = conditionManager().getConditionByName(name);
			if (condition == null) return;

			assertDoesNotThrow(() -> {
				try {
					condition.initialize(value);
				} catch (UnimplementedOperationException ignored) {
					// A part of the server MockBukkit does not provide, not an error of the condition.
				}
			}, "condition '" + name + "' with value '" + value + "'");
		}
	}

	static Stream<String> conditionNames() {
		// The registry is built by its constructor and does not need a running plugin.
		return new ConditionManager().getConditions().keySet().stream().sorted();
	}

	private static ConditionManager conditionManager() {
		return SpellEngine.services().getConditionManager();
	}

	private static List<Class<?>> conditionClasses() throws Exception {
		URL url = Condition.class.getClassLoader().getResource(CONDITIONS_PACKAGE.replace('.', '/'));
		assertNotNull(url);

		File[] files = new File(url.toURI()).listFiles((dir, file) -> file.endsWith("Condition.class") && !file.contains("$"));
		assertNotNull(files);

		List<Class<?>> classes = new ArrayList<>();
		for (File file : files) {
			// Not initialized: some conditions use plugins that are not on the test classpath.
			Class<?> type = Class.forName(CONDITIONS_PACKAGE + "." + file.getName().replace(".class", ""), false, Condition.class.getClassLoader());
			if (Condition.class.isAssignableFrom(type) && !java.lang.reflect.Modifier.isAbstract(type.getModifiers()))
				classes.add(type);
		}
		return classes;
	}

}
