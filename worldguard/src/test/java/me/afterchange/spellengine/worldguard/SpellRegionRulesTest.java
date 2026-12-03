package me.afterchange.spellengine.worldguard;

import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpellRegionRulesTest {

	@Test
	void allowedWhenNoFlagIsSet() {
		assertTrue(SpellRegionRules.isAllowed("fireball", false, null, null));
	}

	@Test
	void deniedWhenCastIsDenied() {
		assertFalse(SpellRegionRules.isAllowed("fireball", true, null, null));
	}

	@Test
	void allowedSpellsAreExceptionsToDeny() {
		assertTrue(SpellRegionRules.isAllowed("heal", true, null, Set.of("heal", "teleport")));
		assertFalse(SpellRegionRules.isAllowed("fireball", true, null, Set.of("heal", "teleport")));
	}

	@Test
	void blockedSpellsAreDeniedEvenWhenCastIsAllowed() {
		assertFalse(SpellRegionRules.isAllowed("meteor", false, Set.of("meteor"), null));
		assertTrue(SpellRegionRules.isAllowed("heal", false, Set.of("meteor"), null));
	}

	@Test
	void blockedTakesPriorityOverAllowed() {
		assertFalse(SpellRegionRules.isAllowed("meteor", true, Set.of("meteor"), Set.of("meteor")));
	}

	@Test
	void namesAreCaseInsensitive() {
		assertFalse(SpellRegionRules.isAllowed("Meteor", false, Set.of("METEOR"), null));
		assertTrue(SpellRegionRules.isAllowed("Heal", true, null, Set.of("heal")));
	}

	@Test
	void allowedSpellsHaveNoEffectWhenCastIsAllowed() {
		assertTrue(SpellRegionRules.isAllowed("fireball", false, null, Set.of("heal")));
	}

}
