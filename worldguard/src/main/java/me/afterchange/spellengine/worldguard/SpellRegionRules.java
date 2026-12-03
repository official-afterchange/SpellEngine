package me.afterchange.spellengine.worldguard;

import java.util.Set;

/**
 * Decides whether a spell may be cast, from the values of the SpellEngine WorldGuard flags at a location.
 */
public final class SpellRegionRules {

	private SpellRegionRules() {
	}

	/**
	 * @param spellName     internal name of the spell
	 * @param castDenied    whether {@code spellengine-cast} is set to deny
	 * @param blockedSpells value of {@code spellengine-blocked-spells} (may be null)
	 * @param allowedSpells value of {@code spellengine-allowed-spells} (may be null)
	 * @return whether the spell is allowed
	 */
	public static boolean isAllowed(String spellName, boolean castDenied, Set<String> blockedSpells, Set<String> allowedSpells) {
		if (containsIgnoreCase(blockedSpells, spellName)) return false;
		if (!castDenied) return true;
		return containsIgnoreCase(allowedSpells, spellName);
	}

	static boolean containsIgnoreCase(Set<String> set, String value) {
		if (set == null || set.isEmpty() || value == null) return false;
		for (String s : set) if (s.equalsIgnoreCase(value)) return true;
		return false;
	}

}
