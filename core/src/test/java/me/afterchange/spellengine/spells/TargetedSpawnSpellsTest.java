package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.AreaEffectCloud;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.SpellData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Targeted spells that create something at their target: an entity, a block, a cloud, carpets.
 * <p>
 * Not covered, as MockBukkit does not implement what they use: PulserSpell and TotemSpell (Block.canPlace),
 * LightningSpell (World.strikeLightning) and CaptureSpell (ItemFactory.getSpawnEgg).
 */
class TargetedSpawnSpellsTest extends SpellEngineTestBase {

	private static final int Y = 70;

	private PlayerMock caster;
	private World world;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			test-spawn-entity:
			    spell-class: ".targeted.SpawnEntitySpell"
			    entity:
			        entity: wolf
			test-materialize:
			    spell-class: ".targeted.MaterializeSpell"
			    block-type: gold_block
			    reset-delay: 20
			    check-plugins: false
			test-cloud:
			    spell-class: ".targeted.ParticleCloudSpell"
			    duration-ticks: 100
			    radius: 3
			test-carpet:
			    spell-class: ".targeted.CarpetSpell"
			    block: red_carpet
			    radius: 1
			    duration: 20
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				world.getBlockAt(x, Y - 1, z).setType(Material.STONE);
				for (int y = Y; y <= Y + 3; y++) world.getBlockAt(x, y, z).setType(Material.AIR);
			}
		spot = new Location(world, 0.5, Y, 0.5);
	}

	private void castAt(String name, Location location) {
		((TargetedLocationSpell) spell(name, Spell.class)).castAtLocation(new SpellData(caster, location, 1f, null));
	}

	private void castAt(String name, LivingEntity target) {
		((TargetedEntitySpell) spell(name, Spell.class)).castAtEntity(new SpellData(caster, target, 1f, null));
	}

	@Test
	void spawnEntitySpawnsTheConfiguredEntity() {
		castAt("test-spawn-entity", spot);

		assertEquals(1, world.getEntitiesByClass(Wolf.class).size());
	}

	@Test
	void materializePlacesABlockThenResetsIt() {
		castAt("test-materialize", spot);
		assertEquals(Material.GOLD_BLOCK, world.getBlockAt(0, Y, 0).getType());

		server.getScheduler().performTicks(21);
		assertEquals(Material.AIR, world.getBlockAt(0, Y, 0).getType());
	}

	@Test
	void particleCloudSpawnsACloud() {
		castAt("test-cloud", spot);

		List<AreaEffectCloud> clouds = new ArrayList<>(world.getEntitiesByClass(AreaEffectCloud.class));
		assertEquals(1, clouds.size());
		assertEquals(3, clouds.getFirst().getRadius(), 0.001);
		assertEquals(100, clouds.getFirst().getDuration());
	}

	@Test
	void carpetCoversTheGroundForItsDuration() {
		castAt("test-carpet", spot);
		assertEquals(Material.RED_CARPET, world.getBlockAt(0, Y, 0).getType());
		assertEquals(Material.RED_CARPET, world.getBlockAt(1, Y, 1).getType());

		server.getScheduler().performTicks(21);
		assertEquals(Material.AIR, world.getBlockAt(0, Y, 0).getType());
	}

}
