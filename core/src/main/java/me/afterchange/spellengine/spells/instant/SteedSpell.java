package me.afterchange.spellengine.spells.instant;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.HashMap;
import java.util.HashSet;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.event.EventHandler;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDismountEvent;

import org.bukkit.event.inventory.InventoryClickEvent;

import me.afterchange.spellengine.PostCastAction;
import me.afterchange.spellengine.Subspell;
import me.afterchange.spellengine.spells.InstantSpell;
import me.afterchange.spellengine.util.config.ConfigData;
import me.afterchange.spellengine.util.magicitems.MagicItem;
import me.afterchange.spellengine.util.magicitems.MagicItems;
import me.afterchange.spellengine.spelleffects.EffectPosition;
import me.afterchange.spellengine.CastResult;
import me.afterchange.spellengine.SpellData;
import me.afterchange.spellengine.util.config.MagicConfig;
import me.afterchange.spellengine.runtime.MagicLog;

public class SteedSpell extends InstantSpell {

	// The player, and the steed this spell gave them.
	private final Map<UUID, UUID> mounted;
	private final Set<UUID> steeds;

	private final ConfigData<Boolean> gravity;
	private final ConfigData<Boolean> hasChest;

	private final ConfigData<Double> jumpStrength;

	private final String strInvalidType;
	private String strAlreadyMounted;

	private final ConfigData<EntityType> type;

	private final ConfigData<Horse.Color> color;
	private final ConfigData<Horse.Style> style;

	private ItemStack armor;

	private Subspell spellOnSpawn;
	private final String spellOnSpawnName;

	public SteedSpell(MagicConfig config, String spellName) {
		super(config, spellName);

		mounted = new HashMap<>();
		steeds = new HashSet<>();

		gravity = getConfigDataBoolean("gravity", true);
		hasChest = getConfigDataBoolean("has-chest", false);

		jumpStrength = getConfigDataDouble("jump-strength", 1);

		strInvalidType = getConfigString("str-invalid-type", "Invalid entity type.");
		spellOnSpawnName = getConfigString("spell-on-spawn", "");
		strAlreadyMounted = getConfigString("str-already-mounted", "You are already mounted!");

		type = getConfigDataEntityType("type", EntityType.HORSE);

		color = getConfigDataEnum("color", Horse.Color.class, null);
		style = getConfigDataEnum("style", Horse.Style.class, null);

		String armor = getConfigString("armor", null);
		if (armor != null) {
			MagicItem magicItem = MagicItems.getMagicItemFromString(armor);
			if (magicItem != null) this.armor = magicItem.getItemStack();
			else MagicLog.error("Invalid magic item '" + armor + "' in SteedSpell '" + internalName + "'.");
		}
	}

	@Override
	protected void initialize() {
		super.initialize();

		spellOnSpawn = initSubspell(spellOnSpawnName,
				"SteedSpell '" + internalName + "' has an invalid spell-on-spawn '" + spellOnSpawnName + "' defined!",
				true);
	}

	@Override
	public void turnOff() {
		// The listeners are already gone: remove the steeds here, or each reload would leave them, saddled and
		// armored, in the world.
		for (UUID steedId : steeds) {
			Entity steed = Bukkit.getEntity(steedId);
			if (steed == null) continue;

			steed.eject();
			steed.remove();
		}
		steeds.clear();
		mounted.clear();
	}

	@Override
	public CastResult cast(SpellData data) {
		if (data.caster().getVehicle() != null) {
			sendMessage(strAlreadyMounted, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Class<? extends Entity> entityClass = type.get(data).getEntityClass();
		if (entityClass == null) {
			sendMessage(strInvalidType, data.caster(), data);
			return new CastResult(PostCastAction.ALREADY_HANDLED, data);
		}

		Entity entity = data.caster().getWorld().spawn(data.caster().getLocation(), entityClass, e -> {
			// Not saved with the chunk: a crash must not leave the steed in the world either.
			e.setPersistent(false);
			e.setGravity(gravity.get(data));

			if (e instanceof AbstractHorse abstractHorse) {
				abstractHorse.setAdult();
				abstractHorse.setTamed(true);
				if (data.caster() instanceof AnimalTamer tamer) abstractHorse.setOwner(tamer);
				abstractHorse.setJumpStrength(jumpStrength.get(data));
				abstractHorse.getInventory().setSaddle(new ItemStack(Material.SADDLE));

				if (abstractHorse instanceof Horse horse) {
					Horse.Color color = this.color.get(data);
					if (color != null) horse.setColor(color);
					else horse.setColor(Horse.Color.values()[random.nextInt(Horse.Color.values().length)]);

					Horse.Style style = this.style.get(data);
					if (style != null) horse.setStyle(style);
					else horse.setStyle(Horse.Style.values()[random.nextInt(Horse.Style.values().length)]);

					if (armor != null) horse.getInventory().setArmor(armor);
				} else if (abstractHorse instanceof ChestedHorse chestedHorse) {
					chestedHorse.setCarryingChest(hasChest.get(data));
				}
			}
		});
		entity.addPassenger(data.caster());

		if (spellOnSpawn != null) {
			if (entity instanceof LivingEntity le) spellOnSpawn.subcast(data.target(le));
			else spellOnSpawn.subcast(data.location(entity.getLocation()));
		}

		mounted.put(data.caster().getUniqueId(), entity.getUniqueId());
		steeds.add(entity.getUniqueId());
		playSpellEffects(data.caster(), entity, entity instanceof LivingEntity le ? data.target(le) : data);

		return new CastResult(PostCastAction.HANDLE_NORMALLY, data);
	}

	@EventHandler
	private void onDamage(EntityDamageEvent event) {
		if (steeds.contains(event.getEntity().getUniqueId())) event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	private void onInventoryInteract(InventoryClickEvent event) {
		Inventory inv = event.getInventory();
		if (inv.getType() != InventoryType.CHEST) return;
		if (!mounted.containsKey(event.getWhoClicked().getUniqueId())) return;
		event.setCancelled(true);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	private void onDismount(EntityDismountEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		if (!removeSteed(player)) return;

		playSpellEffects(EffectPosition.DISABLED, player, new SpellData(player));
	}

	@EventHandler
	private void onDeath(PlayerDeathEvent event) {
		removeSteed(event.getEntity());
	}

	@EventHandler
	private void onQuit(PlayerQuitEvent event) {
		removeSteed(event.getPlayer());
	}

	/**
	 * Removes the steed this spell gave the player, if any, even when the player no longer rides it.
	 *
	 * @return whether the player had a steed of this spell
	 */
	private boolean removeSteed(Player player) {
		UUID steedId = mounted.remove(player.getUniqueId());
		if (steedId == null) return false;
		steeds.remove(steedId);

		// Removing the steed dismounts its rider; no eject first, which would fire the dismount event again.
		Entity steed = Bukkit.getEntity(steedId);
		if (steed != null) steed.remove();
		return true;
	}

	public Map<UUID, UUID> getMounted() {
		return mounted;
	}

	public String getStrAlreadyMounted() {
		return strAlreadyMounted;
	}

	public void setStrAlreadyMounted(String strAlreadyMounted) {
		this.strAlreadyMounted = strAlreadyMounted;
	}

	public ItemStack getArmor() {
		return armor;
	}

	public void setArmor(ItemStack armor) {
		this.armor = armor;
	}

}
