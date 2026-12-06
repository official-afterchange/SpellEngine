package me.afterchange.spellengine.spelleffects;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Display;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.effecttypes.EntityEffect;

import static org.junit.jupiter.api.Assertions.*;

/**
 * An entity effect with {@code mount-entity} played on an entity, outside of a buff.
 */
class TimedMountTest extends SpellEngineTestBase {

	@Test
	void entitiesRideTheTargetForTheDuration() throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString("""
			effect: entity
			mount-entity: true
			effect-interval: 1
			entity:
			  entity: block_display
			  block: stone
			mount:
			  count: 3
			  duration: 10
			""");

		EntityEffect effect = new EntityEffect();
		effect.loadFromConfiguration(config);

		World world = server.addSimpleWorld("mount");
		// MockBukkit does not give the body yaw of living entities: ride an item display instead.
		ItemDisplay target = world.spawn(new Location(world, 0, 64, 0), ItemDisplay.class);

		effect.playEffect(target, SpellData.NULL);
		server.getScheduler().performTicks(2);

		assertEquals(3, target.getPassengers().size());
		assertTrue(target.getPassengers().stream().allMatch(Display.class::isInstance));

		server.getScheduler().performTicks(20);
		assertEquals(0, target.getPassengers().size());
		assertEquals(1, world.getEntitiesByClass(Display.class).size(), "only the target is left");
	}

}
