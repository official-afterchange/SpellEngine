package me.afterchange.spellengine.spelleffects;

import java.util.Collection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.junit.jupiter.api.Test;

import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.TextDisplay;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.InvalidConfigurationException;

import me.afterchange.spellengine.util.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.spelleffects.effecttypes.FloatingTextEffect;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Texts that pop up, rise and fade out.
 */
class FloatingTextEffectTest extends SpellEngineTestBase {

	@Test
	void textRisesThenIsRemoved() throws InvalidConfigurationException {
		YamlConfiguration config = new YamlConfiguration();
		config.loadFromString("""
			effect: floatingtext
			text: "<red>-5"
			duration: 20
			rise: 1
			fade-duration: 5
			""");

		FloatingTextEffect effect = new FloatingTextEffect();
		effect.loadFromConfiguration(config);

		World world = server.addSimpleWorld("text");
		effect.playEffect(new Location(world, 0, 64, 0), SpellData.NULL);

		Collection<TextDisplay> displays = world.getEntitiesByClass(TextDisplay.class);
		assertEquals(1, displays.size());
		TextDisplay display = displays.iterator().next();
		assertEquals(Component.text("-5", NamedTextColor.RED), display.text());
		assertEquals(0, display.getTransformation().getScale().x, 1e-4f, "pops up from nothing");

		server.getScheduler().performTicks(10);
		assertTrue(display.getTransformation().getTranslation().y > 0.5f, "rises");
		assertEquals(64, display.getLocation().getY(), 1e-6, "through its transformation, without teleports");
		assertEquals(1, display.getTransformation().getScale().x, 1e-4f, "settled after the pop");

		server.getScheduler().performTicks(17);
		assertTrue((display.getTextOpacity() & 0xFF) < 255, "fades out");

		server.getScheduler().performTicks(5);
		assertTrue(world.getEntitiesByClass(TextDisplay.class).isEmpty());
	}

}
