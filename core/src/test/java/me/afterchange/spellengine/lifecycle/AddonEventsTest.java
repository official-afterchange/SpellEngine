package me.afterchange.spellengine.lifecycle;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.LivingEntity;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.events.BuffStartEvent;
import me.afterchange.spellengine.events.SpellEngineLoadedEvent;
import me.afterchange.spellengine.spells.BuffSpell;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the events tell the addons, when they are called.
 */
class AddonEventsTest extends SpellEngineTestBase {

	@Test
	void spellsCanBeCastInTheLoadedEvent() {
		PlayerMock caster = addCaster();
		List<SpellCastState> states = new ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {

			@EventHandler
			public void onLoaded(SpellEngineLoadedEvent event) {
				states.add(spell("test", Spell.class).hardCast(new SpellData(caster)).state);
			}

		}, MockBukkit.createMockPlugin());

		loadSpells("""
			test:
			    spell-class: ".instant.DummySpell"
			""");

		assertEquals(List.of(SpellCastState.NORMAL), states);
	}

	@Test
	void theBuffStartEventGivesTheCasterOfThisCast() {
		loadSpells("""
			test:
			    spell-class: ".buff.DummySpell"
			    toggle: false
			""");
		List<LivingEntity> casters = new ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {

			@EventHandler
			public void onStart(BuffStartEvent event) {
				casters.add(event.getCaster());
			}

		}, MockBukkit.createMockPlugin());

		PlayerMock first = addCaster();
		PlayerMock second = addCaster();
		PlayerMock target = addCaster();
		BuffSpell buff = spell("test", BuffSpell.class);
		buff.castAtEntity(new SpellData(first, target));
		buff.castAtEntity(new SpellData(second, target));

		assertEquals(List.of(first, second), casters);
	}

}
