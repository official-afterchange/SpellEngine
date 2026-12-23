package me.afterchange.spellengine.skript.elements;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.event.Event;
import org.bukkit.entity.Player;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import org.skriptlang.skript.registration.SyntaxRegistry;

import ch.njol.util.Kleenean;
import ch.njol.skript.lang.Literal;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.skript.lang.util.SimpleLiteral;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellReagents;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellCastedEvent;
import me.afterchange.spellengine.events.SpellForgetEvent;
import me.afterchange.spellengine.skript.Spells;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the syntax does, on MockBukkit. Skript itself needs a real server: how it reads the patterns is not tested here.
 */
class SpellElementsTest {

	private ServerMock server;
	private SpellEngine spellEngine;
	private PlayerMock player;

	@BeforeEach
	void setUp() throws IOException {
		server = MockBukkit.mock();
		// The addon also has a plugin.yml on the test classpath: read the one of SpellEngine.
		spellEngine = MockBukkit.loadWith(SpellEngine.class, spellEngineYml());
		Files.writeString(new File(spellEngine.getDataFolder(), "spells-test.yml").toPath(), """
			first:
			    spell-class: ".instant.DummySpell"
			    name: "The First"
			second:
			    spell-class: ".instant.DummySpell"
			""");
		server.getScheduler().performOneTick();
		reload();
		player = server.addPlayer();
		player.setOp(true);
	}

	@AfterEach
	void tearDown() {
		MockBukkit.unmock();
	}

	private void reload() {
		spellEngine.unload();
		spellEngine.load();
		server.getScheduler().performOneTick();
	}

	private static InputStream spellEngineYml() throws IOException {
		for (var url : java.util.Collections.list(SpellEngine.class.getClassLoader().getResources("plugin.yml"))) {
			String yml = new String(url.openStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
			if (yml.contains("main: me.afterchange.spellengine.SpellEngine\n") || yml.contains("main: me.afterchange.spellengine.SpellEngine\r"))
				return new java.io.ByteArrayInputStream(yml.getBytes(java.nio.charset.StandardCharsets.UTF_8));
		}
		throw new IOException("No plugin.yml of SpellEngine");
	}

	private static Literal<String> names(String... names) {
		return new SimpleLiteral<>(names, String.class, true);
	}

	private Literal<Player> players() {
		return new SimpleLiteral<>(player, false);
	}

	private static ParseResult parsed() {
		return new ParseResult("", new Expression<?>[0]);
	}

	private boolean knows(String... names) {
		CondKnowsSpell condition = new CondKnowsSpell();
		condition.init(new Expression<?>[]{players(), names(names)}, 0, Kleenean.FALSE, parsed());
		return condition.check((Event) null);
	}

	private void teach(boolean forget, String... names) {
		EffTeachSpell effect = new EffTeachSpell();
		Expression<?>[] expressions = forget ? new Expression<?>[]{players(), names(names)} : new Expression<?>[]{names(names), players()};
		effect.init(expressions, forget ? 1 : 0, Kleenean.FALSE, parsed());
		effect.execute(null);
	}

	private static boolean happens(Event event, String... names) {
		EvtSpell filter = new EvtSpell();
		filter.init(new Literal<?>[]{names.length == 0 ? null : names(names)}, 0, parsed());
		return filter.check(event);
	}

	private SpellCastEvent cast(SpellCastState state) {
		return new SpellCastEvent(Spells.find("first"), state, new SpellData(player), 0, new SpellReagents(), 0);
	}

	@Test
	void aSpellIsFoundByItsNames() {
		Spell first = Spells.find("FIRST");
		assertNotNull(first);
		assertSame(first, Spells.find("the first"));
		assertNull(Spells.find("nope"));
		assertNull(Spells.find((Object) null));
	}

	@Test
	void unknownNamesAreReported() {
		List<String> warnings = new ArrayList<>();
		assertEquals(1, Spells.find(names("first", "nope"), null, warnings::add).size());
		assertEquals(List.of("There is no spell named 'nope'."), warnings);
	}

	@Test
	void aSpellKeptOverAReloadIsTheNewOne() {
		Spell old = Spells.find("first");
		reload();

		Spell current = Spells.find(old);
		assertNotNull(current);
		assertNotSame(old, current);
		assertTrue(Spells.isSame(old, current));
	}

	@Test
	void noSpellIsFoundWhileSpellEngineIsUnloaded() {
		spellEngine.unload();
		List<String> warnings = new ArrayList<>();
		assertTrue(Spells.find(names("first"), null, warnings::add).isEmpty());
		assertEquals(1, warnings.size());
		spellEngine.load();
	}

	@Test
	void spellsAreTaughtAndForgotten() {
		teach(true, "first", "second");
		assertFalse(SpellEngine.services().getSpellbook(player).getSpells().contains(Spells.find("first")));

		teach(false, "first");
		assertTrue(knows("first"));
		assertTrue(SpellEngine.services().getSpellbook(player).getSpells().contains(Spells.find("first")));

		teach(true, "first");
		assertFalse(SpellEngine.services().getSpellbook(player).getSpells().contains(Spells.find("first")));
		assertFalse(knows("nope"));
	}

	@Test
	void onlyRealCastsAreCastEvents() {
		assertTrue(happens(cast(SpellCastState.NORMAL)));
		assertFalse(happens(cast(SpellCastState.ON_COOLDOWN)));
		assertFalse(happens(cast(SpellCastState.NO_MAGIC_ZONE)));

		SpellCastEvent cancelled = cast(SpellCastState.NORMAL);
		cancelled.setCancelled(true);
		assertTrue(happens(cancelled), "'on cancelled spell cast' listens to it");
		assertFalse(happens(new SpellCastedEvent(cancelled, PostCastAction.HANDLE_NORMALLY, cancelled.getSpellData())));

		SpellCastEvent done = cast(SpellCastState.NORMAL);
		assertTrue(happens(new SpellCastedEvent(done, PostCastAction.HANDLE_NORMALLY, done.getSpellData())));
		assertFalse(happens(new SpellCastedEvent(done, PostCastAction.ALREADY_HANDLED, done.getSpellData())), "no target");
	}

	@Test
	void theSpellExpressionIsReadLast() {
		// Skript orders the syntax of a same priority at random: "spell description of ..." could be "spell" and a text.
		SyntaxRegistry registry = SyntaxRegistry.empty();
		ExprSpell.register(registry);
		var spell = registry.syntaxes(SyntaxRegistry.EXPRESSION).iterator().next();

		ExprSpellInfo.register(registry);
		ExprSpellMana.register(registry);
		ExprSpellBuffs.register(registry);
		ExprSpellBuffTime.register(registry);
		ExprSpellCooldown.register(registry);
		ExprSpellVariable.register(registry);
		ExprSpellNumber.register(registry);
		ExprSpellEntity.register(registry);
		for (var other : registry.syntaxes(SyntaxRegistry.EXPRESSION)) {
			if (other != spell) assertTrue(other.priority().compareTo(spell.priority()) < 0, other.type().getSimpleName());
		}
	}

	@Test
	void eventsAreFilteredBySpell() {
		assertTrue(happens(cast(SpellCastState.NORMAL), "second", "the first"));
		assertFalse(happens(cast(SpellCastState.NORMAL), "second"));
		// Every spell forgotten at once: the event has no spell.
		assertTrue(happens(new SpellForgetEvent(null, player)));
		assertFalse(happens(new SpellForgetEvent(null, player), "first"));
	}

}
