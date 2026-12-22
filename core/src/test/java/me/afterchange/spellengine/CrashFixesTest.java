package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import org.bukkit.entity.Zombie;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.spells.TargetedEntitySpell;
import me.afterchange.spellengine.variables.VariableMod;
import me.afterchange.spellengine.util.entity.ValidTargetList;
import me.afterchange.spellengine.castmodifiers.conditions.DurabilityCondition;
import me.afterchange.spellengine.castmodifiers.conditions.NamePatternCondition;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Freezes and crashes found by the audit of 3.0.0: one bad option must cost its own spell or zone, never the server
 * or the whole load.
 */
class CrashFixesTest extends SpellEngineTestBase {

	@Test
	void aLoopWithoutIntervalOnADeadTargetEnds() {
		loadSpells("""
			test-loop:
			    spell-class: ".targeted.LoopSpell"
			    interval: 0
			    iterations: 5
			""");
		PlayerMock caster = addCaster();
		Zombie zombie = caster.getWorld().spawn(caster.getLocation(), Zombie.class);
		zombie.remove();

		// Before the fix, this never returned.
		assertTimeout(java.time.Duration.ofSeconds(5), () ->
			((TargetedEntitySpell) spell("test-loop", Spell.class)).castAtEntity(new SpellData(caster, zombie, 1f, null)));
	}

	@Test
	void aLoopCountingOnlySuccessesEndsWhenNothingSucceeds() {
		loadSpells("""
			test-fail:
			    spell-class: ".instant.DummySpell"
			    modifiers: [chance 100 deny]
			test-loop:
			    spell-class: ".targeted.LoopSpell"
			    interval: 0
			    iterations: 3
			    only-count-on-success: true
			    spells: [test-fail]
			""");
		PlayerMock caster = addCaster();

		// The sub-spell is always denied, so it never succeeds. Before the fix, this never returned.
		assertTimeout(java.time.Duration.ofSeconds(5), () ->
			((TargetedEntitySpell) spell("test-loop", Spell.class)).castAtEntity(new SpellData(caster, caster, 1f, null)));
	}

	@Test
	void aSpellClassThatIsNoSpellOnlySkipsThatSpell() {
		loadSpells("""
			test-not-a-spell:
			    spell-class: "java.lang.String"
			test-ok:
			    spell-class: ".instant.DummySpell"
			""");

		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-ok"));
		assertNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-not-a-spell"));
	}

	@Test
	void aBrokenZoneOnlySkipsThatZone() throws IOException {
		Files.writeString(new File(plugin.getDataFolder(), "zones.yml").toPath(), """
			broken:
			    type: cuboid
			    world: world
			    point1: 1,2
			    point2: 3,4,5
			""");

		// reload() checks that SpellEngine is loaded afterwards: before the fix, the load stopped there.
		loadSpells("""
			test-ok:
			    spell-class: ".instant.DummySpell"
			""");
		assertNotNull(SpellEngine.services().getSpellRegistry().getByInternalName("test-ok"));
	}

	@Test
	void anEmptyVariableModifierDoesNotThrow() {
		assertDoesNotThrow(() -> new VariableMod(""));
	}

	@Test
	void durabilityConditionsReadEverySlotName() {
		assertTrue(new DurabilityCondition().initialize("helm>10"), "helm is 4 letters");
		assertTrue(new DurabilityCondition().initialize("helmet<5,mainhand=1"));
		assertFalse(new DurabilityCondition().initialize("helmet"), "no operator and value");
		assertFalse(new DurabilityCondition().initialize("hat>3"), "no such slot");
	}

	@Test
	void anInvalidNamePatternIsRejected() {
		assertFalse(new NamePatternCondition().initialize("[unclosed"));
	}

	@Test
	void passengersAndMountsWithoutCaster() {
		loadSpells("""
			test-ok:
			    spell-class: ".instant.DummySpell"
			""");
		PlayerMock player = addCaster();
		Zombie zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
		Spell spell = spell("test-ok", Spell.class);

		// Before the fix: getVehicle() of an entity riding nothing is null.
		assertFalse(new ValidTargetList(spell, "passengers").canTarget(zombie));
		assertFalse(new ValidTargetList(spell, "mounts").canTarget(zombie));
	}

}
