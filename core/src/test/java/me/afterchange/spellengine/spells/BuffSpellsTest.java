package me.afterchange.spellengine.spells;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Zombie;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.damage.DamageType;
import org.bukkit.damage.DamageSource;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.block.BlockBreakEvent;

import org.mockbukkit.mockbukkit.entity.PlayerMock;

import me.afterchange.spellengine.Spell;
import me.afterchange.spellengine.SpellEngine;
import me.afterchange.spellengine.SpellCastState;
import me.afterchange.spellengine.SpellEngineTestBase;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.SpellReagents;
import me.afterchange.spellengine.events.ManaChangeEvent;
import me.afterchange.spellengine.events.SpellCastEvent;
import me.afterchange.spellengine.events.SpellTargetEvent;
import me.afterchange.spellengine.mana.ManaChangeReason;
import me.afterchange.spellengine.events.SpellApplyDamageEvent;
import me.afterchange.spellengine.util.TimeUtil;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What each buff spell does while it is active, and that turning it off undoes it.
 */
class BuffSpellsTest extends SpellEngineTestBase {

	private static final int Y = 100;

	private World world;
	private PlayerMock caster;
	private Location spot;

	@BeforeEach
	void setUp() {
		loadSpells("""
			variables:
			    last_impact:
			        type: playerstring
			test-dummy:
			    spell-class: ".instant.DummySpell"
			    cost: [mana 10]
			test-hit:
			    spell-class: ".targeted.DummySpell"
			test-clarity:
			    spell-class: ".buff.ClaritySpell"
			    duration: 30
			    multiplier: 0.5
			test-damage-empower:
			    spell-class: ".buff.DamageEmpowerSpell"
			    duration: 30
			    damage-multiplier: 2
			    flat-modifier: 1
			test-resist:
			    spell-class: ".buff.ResistSpell"
			    duration: 30
			    multiplier: 0.5
			    damage-types: true
			    spell-damage-types: [fire]
			test-impact-record:
			    spell-class: ".buff.ImpactRecordSpell"
			    duration: 30
			    variable-name: last_impact
			test-mana-regen:
			    spell-class: ".buff.ManaRegenSpell"
			    duration: 30
			    regen-mod-amt: 5
			test-frostwalk:
			    spell-class: ".buff.FrostwalkSpell"
			    duration: 30
			    size: 1
			test-carpet:
			    spell-class: ".buff.CarpetSpell"
			    duration: 30
			    size: 1
			test-lilywalk:
			    spell-class: ".buff.LilywalkSpell"
			    duration: 30
			test-gills:
			    spell-class: ".buff.GillsSpell"
			    duration: 30
			test-flamewalk:
			    spell-class: ".buff.FlamewalkSpell"
			    duration: 30
			    radius: 5
			    fire-ticks: 60
			    tick-interval: 5
			    check-plugins: false
			test-lifewalk:
			    spell-class: ".buff.LifewalkSpell"
			    duration: 30
			    tick-interval: 5
			    blocks: [poppy 100]
			test-walkway:
			    spell-class: ".buff.WalkwaySpell"
			    duration: 30
			    size: 1
			test-windglide:
			    spell-class: ".buff.WindglideSpell"
			    duration: 30
			test-windwalk:
			    spell-class: ".buff.WindwalkSpell"
			    duration: 30
			    fly-speed: 0.3
			    launch-speed: 0
			test-windwalk-uses:
			    spell-class: ".buff.WindwalkSpell"
			    duration: 30
			    num-uses: 2
			    fly-speed: 0.3
			    launch-speed: 0
			    max-altitude: 0
			test-invisibility:
			    spell-class: ".buff.InvisibilitySpell"
			    duration: 30
			test-reach:
			    spell-class: ".buff.ReachSpell"
			    duration: 30
			test-seehealth:
			    spell-class: ".buff.SeeHealthSpell"
			    duration: 30
			test-stonevision:
			    spell-class: ".buff.StonevisionSpell"
			    duration: 30
			test-lightwalk:
			    spell-class: ".buff.LightwalkSpell"
			    duration: 30
			test-dodge:
			    spell-class: ".buff.DodgeSpell"
			    duration: 30
			test-minion:
			    spell-class: ".buff.MinionSpell"
			    duration: 30
			    mob-chances: [zombie 100]
			    minion-name: "%c's guard"
			    health: 10
			    max-health: 30
			""");

		caster = addCaster();
		world = caster.getWorld();
		world.loadChunk(0, 0);
		spot = new Location(world, 0.5, Y, 0.5);
		fill(Material.AIR, Y - 1, Y + 2);
		caster.teleport(spot);
	}

