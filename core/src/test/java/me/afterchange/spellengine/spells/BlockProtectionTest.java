package me.afterchange.spellengine.spells;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import io.papermc.paper.entity.TeleportFlag;

import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.block.BlockMock;
import org.mockbukkit.mockbukkit.world.WorldMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.world.BlockUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The spells that place blocks ask the protection plugins first, with {@code check-plugins}.
 */
class BlockProtectionTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private static final String SPELLS = """
		test-transmute%1$s:
		    spell-class: ".targeted.TransmuteSpell"
		    transmutable-types: [stone]
		    check-plugins: %2$s
		test-pulser%1$s:
		    spell-class: ".targeted.PulserSpell"
		    spells: [test-dummy]
		    check-plugins: %2$s
		test-entomb%1$s:
		    spell-class: ".targeted.EntombSpell"
		    check-plugins: %2$s
		test-bomb%1$s:
		    spell-class: ".targeted.BombSpell"
		    check-plugins: %2$s
		test-carpet%1$s:
		    spell-class: ".targeted.CarpetSpell"
		    check-plugins: %2$s
		test-farm%1$s:
		    spell-class: ".targeted.FarmSpell"
		    radius: 1
		    check-plugins: %2$s
		test-nova%1$s:
		    spell-class: ".targeted.NovaSpell"
		    type: glass
		    fake-blocks: false
		    check-plugins: %2$s
		test-walkway%1$s:
		    spell-class: ".buff.WalkwaySpell"
		    check-plugins: %2$s
		test-lilywalk%1$s:
		    spell-class: ".buff.LilywalkSpell"
		    check-plugins: %2$s
		test-lifewalk%1$s:
		    spell-class: ".buff.LifewalkSpell"
		    tick-interval: 1
		    blocks: ["poppy 100"]
		    check-plugins: %2$s
		test-effect%1$s:
		    spell-class: ".instant.DummySpell"
		    effects:
		        nova:
		            position: caster
		            effect: nova
		            type: glass
		            fake-blocks: false
		            check-plugins: %2$s
		test-circle%1$s:
		    spell-class: ".instant.DummySpell"
		    effects:
		        nova:
		            position: caster
		            effect: nova
		            types: [glass]
		            circle-shape: true
		            fake-blocks: false
		            check-plugins: %2$s
		test-frostwalk%1$s:
		    spell-class: ".buff.FrostwalkSpell"
		    check-plugins: %2$s
		""";

	private ProtectedWorld world;
	private PlayerMock caster;

	/** What MockBukkit does not implement of the blocks. */
	private static class ProtectedWorld extends WorldMock {

		private final Map<List<Integer>, BlockMock> blocks = new HashMap<>();
		private final Map<List<Integer>, Material> before = new HashMap<>();

		private Material ground = Material.STONE;

		private ProtectedWorld() {
			super(Material.STONE, 3);
			setName("protected");
		}

		@Override
		public BlockMock getBlockAt(int x, int y, int z) {
			return blocks.computeIfAbsent(List.of(x, y, z), key -> {
				Material type = y < Y ? ground : Material.AIR;
				before.put(key, type);
				return new BlockMock(type, new Location(this, x, y, z)) {

					@Override
					public boolean canPlace(BlockData data) {
						return true;
					}

					@Override
					public boolean isReplaceable() {
						return getType().isAir();
					}

					@Override
					public boolean isPassable() {
						return getType().isAir();
					}

				};
			});
		}

		private long changed() {
			return blocks.entrySet().stream().filter(entry -> entry.getValue().getType() != before.get(entry.getKey())).count();
		}

	}

	private static class TeleportingPlayer extends PlayerMock {

		private TeleportingPlayer(ServerMock server) {
			super(server, "caster");
		}

		@Override
		public CompletableFuture<Boolean> teleportAsync(Location location, PlayerTeleportEvent.TeleportCause cause, TeleportFlag... flags) {
			return CompletableFuture.completedFuture(teleport(location));
		}

	}

	@BeforeEach
	void setUp() {
		loadSpells(SPELLS.formatted("", "true") + SPELLS.formatted("-unchecked", "false") + """
			test-dummy:
			    spell-class: ".instant.DummySpell"
			test-nova-fake:
			    spell-class: ".targeted.NovaSpell"
			    type: glass
			test-passive:
			    spell-class: ".PassiveSpell"
			    triggers: [blockplace]
			    spells: [test-bomb]
			""");

		world = new ProtectedWorld();
		server.addWorld(world);
		caster = new TeleportingPlayer(server);
		server.addPlayer(caster);
		caster.setOp(true);
		caster.teleport(new Location(world, 0.5, Y, 0.5));
	}

	private int[] watch(boolean refuse) {
		int[] events = {0};
		Bukkit.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onPlace(BlockPlaceEvent event) {
				events[0]++;
				if (refuse) event.setCancelled(true);
			}
		}, plugin);
		return events;
	}

	private long cast(String name) {
		String type = name.replace("-unchecked", "");
		world.ground = switch (type) {
			case "test-farm" -> Material.FARMLAND;
			case "test-lilywalk", "test-frostwalk" -> Material.WATER;
			case "test-lifewalk" -> Material.DIRT;
			case "test-walkway" -> Material.AIR;
			default -> Material.STONE;
		};
		world.blocks.clear();
		world.before.clear();

		Spell spell = spell(name, Spell.class);
		boolean ground = type.equals("test-transmute") || type.equals("test-farm");
		if (spell instanceof BuffSpell || type.equals("test-entomb")) ((TargetedEntitySpell) spell).castAtEntity(new SpellData(caster, caster));
		else if (!(spell instanceof TargetedLocationSpell)) spell.cast(new SpellData(caster));
		else ((TargetedLocationSpell) spell).castAtLocation(new SpellData(caster, new Location(world, 0.5, ground ? Y - 1 : Y, 0.5), 1f, null));

		long changed = 0;
		for (int i = 0; i < 8; i++) {
			changed = Math.max(changed, world.changed());
			server.getScheduler().performTicks(1);
		}
		return changed;
	}

	@ParameterizedTest
	@ValueSource(strings = {"transmute", "pulser", "entomb", "bomb", "carpet", "farm", "nova", "walkway", "lilywalk", "lifewalk", "frostwalk", "effect", "circle"})
	void noBlockIsPlacedWhereItIsRefused(String spell) {
		int[] events = watch(true);
		assertEquals(0, cast("test-" + spell));
		assertTrue(events[0] > 0, "the plugins were asked");
	}

	@ParameterizedTest
	@ValueSource(strings = {"transmute", "pulser", "entomb", "bomb", "carpet", "farm", "nova", "walkway", "lilywalk", "lifewalk", "frostwalk", "effect", "circle"})
	void blocksArePlacedWhereTheyAreAllowed(String spell) {
		watch(false);
		assertTrue(cast("test-" + spell) > 0);
	}

	@ParameterizedTest
	@ValueSource(strings = {"transmute", "pulser", "entomb", "bomb", "carpet", "farm", "nova", "walkway", "lilywalk", "lifewalk", "frostwalk", "effect", "circle"})
	void nothingIsAskedWithoutCheckPlugins(String spell) {
		int[] events = watch(true);
		assertTrue(cast("test-" + spell + "-unchecked") > 0);
		assertEquals(0, events[0]);
	}

	@Test
	void onlyTheRefusedBlocksOfACarpetAreLeftOut() {
		Bukkit.getPluginManager().registerEvents(new Listener() {
			@EventHandler
			public void onPlace(BlockPlaceEvent event) {
				if (event.getBlock().getX() < 0) event.setCancelled(true);
			}
		}, plugin);
		assertEquals(6, cast("test-carpet"));
	}

	@Test
	void fakeBlocksAreNotChecked() {
		int[] events = watch(true);
		cast("test-nova-fake");
		assertEquals(0, events[0]);
	}

	@Test
	void askingDoesNotSetOffTheBlockPlacePassives() {
		SpellEngine.services().getSpellbook(caster).addSpell(spell("test-passive", PassiveSpell.class));
		cast("test-transmute");
		assertEquals(1, world.changed(), "only the transmuted block, no bomb");
	}

	@Test
	void theBlockIsPutBackAfterTheQuestion() {
		Block chest = world.getBlockAt(5, Y, 5);
		chest.setType(Material.CHEST);
		watch(false);
		assertTrue(BlockUtils.canPlace(caster, chest, Material.STONE.createBlockData()));
		assertEquals(Material.CHEST, chest.getType());
	}

}
