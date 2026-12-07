package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

class CastTimeTest extends SpellEngineTestBase {

	@Test
	void movingToAnotherWorldInterruptsTheCast() {
		loadSpells("""
			test-slow:
			    spell-class: ".instant.DummySpell"
			    cast-time: 20
			    interrupt-on-move: true
			    interrupt-on-teleport: false
			    str-cast-self: "cast"
			    str-interrupted: "interrupted"
			""");
		PlayerMock caster = addCaster();
		World other = server.addSimpleWorld("other");

		spell("test-slow", Spell.class).hardCast(new SpellData(caster));

		// The same coordinates, in another world.
		Location from = caster.getLocation();
		caster.setLocation(new Location(other, from.getX(), from.getY(), from.getZ()));
		server.getScheduler().performTicks(20);

		List<String> messages = messages(caster);
		assertTrue(messages.contains("interrupted"), messages.toString());
		assertFalse(messages.contains("cast"), messages.toString());
	}

	private static List<String> messages(PlayerMock player) {
		List<String> messages = new ArrayList<>();
		String message;
		while ((message = player.nextMessage()) != null) messages.add(message.replaceAll("§.", ""));
		return messages;
	}

}