	/**
	 * Fills the 5x5 columns around the spot, from minY to maxY included.
	 */
	private void fill(Material material, int minY, int maxY) {
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++)
				for (int y = minY; y <= maxY; y++) world.getBlockAt(x, y, z).setType(material);
	}

	private Block below() {
		return world.getBlockAt(0, Y - 1, 0);
	}

	private BuffSpell buff(String name) {
		BuffSpell buff = spell(name, BuffSpell.class);
		assertEquals(SpellCastState.NORMAL, buff.hardCast(new SpellData(caster)).state);
		assertTrue(buff.isActive(caster));
		return buff;
	}

	/**
	 * Whether the caster may break this block: platform spells cancel breaking their own blocks.
	 */
	private boolean canBreak(Block block) {
		BlockBreakEvent event = new BlockBreakEvent(block, caster);
		server.getPluginManager().callEvent(event);
		return !event.isCancelled();
	}

	private Zombie zombie(double dx) {
		return (Zombie) world.spawnEntity(spot.clone().add(dx, 0, 0), EntityType.ZOMBIE);
	}

	@Test
	void clarityMultipliesTheCostOfTheNextSpells() {
		SpellEngine.services().getManaHandler().createManaBar(caster);
		List<Integer> costs = new ArrayList<>();
		server.getPluginManager().registerEvents(new Listener() {
			@EventHandler(priority = EventPriority.MONITOR)
			public void onCast(SpellCastEvent event) {
				SpellReagents reagents = event.getReagents();
				if (event.getSpell().getInternalName().equals("test-dummy")) costs.add(reagents.getMana());
			}
		}, plugin);

		spell("test-dummy", Spell.class).hardCast(new SpellData(caster));
		buff("test-clarity");
		spell("test-dummy", Spell.class).hardCast(new SpellData(caster));

		assertEquals(List.of(10, 5), costs);
	}

	@Test
	void damageEmpowerIncreasesSpellDamage() {
		Spell hit = spell("test-hit", Spell.class);
		Zombie zombie = zombie(2);

		SpellApplyDamageEvent before = new SpellApplyDamageEvent(hit, caster, zombie, 10, "magic");
		before.callEvent();
		buff("test-damage-empower");
		SpellApplyDamageEvent after = new SpellApplyDamageEvent(hit, caster, zombie, 10, "magic");
		after.callEvent();

		assertEquals(10, before.getFinalDamage(), 0.001);
		assertEquals(21, after.getFinalDamage(), 0.001);
	}

	@Test
	void resistReducesDamage() {
		buff("test-resist");

		EntityDamageEvent fall = new EntityDamageEvent(caster, EntityDamageEvent.DamageCause.FALL, DamageSource.builder(DamageType.FALL).build(), 8);
		fall.callEvent();
		assertEquals(4, fall.getDamage(), 0.001);

		Zombie zombie = zombie(2);
		SpellApplyDamageEvent fire = new SpellApplyDamageEvent(spell("test-hit", Spell.class), zombie, caster, 10, "fire");
		fire.callEvent();
		assertEquals(5, fire.getFinalDamage(), 0.001);

		SpellApplyDamageEvent other = new SpellApplyDamageEvent(spell("test-hit", Spell.class), zombie, caster, 10, "ice");
		other.callEvent();
		assertEquals(10, other.getFinalDamage(), 0.001, "not in spell-damage-types");
	}

	@Test
	void impactRecordStoresTheLastSpellThatTargetedThePlayer() {
		buff("test-impact-record");
		Zombie zombie = zombie(2);

		new SpellTargetEvent(spell("test-hit", Spell.class), new SpellData(zombie), caster).callEvent();

		assertEquals("test-hit", SpellEngine.services().getVariableManager().getStringValue("last_impact", caster));
	}

	@Test
	void manaRegenAddsToEachRegeneration() {
		buff("test-mana-regen");

		ManaChangeEvent event = new ManaChangeEvent(caster, 10, 12, 100, ManaChangeReason.REGEN);
		event.callEvent();
		assertEquals(17, event.getNewAmount());

		ManaChangeEvent other = new ManaChangeEvent(caster, 10, 12, 100, ManaChangeReason.OTHER);
		other.callEvent();
		assertEquals(12, other.getNewAmount(), "only regeneration");
	}

	@Test
	void frostwalkFreezesTheWaterUnderThePlayer() {
		fill(Material.WATER, Y - 1, Y - 1);

		BuffSpell frostwalk = buff("test-frostwalk");
		assertEquals(Material.ICE, below().getType());

		assertFalse(canBreak(below()), "the platform's ice");
		Block otherIce = world.getBlockAt(10, Y - 1, 10);
		otherIce.setType(Material.ICE);
		assertTrue(canBreak(otherIce), "ice that is not part of the platform");

		frostwalk.turnOff(caster);
		assertEquals(Material.WATER, below().getType());
	}

	@Test
	void carpetPutsAPlatformUnderThePlayer() {
		BuffSpell carpet = buff("test-carpet");
		assertEquals(Material.GLASS, below().getType());

		assertFalse(canBreak(below()), "the platform's glass");
		Block otherGlass = world.getBlockAt(10, Y - 1, 10);
		otherGlass.setType(Material.GLASS);
		assertTrue(canBreak(otherGlass), "glass that is not part of the platform");
		Block stone = world.getBlockAt(11, Y - 1, 10);
		stone.setType(Material.STONE);
		assertTrue(canBreak(stone), "a block of another type");

		carpet.turnOff(caster);
		assertEquals(Material.AIR, below().getType());
	}

	@Test
	void lilywalkPutsLilyPadsOnTheWater() {
		fill(Material.WATER, Y - 1, Y - 1);

		BuffSpell lilywalk = buff("test-lilywalk");
		assertEquals(Material.LILY_PAD, world.getBlockAt(0, Y, 0).getType());
		assertEquals(Material.LILY_PAD, world.getBlockAt(1, Y, 1).getType());

		assertFalse(canBreak(world.getBlockAt(0, Y, 0)), "a lily pad the spell placed");
		Block otherLily = world.getBlockAt(10, Y, 10);
		otherLily.setType(Material.LILY_PAD);
		assertTrue(canBreak(otherLily), "a lily pad the spell did not place");

		lilywalk.turnOff(caster);
		assertEquals(Material.AIR, world.getBlockAt(0, Y, 0).getType());
	}

	@Test
	void gillsReplaceTheHelmetUntilTheEnd() {
		caster.getEquipment().setHelmet(new ItemStack(Material.IRON_HELMET));

		BuffSpell gills = buff("test-gills");
		assertEquals(Material.GLASS, caster.getEquipment().getHelmet().getType());

		gills.turnOff(caster);
		assertEquals(Material.IRON_HELMET, caster.getEquipment().getHelmet().getType());
	}

	@Test
	void flamewalkSetsNearbyMobsOnFire() {
		Zombie near = zombie(2);
		Zombie far = zombie(20);
		buff("test-flamewalk");

		server.getScheduler().performTicks(6);

		assertEquals(60, near.getFireTicks());
		assertTrue(far.getFireTicks() <= 0, "outside the radius");
	}

	@Test
	void lifewalkGrowsPlantsUnderThePlayer() {
		fill(Material.DIRT, Y - 1, Y - 1);
		buff("test-lifewalk");

		server.getScheduler().performTicks(6);

		assertEquals(Material.GRASS_BLOCK, below().getType());
		assertEquals(Material.POPPY, world.getBlockAt(0, Y, 0).getType());
	}

	@Test
	void walkwayBuildsAPlatformUnderThePlayer() {
		BuffSpell walkway = buff("test-walkway");
		assertEquals(Material.OAK_PLANKS, below().getType());

		walkway.turnOff(caster);
		assertEquals(Material.AIR, below().getType());
	}

	@Test
	void windglideMakesThePlayerGlide() {
		BuffSpell windglide = buff("test-windglide");
		assertTrue(caster.isGliding());

		windglide.turnOff(caster);
		assertFalse(caster.isGliding());
	}

	@Test
	void windwalkLetsThePlayerFlyUntilTheEnd() {
		caster.setAllowFlight(false);

		BuffSpell windwalk = buff("test-windwalk");
		assertTrue(caster.getAllowFlight());
		assertTrue(caster.isFlying());
		assertEquals(0.3f, caster.getFlySpeed(), 0.001);

		windwalk.turnOff(caster);
		assertFalse(caster.getAllowFlight());
		assertFalse(caster.isFlying());
	}

	@Test
	void windwalkGivesTheOldFlySpeedBack() {
		caster.setFlySpeed(0.15f);

		BuffSpell windwalk = buff("test-windwalk");
		assertEquals(0.3f, caster.getFlySpeed(), 0.001);

		windwalk.turnOff(caster);
		assertEquals(0.15f, caster.getFlySpeed(), 0.001);
	}

	@Test
	void windwalkGivesTheOldFlySpeedBackWhenItRunsOutOfUses() {
		caster.setFlySpeed(0.15f);

		BuffSpell windwalk = buff("test-windwalk-uses");
		server.getScheduler().performTicks(2 * TimeUtil.TICKS_PER_SECOND + 1);

		assertFalse(windwalk.isActive(caster));
		assertFalse(caster.getAllowFlight());
		assertEquals(0.15f, caster.getFlySpeed(), 0.001);
	}

	@Test
	void windwalkEndsForEveryPlayerThatRunsOutOfUses() {
		PlayerMock other = server.addPlayer();
		other.teleport(caster.getLocation().add(3, 0, 0));
		other.setFlySpeed(0.15f);
		caster.setFlySpeed(0.15f);

		BuffSpell windwalk = buff("test-windwalk-uses");
		assertEquals(SpellCastState.NORMAL, windwalk.hardCast(new SpellData(other)).state);
		server.getScheduler().performTicks(2 * TimeUtil.TICKS_PER_SECOND + 1);

		for (PlayerMock player : List.of(caster, other)) {
			assertFalse(windwalk.isActive(player));
			assertEquals(0.15f, player.getFlySpeed(), 0.001);
		}
	}

	@Test
	void invisibilityHidesThePlayerFromOthers() {
		PlayerMock other = server.addPlayer();

		BuffSpell invisibility = buff("test-invisibility");
		assertFalse(other.canSee(caster));

		invisibility.turnOff(caster);
		assertTrue(other.canSee(caster));
	}

	@Test
	void playerOnlyBuffsRefuseMobs() {
		Zombie zombie = zombie(2);

		for (String name : List.of("test-reach", "test-seehealth", "test-stonevision", "test-lightwalk")) {
			BuffSpell buff = spell(name, BuffSpell.class);
			assertFalse(buff.castBuff(new SpellData(zombie)), name);

			buff("" + name);
			buff.turnOff(caster);
			assertFalse(buff.isActive(caster), name);
		}
	}

	@Test
	void minionSpawnsAMobForThePlayerUntilTheEnd() {
		BuffSpell minion = buff("test-minion");

		List<Zombie> zombies = new ArrayList<>(world.getEntitiesByClass(Zombie.class));
		assertEquals(1, zombies.size());
		Zombie guard = zombies.getFirst();
		assertEquals(10, guard.getHealth(), 0.001);
		assertEquals(30, guard.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue(), 0.001);
		assertEquals(caster.getName() + "'s guard", net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(guard.customName()));

		minion.turnOff(caster);
		assertFalse(guard.isValid());
	}

	@Test
	void dodgeTurnsOnAndOff() {
		BuffSpell dodge = buff("test-dodge");

		dodge.turnOff(caster);
		assertFalse(dodge.isActive(caster));
	}

}
