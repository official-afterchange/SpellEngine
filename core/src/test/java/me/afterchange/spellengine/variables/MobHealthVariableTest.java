package me.afterchange.spellengine.variables;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.util.config.ConfigDataUtil;
import me.afterchange.spellengine.util.config.FunctionData;

import static org.junit.jupiter.api.Assertions.*;

class MobHealthVariableTest extends SpellEngineTestBase {

	private PlayerMock player;
	private Zombie zombie;

	@BeforeEach
	void setUp() {
		player = addCaster();
		zombie = (Zombie) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
		zombie.setHealth(7);
	}

	private static double number(String expression, SpellData data) {
		return FunctionData.build(expression, value -> value, -1d).get(data);
	}

	@Test
	void expressionsReadTheHealthOfAMobTarget() {
		SpellData data = new SpellData(player, zombie);

		assertEquals(7, number("%targetvar:meta_current_health%", data));
		assertEquals(6.5, number("(%targetvar:meta_max_health% - %targetvar:meta_current_health%) / 2", data));
	}

	@Test
	void expressionsReadTheHealthOfAMobCaster() {
		assertEquals(7, number("%castervar:meta_current_health%", new SpellData(zombie, player)));
	}

	@Test
	void expressionsStillReadTheHealthOfAPlayer() {
		player.setHealth(12);

		assertEquals(12, number("%targetvar:meta_current_health%", new SpellData(zombie, player)));
	}

	@Test
	void textsReadTheHealthOfAMob() {
		assertEquals("7", ConfigDataUtil.getString("%targetvar:meta_current_health:0%").get(new SpellData(player, zombie)));
	}

	@Test
	void theOtherVariablesStayEmptyForAMob() {
		assertEquals(0, number("%targetvar:meta_food_level%", new SpellData(player, zombie)));
	}

}
