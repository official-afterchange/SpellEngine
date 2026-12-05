package me.afterchange.spellengine.spells;

import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;

import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.spells.targeted.GlowSpell;
import me.afterchange.spellengine.spells.targeted.RemoveMarksSpell;
import me.afterchange.spellengine.spells.targeted.ApplyEntityDataSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Configurations that used to throw while loading or casting.
 */
class SpellCrashTest extends SpellEngineTestBase {

	@Test
	void applyEntityDataWithoutEntitySectionLoads() {
		loadSpells("""
			test-apply:
			    spell-class: ".targeted.ApplyEntityDataSpell"
			""");

		ApplyEntityDataSpell spell = spell("test-apply", ApplyEntityDataSpell.class);
		PlayerMock caster = addCaster();
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation(), EntityType.ZOMBIE);

		assertDoesNotThrow(() -> spell.castAtEntity(new SpellData(caster, zombie)));
	}

	@Test
	void spellIconThatIsNotAnItemIsIgnored() {
		loadSpells("""
			test-icon:
			    spell-class: ".buff.DummySpell"
			    spell-icon: water
			""");

		Spell spell = spell("test-icon", Spell.class);
		assertNull(spell.getSpellIcon());
	}

	@Test
	void glowSpellLoadsWithoutGlowSupport() {
		// The test server has no Minecraft internals, so no glow manager.
		loadSpells("""
			test-glow:
			    spell-class: ".targeted.GlowSpell"
			""");

		GlowSpell spell = spell("test-glow", GlowSpell.class);
		PlayerMock caster = addCaster();
		Zombie zombie = (Zombie) caster.getWorld().spawnEntity(caster.getLocation(), EntityType.ZOMBIE);

		assertDoesNotThrow(() -> spell.castAtEntity(new SpellData(caster, zombie)));
	}

	@Test
	void damageTriggerWrittenAsAStringIsRejected() {
		loadSpells("""
			test-passive:
			    spell-class: ".PassiveSpell"
			    triggers: [damage]
			    spells: [test-sub]
			test-sub:
			    spell-class: ".buff.DummySpell"
			""");

		PassiveSpell spell = spell("test-passive", PassiveSpell.class);
		assertTrue(spell.getPassiveListeners().isEmpty(), "the trigger is not registered without its options");

		PlayerMock player = addCaster();
		Zombie zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
		assertDoesNotThrow(() -> player.damage(1, zombie));
	}

	@Test
	void removeMarksWithInvalidMarkSpellDoesNothing() {
		loadSpells("""
			test-remove:
			    spell-class: ".targeted.RemoveMarksSpell"
			    mark-spell: no-such-spell
			""");

		RemoveMarksSpell spell = spell("test-remove", RemoveMarksSpell.class);
		PlayerMock caster = addCaster();

		assertDoesNotThrow(() -> spell.castAtLocation(new SpellData(caster, caster.getLocation())));
	}

}
