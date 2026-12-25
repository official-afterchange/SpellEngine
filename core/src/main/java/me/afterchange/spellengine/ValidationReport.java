package me.afterchange.spellengine;

import java.util.List;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.util.config.usage.ConfigUsage;

/**
 * What {@link SpellEngine#validate()} found in the configuration files.
 * @param spells how many spells would be loaded
 * @param problems the errors and warnings a load would log
 * @param deprecations the deprecated features in use, which still work
 * @param unknownOptions the options nothing reads, usually typos; empty when {@code warn-unknown-options} is off
 */
public record ValidationReport(int spells, @NotNull List<String> problems, @NotNull List<String> deprecations, @NotNull List<ConfigUsage.UnknownOption> unknownOptions) {

	public boolean isClean() {
		return problems.isEmpty() && deprecations.isEmpty() && unknownOptions.isEmpty();
	}

}
