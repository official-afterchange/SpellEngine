package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

import org.bukkit.permissions.PermissionAttachment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spells whose grant permission is taken away, with and without remove-ungranted-spells.
 */
class SpellbookUngrantTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-granted:
			    spell-class: ".buff.DummySpell"
			    always-granted: true
			test-perm:
			    spell-class: ".buff.DummySpell"
			""");
	}

	@Test
	void spellsStayAfterTheirGrantPermissionIsGoneByDefault() {
		PlayerMock player = server.addPlayer();
		PermissionAttachment grant = grant(player);
		reload();

		Spell spell = spell("test-perm", Spell.class);
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertTrue(spellbook.hasSpell(spell, false));

		grant.remove();
		assertTrue(spellbook.hasSpell(spell, false));
	}

	@Test
	void spellsAreRemovedOnUseOnceTheirGrantPermissionIsGone() {
		enableRemoveUngrantedSpells();
		PlayerMock player = server.addPlayer();
		PermissionAttachment grant = grant(player);
		reload();

		Spell spell = spell("test-perm", Spell.class);
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertTrue(spellbook.hasSpell(spell, false));

		grant.remove();
		assertFalse(spellbook.hasSpell(spell, false));
		assertFalse(spellbook.getSpells().contains(spell));
		assertTrue(spellbook.hasSpell(spell("test-granted", Spell.class), false));
	}

	@Test
	void spellsAreRemovedOnJoinOnceTheirGrantPermissionIsGone() {
		enableRemoveUngrantedSpells();
		PlayerMock player = server.addPlayer();
		PermissionAttachment grant = grant(player);
		reload();

		grant.remove();
		reload();

		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		assertFalse(spellbook.getSpells().contains(spell("test-perm", Spell.class)));
		assertTrue(spellbook.getSpells().contains(spell("test-granted", Spell.class)));
	}

	@Test
	void spellsLentToOpsAreKept() {
		enableRemoveUngrantedSpells();
		PlayerMock player = server.addPlayer();
		player.setOp(true);
		reload();

		assertTrue(SpellEngine.services().getSpellbook(player).hasSpell(spell("test-perm", Spell.class), false));
	}

	private PermissionAttachment grant(PlayerMock player) {
		return player.addAttachment(plugin, Perm.GRANT.getNode() + "test-perm", true);
	}

	private void enableRemoveUngrantedSpells() {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("remove-ungranted-spells: false", "remove-ungranted-spells: true");
			Files.writeString(file.toPath(), yaml);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		reload();
		assertTrue(SpellEngine.services().getSettings().removeUngrantedSpells());
	}

}
