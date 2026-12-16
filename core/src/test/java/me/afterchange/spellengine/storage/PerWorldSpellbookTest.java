package me.afterchange.spellengine.storage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.io.UncheckedIOException;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.Spellbook;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;

import static org.junit.jupiter.api.Assertions.*;

/**
 * With separate-player-spells-per-world, the spells of one world never end up in another's.
 */
class PerWorldSpellbookTest extends SpellEngineTestBase {

	@Test
	void spellsLearnedWhenChangingWorldAreSavedInTheNewWorldOnly() {
		separateSpellsPerWorld();
		loadSpells("""
			test-old-world:
			    spell-class: ".buff.DummySpell"
			test-new-world:
			    spell-class: ".buff.DummySpell"
			""");
		Spell oldWorldSpell = spell("test-old-world", Spell.class);
		Spell newWorldSpell = spell("test-new-world", Spell.class);

		PlayerMock player = server.addPlayer();
		World from = player.getWorld();
		World to = server.addSimpleWorld("other");
		Spellbook spellbook = SpellEngine.services().getSpellbook(player);
		spellbook.addSpell(oldWorldSpell);
		spellbook.save();

		// Another plugin teaches a spell as the player arrives in the new world.
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onChangedWorld(PlayerChangedWorldEvent event) {
				Spellbook book = SpellEngine.services().getSpellbook(event.getPlayer());
				book.addSpell(newWorldSpell);
				book.save();
			}
		}, plugin);

		player.setLocation(new Location(to, 0, 64, 0));
		server.getPluginManager().callEvent(new PlayerChangedWorldEvent(player, from));
		server.getScheduler().performOneTick();

		assertFalse(SpellEngine.services().getSpellbook(player).hasSpell(oldWorldSpell, false), "the old world's spells were saved in the new world");
		assertTrue(SpellEngine.services().getSpellbook(player).hasSpell(newWorldSpell, false));
	}

	private void separateSpellsPerWorld() {
		File file = new File(plugin.getDataFolder(), "general.yml");
		try {
			String yaml = Files.readString(file.toPath()).replace("\r\n", "\n");
			String option = "separate-player-spells-per-world: false";
			assertTrue(yaml.contains(option));
			Files.writeString(file.toPath(), yaml.replace(option, "separate-player-spells-per-world: true"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

}
