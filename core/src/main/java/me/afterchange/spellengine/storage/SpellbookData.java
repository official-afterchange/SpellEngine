package me.afterchange.spellengine.storage;

import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.util.item.CastItem;
import me.afterchange.spellengine.util.magicitems.MagicItemDataParser;
import me.afterchange.spellengine.runtime.MagicLog;

/**
 * The saved part of a spellbook: its spells and their custom cast items, as plain strings.
 * <p>
 * It holds no Bukkit objects, so storage can read and write it off the main thread.
 * Take it with {@link #of(Spellbook)} and put it back with {@link #applyTo(Spellbook)} on the main thread.
 *
 * @param entries one entry per spell, in no particular order
 */
public record SpellbookData(@NotNull List<Entry> entries) {

	/**
	 * @param spell     the spell's internal name
	 * @param castItems the custom cast items, separated by {@code |}, or {@code null} to use the spell's own
	 */
	public record Entry(@NotNull String spell, @Nullable String castItems) {}

	public SpellbookData {
		entries = List.copyOf(entries);
	}

	public static final SpellbookData EMPTY = new SpellbookData(List.of());

	/**
	 * Takes the data to save from a spellbook. Temporary spells are left out.
	 */
	public static SpellbookData of(Spellbook spellbook) {
		List<Entry> entries = new ArrayList<>();

		for (Spell spell : spellbook.getSpells()) {
			if (spellbook.isTemporary(spell)) continue;

			Set<CastItem> items = spellbook.getCustomBindings().get(spell);
			entries.add(new Entry(spell.getInternalName(), formatCastItems(items)));
		}

		return new SpellbookData(entries);
	}

	private static String formatCastItems(Set<CastItem> items) {
		if (items == null || items.isEmpty()) return null;

		// Unbinding the last item leaves a single empty cast item: the spell is back to its own cast item.
		if (items.size() == 1 && items.iterator().next().getType() == null) return null;

		StringBuilder builder = new StringBuilder();
		for (CastItem item : items) {
			if (!builder.isEmpty()) builder.append('|');
			builder.append(item);
		}
		return builder.toString();
	}

	/**
	 * @return this data, plus the spells of {@code other} that it does not have (for a spell in both, this one's cast items)
	 */
	public SpellbookData withMissingFrom(SpellbookData other) {
		Set<String> spells = new HashSet<>();
		List<Entry> merged = new ArrayList<>(entries);
		for (Entry entry : entries) spells.add(entry.spell());

		for (Entry entry : other.entries) {
			if (spells.add(entry.spell())) merged.add(entry);
		}
		return new SpellbookData(merged);
	}

	/**
	 * Adds the stored spells to a spellbook. Spells that no longer exist are skipped.
	 */
	public void applyTo(Spellbook spellbook) {
		for (Entry entry : entries) {
			Spell spell = SpellEngine.services().getSpellRegistry().getByInternalName(entry.spell());
			if (spell == null) continue;

			if (entry.castItems() == null || entry.castItems().isEmpty()) {
				spellbook.addSpell(spell);
				continue;
			}

			List<CastItem> items = new ArrayList<>();
			for (String value : entry.castItems().split(MagicItemDataParser.DATA_REGEX)) {
				try {
					items.add(new CastItem(value));
				} catch (Exception e) {
					MagicLog.error("Invalid cast item '" + value + "' in the spellbook of '" + spellbook.getPlayer().getName() + "'.", e);
				}
			}
			spellbook.addSpell(spell, items.toArray(new CastItem[0]));
		}
	}

}
