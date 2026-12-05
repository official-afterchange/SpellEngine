package me.afterchange.spellengine;

import java.io.File;
import java.io.IOException;

import java.util.UUID;

import java.nio.file.Files;

import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What survives a reload: saved cooldowns, and spell permissions registered again with the new spells.
 */
class ReloadStateTest extends SpellEngineTestBase {

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-cooldown:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			    cooldown: 600
			test-granted:
			    spell-class: ".buff.DummySpell"
			    always-granted: true
			""");
	}

	@Test
	void cooldownsSurviveAReload() {
		PlayerMock player = addCaster();
		spell("test-cooldown", Spell.class).setCooldown(player, 600);

		reload();

		Spell reloaded = spell("test-cooldown", Spell.class);
		assertTrue(reloaded.onCooldown(player));
		assertTrue(reloaded.getCooldown(player) > 590);
		assertFalse(new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME).exists(), "the file is deleted once restored");
	}

	@Test
	void endedCooldownsAreNotRestored() throws IOException {
		UUID player = UUID.randomUUID();
		File file = new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME);
		Files.writeString(file.toPath(),
			"test-cooldown:" + player + ":" + (System.currentTimeMillis() - 1000) + "\n"
				+ "no-such-spell:" + player + ":" + (System.currentTimeMillis() + 100000) + "\n"
		);

		SavedCooldowns.restore(file);

		assertTrue(spell("test-cooldown", Spell.class).getCooldowns().isEmpty());
		assertFalse(file.exists());
	}

	@Test
	void aCorruptFileIsDeletedWithoutStoppingTheLoad() throws IOException {
		File file = new File(plugin.getDataFolder(), SavedCooldowns.FILE_NAME);
		Files.writeString(file.toPath(), "this is not a cooldown\n");

		SavedCooldowns.restore(file);

		assertFalse(file.exists());
	}

	@Test
	void spellPermissionsAreRegistered() {
		Permission cast = Bukkit.getPluginManager().getPermission(Perm.CAST + "test-cooldown");
		assertNotNull(cast);
		assertEquals(PermissionDefault.TRUE, cast.getDefault());

		Permission grant = Bukkit.getPluginManager().getPermission(Perm.GRANT + "test-cooldown");
		assertNotNull(grant);
		assertEquals(PermissionDefault.FALSE, grant.getDefault());

		assertNull(Bukkit.getPluginManager().getPermission(Perm.GRANT + "test-granted"), "always-granted spells have no grant permission");

		Permission castAll = Bukkit.getPluginManager().getPermission(Perm.CAST + "*");
		assertNotNull(castAll);
		assertEquals(Boolean.TRUE, castAll.getChildren().get(Perm.CAST + "test-cooldown"));
	}

	@Test
	void starPermissionsGetTheNewSpellsAfterAReload() {
		loadSpells("""
			test-new:
			    spell-class: ".buff.DummySpell"
			""");

		Permission castAll = Bukkit.getPluginManager().getPermission(Perm.CAST + "*");
		assertNotNull(castAll);
		assertTrue(castAll.getChildren().containsKey(Perm.CAST + "test-new"));
	}

}
