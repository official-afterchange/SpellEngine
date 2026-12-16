package me.afterchange.spellengine.castmodifiers;

import org.junit.jupiter.api.Test;

import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.managers.ConditionManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The WorldGuard conditions are in the SpellEngineWorldGuard addon: without it, their error names the addon.
 */
class AddonConditionHintTest extends SpellEngineTestBase {

	@Test
	void worldGuardConditionsNameTheAddon() {
		ConditionManager manager = SpellEngine.services().getConditionManager();
		assertNull(manager.getConditionByName("inregion"));
		assertTrue(manager.getMissingAddonHint("inregion").contains("SpellEngineWorldGuard"));
		assertTrue(manager.getMissingAddonHint("WorldGuardStateFlag").contains("SpellEngineWorldGuard"));
	}

	@Test
	void otherConditionsHaveNoHint() {
		ConditionManager manager = SpellEngine.services().getConditionManager();
		assertEquals("", manager.getMissingAddonHint("day"));
		assertEquals("", manager.getMissingAddonHint("notacondition"));
	}

}
