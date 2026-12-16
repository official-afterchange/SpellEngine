package me.afterchange.spellengine.handlers;

import java.util.Map;
import java.util.Objects;
import java.util.Collection;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.util.config.DeprecationNotice;
import me.afterchange.spellengine.runtime.MagicLog;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;

public class DeprecationHandler {

	private final Multimap<DeprecationNotice, Spell> deprecations = HashMultimap.create();

	public void addDeprecation(@NotNull DeprecationNotice deprecationNotice) {
		deprecations.put(deprecationNotice, null);
	}

	public void addDeprecation(@NotNull Spell spell, @NotNull DeprecationNotice deprecationNotice) {
		deprecations.put(deprecationNotice, spell);
	}

	public <T extends Spell> void addDeprecation(@NotNull T spell, @NotNull DeprecationNotice deprecationNotice, boolean check) {
		if (check) addDeprecation(spell, deprecationNotice);
	}

	public void printDeprecationNotices() {
		if (deprecations.isEmpty()) return;

		MagicLog.error("Usage of deprecated features found. All such usages should be examined and replaced with supported alternatives.");

		for (Map.Entry<DeprecationNotice, Collection<Spell>> entry : deprecations.asMap().entrySet()) {
			DeprecationNotice notice = entry.getKey();
			Collection<Spell> spells = entry.getValue();

			MagicLog.error("    " + notice.reason());
			String relevantSpells = spells.stream()
				.filter(Objects::nonNull)
				.map(Spell::getInternalName)
				.sorted()
				.collect(Collectors.joining(", "));
			if (!relevantSpells.isEmpty()) MagicLog.error("        Relevant spells: [" + relevantSpells + "]");
			MagicLog.error("        Steps to take: " + notice.replacement());
			if (notice.context() != null) MagicLog.error("        Context: " + notice.context());
		}
	}

}
