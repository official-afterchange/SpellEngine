package me.afterchange.spellengine.castmodifiers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@code tag-modifiers} section: modifiers written once for a tag, added to every spell that has the tag.
 */
class TagModifiersTest extends SpellEngineTestBase {

	private PlayerMock player;
	private PlayerMock target;

	@BeforeEach
	void setUp() {
		loadSpells("""
			tag-modifiers:
			    sneaky:
			        modifiers: [sneaking required]
			    watched:
			        target-modifiers: [sneaking required]
			    "spellengine:beneficial":
			        modifiers: [sneaking required]
			test-tagged:
			    spell-class: ".instant.DummySpell"
			    tags: [sneaky]
			test-untagged:
			    spell-class: ".instant.DummySpell"
			test-own-and-tag:
			    spell-class: ".instant.DummySpell"
			    tags: [sneaky]
			    modifiers: ["health >5 required"]
			test-target:
			    spell-class: ".targeted.DummySpell"
			    tags: [watched]
			test-two-tags:
			    spell-class: ".targeted.DummySpell"
			    tags: [sneaky, watched]
			test-beneficial:
			    spell-class: ".instant.DummySpell"
			    beneficial: true
			""");
		player = server.addPlayer();
		target = server.addPlayer();
	}

	@Test
	void aSpellGetsTheModifiersOfItsTag() {
		ModifierSet modifiers = spell("test-tagged", Spell.class).getModifiers();
		assertNotNull(modifiers);

		assertFalse(modifiers.check(player));
		player.setSneaking(true);
		assertTrue(modifiers.check(player));
	}

	@Test
	void aSpellWithoutTheTagIsUnchanged() {
		assertNull(spell("test-untagged", Spell.class).getModifiers());
	}

	@Test
	void theTagsModifiersAreAddedToTheSpellsOwn() {
		ModifierSet modifiers = spell("test-own-and-tag", Spell.class).getModifiers();

		player.setSneaking(true);
		assertTrue(modifiers.check(player));

		player.setHealth(3);
		assertFalse(modifiers.check(player), "the spell's own modifier still applies");

		player.setHealth(20);
		player.setSneaking(false);
		assertFalse(modifiers.check(player), "the tag's modifier applies too");
	}

	@Test
	void targetModifiersOfATagApplyToTheTarget() {
		Spell spell = spell("test-target", Spell.class);
		assertNull(spell.getModifiers());

		ModifierSet targetModifiers = spell.getTargetModifiers();
		assertNotNull(targetModifiers);
		assertFalse(targetModifiers.check(player, target));
		target.setSneaking(true);
		assertTrue(targetModifiers.check(player, target));
	}

	@Test
	void aSpellWithSeveralTagsGetsTheModifiersOfEach() {
		Spell spell = spell("test-two-tags", Spell.class);
		assertNotNull(spell.getModifiers());
		assertNotNull(spell.getTargetModifiers());
	}

	@Test
	void predefinedTagsWorkToo() {
		ModifierSet modifiers = spell("test-beneficial", Spell.class).getModifiers();
		assertNotNull(modifiers, "spellengine:beneficial is a tag of every beneficial spell");
		assertFalse(modifiers.check(player));
	}

}
